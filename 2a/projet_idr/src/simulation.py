import numpy as np

class Simulation:
    swarm = None
    antennas = None
    simulation_function = None

    def __init__(self, swarm, antennas, simulation_function=None):
        self.swarm = swarm
        self.antennas = antennas
        self.simulation_function = simulation_function

    def step(self, t):
        self.swarm.move_all(t)
        if self.simulation_function:
            self.simulation_function(self.swarm, self.antennas, t)

    def run(self, steps):
        for t in range(steps):
            self.step(t)

    def stats(self):
        print()
        print("--- Simulation stats ---")
        total_packets = sum(
            len(data_group)
            for antenna in self.antennas
            for data_group in antenna.datas.values()
        )
        total_mb_received = sum(
            data.size
            for antenna in self.antennas
            for data_group in antenna.datas.values()
            for data in data_group
        )
        print(f"Total data packets received by antennas: {total_packets}")
        print(f"Total data volume received by antennas: {total_mb_received} MB")

        # global mean age
        age_sum = 0
        ndata = 0
        for antenna in self.antennas:
            for t, data_group in antenna.datas.items():
                for data in data_group:
                    age_sum += t - data.age
                    ndata += 1
        global_mean_age = age_sum / ndata if ndata else 0
        print(f"Global mean data age: {global_mean_age:.2f} seconds")

        for antenna in self.antennas:
            total_size = sum(
                data.size
                for data_group in antenna.datas.values()
                for data in data_group
            )
            total_count = sum(len(data_group) for data_group in antenna.datas.values())
            print(
                f"Antenna {antenna.name} received {total_size} MB in {total_count} packets. Mean reception time: {antenna.meanAge():.2f} seconds."
            )

        # Energy / consumption stats (we track MB transmitted by satellites)
        small_sats = self.swarm.small_satellites
        big_sats = self.swarm.big_satellites
        total_energy = sum(s.total_consumption for s in np.concatenate((small_sats, big_sats)))
        small_energy = sum(s.total_consumption for s in small_sats)
        big_energy = sum(s.total_consumption for s in big_sats)
        n_small = len(small_sats)
        n_big = len(big_sats)
        avg_energy_small = small_energy / n_small if n_small else 0
        avg_energy_big = big_energy / n_big if n_big else 0
        total_packets_dropped = sum(s.nb_packets_dropped for s in np.concatenate((small_sats, big_sats)))
        print(f"Total energy consumption (MB transmitted): {total_energy} MB")
        print(f"Small sats total/avg: {small_energy} MB / {avg_energy_small:.2f} MB")
        print(f"Big sats total/avg: {big_energy} MB / {avg_energy_big:.2f} MB")
        print(f"Total packets dropped: {total_packets_dropped}")
        print()

        return total_mb_received, global_mean_age, total_energy, total_packets, total_packets_dropped
