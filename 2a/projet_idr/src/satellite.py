from math import cos, sin
from data import Data


class Satellite:
    r: float = 0
    x: float = 0
    y: float = 0
    z: float = 0
    phi: float = 0
    theta: float = 0
    angle_offset: float = 0
    angular_velocity: float = 0.05  # 24km
    consumption_per_mb: float = 0.1  # arbitrary unit
    max_mem: int = 100000000

    gathered_data = []
    total_consumption: int = 0
    nb_packets_dropped: int = 0

    def __init__(self, r, phi, theta, angle_offset, consumption_per_mb, max_mem):
        self.r = r
        self.phi = phi
        self.theta = theta
        self.angle_offset = angle_offset
        # instance-specific storage to avoid sharing mutable defaults
        self.gathered_data = []
        self.total_consumption = 0
        self.consumption_per_mb = consumption_per_mb
        self.max_mem = max_mem

    def move(self, t: int):
        # https://demonstrations.wolfram.com/ParametricEquationOfACircleIn3D/
        angle = t * self.angular_velocity + self.angle_offset
        self.x = self.r * (
            sin(angle) * cos(self.theta) * cos(self.phi) - cos(angle) * sin(self.phi)
        )
        self.y = self.r * (
            sin(angle) * cos(self.theta) * sin(self.phi) + cos(angle) * cos(self.phi)
        )
        self.z = self.r * sin(angle) * sin(self.theta)
        self.create_data(t)

    def get_cartesian_coordinates(self):
        return self.x, self.y, self.z

    def create_data(self, t):
        while len(self.gathered_data) >= self.max_mem:
            self.gathered_data.pop(0)
            self.nb_packets_dropped += 1
        self.gathered_data.append(Data(t))

    def receive(self, data, t):
        remaining_mem = max(0, self.max_mem - len(self.gathered_data))
        nb_packets_transferred = min(remaining_mem, len(data))
        self.nb_packets_dropped += (len(data) - nb_packets_transferred)
        self.gathered_data.extend(data[-nb_packets_transferred:])

    def send(self, satellite_or_antenna, t):
        # for now all data is sent instantaneously (not realistic) so flushing the gathered data is good
        satellite_or_antenna.receive(self.gathered_data.copy(), t)
        # track consumption as total data volume (MB) transmitted
        self.total_consumption += sum(d.size for d in self.gathered_data) * self.consumption_per_mb * self.distance(satellite_or_antenna)
        self.gathered_data.clear()

    def distance(self, satellite_or_antenna):
        x1, y1, z1 = self.get_cartesian_coordinates()
        x2, y2, z2 = satellite_or_antenna.get_cartesian_coordinates()
        # Approximation valid only if distance << earth radius
        return ((x2 - x1) ** 2 + (y2 - y1) ** 2 + (z2 - z1) ** 2) ** 0.5
