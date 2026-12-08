# Copyright (c) 2015 SONATA-NFV and Paderborn University
# ALL RIGHTS RESERVED.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#    http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# Neither the name of the SONATA-NFV, Paderborn University
# nor the names of its contributors may be used to endorse or promote
# products derived from this software without specific prior written
# permission.
#
# This work has been performed in the framework of the SONATA project,
# funded by the European Commission under Grant number 671517 through
# the Horizon 2020 and 5G-PPP programmes. The authors would like to
# acknowledge the contributions of their colleagues of the SONATA
# partner consortium (www.sonata-nfv.eu).
import logging
from mininet.log import setLogLevel
from emuvim.dcemulator.net import DCNetwork
from emuvim.api.rest.rest_api_endpoint import RestApiEndpoint
from emuvim.api.openstack.openstack_api_endpoint import OpenstackApiEndpoint

logging.basicConfig(level=logging.INFO)
setLogLevel('info')  # set Mininet loglevel
logging.getLogger('werkzeug').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.base').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.compute').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.keystone').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.nova').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.neutron').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.heat').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.heat.parser').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.glance').setLevel(logging.DEBUG)
logging.getLogger('api.openstack.helper').setLevel(logging.DEBUG)


def create_topology():
    net = DCNetwork(monitor=False, enable_learning=True)

    dc1 = net.addDatacenter("dc1")
    # add OpenStack-like APIs to the emulated DC
    api1 = OpenstackApiEndpoint("0.0.0.0", 6001)
    api1.connect_datacenter(dc1)
    api1.start()
    api1.connect_dc_network(net)
    # add the command line interface endpoint to the emulated DC (REST API)
    rapi1 = RestApiEndpoint("0.0.0.0", 5001)
    rapi1.connectDCNetwork(net)
    rapi1.connectDatacenter(dc1)
    rapi1.start()

    # 3 device dockers
    #info('*** Adding docker containers\n')
    d1 = net.addDocker('device1', ip='10.0.1.1/24', dimage='sdci_device', environment={"IP":"10.0.1.1", "NAME":"device1", "REMOTE_IP":"10.0.1.201", "REMOTE_NAME":"gatewayf1"})
    d2 = net.addDocker('device2', ip='10.0.1.2/24', dimage='sdci_device', environment={"IP":"10.0.1.2", "NAME":"device2", "REMOTE_IP":"10.0.1.202", "REMOTE_NAME":"gatewayf2"})
    d3 = net.addDocker('device3', ip='10.0.1.3/24', dimage='sdci_device', environment={"IP":"10.0.1.3", "NAME":"device3", "REMOTE_IP":"10.0.1.203", "REMOTE_NAME":"gatewayf3"})

    # 2 switches
    #info('*** Adding switch\n')
    sw1 = net.addSwitch('s1')
    sw2 = net.addSwitch('s2')

    # 3 zone gateways
    gf1 = net.addDocker('gatewayf1', ip='10.0.2.201/24', dimage='sdci_gateway', environment={"IP":"10.0.2.201", "NAME":"gatewayf1", "REMOTE_IP":"10.0.2.210", "REMOTE_NAME":"gatewayi1"})
    gf2 = net.addDocker('gatewayf2', ip='10.0.2.202/24', dimage='sdci_gateway', environment={"IP":"10.0.2.202", "NAME":"gatewayf2", "REMOTE_IP":"10.0.2.210", "REMOTE_NAME":"gatewayi1"})
    gf3 = net.addDocker('gatewayf3', ip='10.0.2.203/24', dimage='sdci_gateway', environment={"IP":"10.0.2.203", "NAME":"gatewayf3", "REMOTE_IP":"10.0.2.210", "REMOTE_NAME":"gatewayi1"})

    # 1 gateway
    gi1 = net.addDocker('gatewayi1', ip='10.0.2.210/24', dimage='sdci_gateway', environment={"IP":"10.0.2.210", "NAME":"gatewayi1", "REMOTE_IP":"10.0.2.101", "REMOTE_NAME":"server1"})

    # 1 server
    s1 = net.addDocker('server1', ip='10.0.2.101/24', dimage='sdci_server', environment={"IP":"10.0.2.101", "NAME":"server1"})

    # 3 apps
    a1 = net.addDocker('app1', ip='10.0.3.1/24', dimage='sdci_app', environment={"REMOTE_IP":"10.0.3.101", "DEVICE_NAME":"device1"})
    a2 = net.addDocker('app2', ip='10.0.3.2/24', dimage='sdci_app', environment={"REMOTE_IP":"10.0.3.101", "DEVICE_NAME":"device2"})
    a3 = net.addDocker('app3', ip='10.0.3.3/24', dimage='sdci_app', environment={"REMOTE_IP":"10.0.3.101", "DEVICE_NAME":"device3"})

    # links
    #info('*** Creating links\n')
    net.addLink(s1, sw2)
    net.addLink(gi1, sw2)
    net.addLink(dc1, sw2)
    net.addLink(sw1, sw2)
    net.addLink(gf1, sw1)
    net.addLink(gf2, sw1)
    net.addLink(gf3, sw1)
    net.addLink(a1, s1, params2={"ip":"10.0.3.1/24"})
    net.addLink(a2, s1, params2={"ip":"10.0.3.2/24"})
    net.addLink(a3, s1, params2={"ip":"10.0.3.3/24"})
    net.addLink(gf1, d1)
    net.addLink(gf2, d2)
    net.addLink(gf3, d3)

    net.start()
    net.CLI()
    # when the user types exit in the CLI, we stop the emulator
    net.stop()


def main():
    create_topology()


if __name__ == '__main__':
    main()
