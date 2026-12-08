from time import sleep
import matplotlib.pyplot as plt
from matplotlib.animation import FuncAnimation
import numpy as np

from swarm import Swarm
from simulation import Simulation
from simulation_functions import simulate, simulate2
from antenna import generate_antennas

t = 0

ENORMOUS_SIZE = int(1e10)

if __name__ == "__main__":
    total_satellites = 200
    big_satellites_ratios = [0.1, 0.2, 0.3, 0.4, 0.5, 0.6]
    antennas = generate_antennas()

    def reset_antennas_datas():
        for antenna in antennas:
            antenna.datas.clear()
    
    ###
    # ANIMATION
    ###
    
    swarm_animation = Swarm(int(total_satellites*(1-big_satellites_ratios[0])), int(total_satellites*big_satellites_ratios[0]), ENORMOUS_SIZE, ENORMOUS_SIZE)

    fig = plt.figure()
    ax = fig.add_subplot(111, projection="3d")

    # Earth (simple sphere)
    u, v = np.mgrid[0 : 2 * np.pi : 30j, 0 : np.pi : 30j]
    earth_r = 6371  # Earth radius in km
    x = earth_r * np.cos(u) * np.sin(v)
    y = earth_r * np.sin(u) * np.sin(v)
    z = earth_r * np.cos(v)
    ax.plot_surface(x, y, z, alpha=0.3)

    scat = ax.scatter([], [], [])

    ax.set_xlim(-1e4, 1e4)
    ax.set_ylim(-1e4, 1e4)
    ax.set_zlim(-1e4, 1e4)

    ax.set_aspect("equal", adjustable="box")

    # Plot antennas with names
    for antenna in antennas:
        ax.scatter(
            antenna.x, antenna.y, antenna.z, color="tab:green", marker="^", s=100
        )
        ax.text(antenna.x, antenna.y, antenna.z, antenna.name, fontsize=8)
    
    # --- Animation update ---
    def update(frame):
        global t
        t += 0.2
        xs, ys, zs, colors = [], [], [], []

        for sat in swarm_animation.small_satellites:
            sat.move(t)
            xs.append(sat.x)
            ys.append(sat.y)
            zs.append(sat.z)
            colors.append("tab:blue")

        for sat in swarm_animation.big_satellites:
            sat.move(t)
            xs.append(sat.x)
            ys.append(sat.y)
            zs.append(sat.z)
            colors.append("tab:red")

        scat._offsets3d = (xs, ys, zs)
        scat.set_color(colors)
        return (scat,)

    # --- Run animation ---
    fig.anim = FuncAnimation(fig, update, frames=60, interval=16)
    ax.set_title(f"Sattelites animation for {total_satellites} satellites and {100*big_satellites_ratios[0]}% big satellites")

    ###
    # SIMULATIONS DEPENDING ON BIG SATELITES RATIO
    ###

    fig, ((ax1, ax2), (ax3, ax4)) = plt.subplots(2, 2, sharex=True)
    fig.suptitle(f"Simulation statistics for {total_satellites} satellites and infinite buffer")

    # Only little satellites (= simulation 1)
    print()
    print(f"--- Execution simulation function 1 for {total_satellites} small satellites, infinite buffer ---")
    reset_antennas_datas()
    swarm = Swarm(total_satellites, 0, ENORMOUS_SIZE, ENORMOUS_SIZE)
    simulation = Simulation(swarm, antennas, simulate)
    simulation.run(20000)
    total_mb_received, global_mean_age, total_energy, total_packets, packets_dropped = simulation.stats()

    ax1.axhline(total_mb_received, label="Simulation function 1", color="k", ls="--")
    ax2.axhline(global_mean_age, label="Simulation function 1", color="k", ls="--")
    ax3.axhline(total_energy, label="Simulation function 1", color="k", ls="--")
    ax4.axhline(total_packets, label="Simulation function 1", color="k", ls="--")

    # With big satellites (= simulation 2)
    total_mb_received_per_ratio = []
    global_mean_age_per_ratio = []
    total_energy_per_ratio = []
    total_packets_per_ratio = []

    for big_satellites_ratio in big_satellites_ratios:
        print()
        print(f"--- Execution simulation function 2 for {total_satellites} satellites and {100*big_satellites_ratio}% big satellites, infinite buffer ---")
        reset_antennas_datas()
        swarm = Swarm(int(total_satellites*(1-big_satellites_ratio)), int(total_satellites*big_satellites_ratio), ENORMOUS_SIZE, ENORMOUS_SIZE)
        simulation = Simulation(swarm, antennas, simulate2)
        simulation.run(20000)
        total_mb_received, global_mean_age, total_energy, total_packets, packets_dropped = simulation.stats()

        total_mb_received_per_ratio.append(total_mb_received)
        global_mean_age_per_ratio.append(global_mean_age)
        total_energy_per_ratio.append(total_energy)
        total_packets_per_ratio.append(total_packets)

    ax1.plot(big_satellites_ratios, total_mb_received_per_ratio, label=f"Simulation function 2")
    ax2.plot(big_satellites_ratios, global_mean_age_per_ratio, label=f"Simulation function 2")
    ax3.plot(big_satellites_ratios, total_energy_per_ratio, label=f"Simulation function 2")
    ax4.plot(big_satellites_ratios, total_packets_per_ratio, label=f"Simulation function 2")

    ax1.set_title("Total MB received")
    ax1.legend()
    ax2.set_title("Global mean age")
    ax2.legend()
    ax3.set_title("Total energy")
    ax3.legend()
    ax4.set_title("Total packets")
    ax4.legend()

    fig.supxlabel("Ratio of big satellites")
    fig.supylabel("Metrics")

    ###
    # SIMULATIONS DEPENDING ON BUFFER SIZE
    ###

    small_satellites_max_mems = list(range(10, 101, 10))
    big_satellites_max_mems = list(range(1000, 10001, 1000))
    big_satellites_ratio = 0.3

    fig, ((ax1, ax2), (ax3, ax4), (ax5, ax6)) = plt.subplots(3, 2, sharex=True)
    fig.suptitle(f"Simulation statistics for function 2, {total_satellites} satellites with {100*big_satellites_ratio}% big satellites, variable buffer")

    total_mb_received_per_buffer = []
    global_mean_age_per_buffer = []
    total_energy_per_buffer = []
    total_packets_per_buffer = []
    packets_dropped_per_buffer = []

    for i in range(min(len(small_satellites_max_mems), len(big_satellites_max_mems))):
        print()
        print(f"--- Execution simulation function 2 for {total_satellites} satellites and {100*big_satellites_ratio}% big satellites, buffer small sats {small_satellites_max_mems[i]} ---")
        reset_antennas_datas()
        swarm = Swarm(int(total_satellites*(1-big_satellites_ratio)), int(total_satellites*big_satellites_ratio), small_satellites_max_mems[i], big_satellites_max_mems[i])
        simulation = Simulation(swarm, antennas, simulate2)
        simulation.run(20000)
        total_mb_received, global_mean_age, total_energy, total_packets, packets_dropped = simulation.stats()

        total_mb_received_per_buffer.append(total_mb_received)
        global_mean_age_per_buffer.append(global_mean_age)
        total_energy_per_buffer.append(total_energy)
        total_packets_per_buffer.append(total_packets)
        packets_dropped_per_buffer.append(packets_dropped)

    ax1.plot(small_satellites_max_mems, total_mb_received_per_buffer, label=f"Simulation function 2")
    ax2.plot(small_satellites_max_mems, global_mean_age_per_buffer, label=f"Simulation function 2")
    ax3.plot(small_satellites_max_mems, total_energy_per_buffer, label=f"Simulation function 2")
    ax4.plot(small_satellites_max_mems, total_packets_per_buffer, label=f"Simulation function 2")
    ax5.plot(small_satellites_max_mems, packets_dropped_per_buffer, label=f"Simulation function 2")

    ax1.set_title("Total MB received")
    ax1.legend()
    ax2.set_title("Global mean age")
    ax2.legend()
    ax3.set_title("Total energy")
    ax3.legend()
    ax4.set_title("Total packets")
    ax4.legend()
    ax5.set_title("Total packets dropped by satellites")
    ax5.legend()

    fig.supxlabel("Small satellites buffer size (packets number)")
    fig.supylabel("Metrics")

    plt.show()
