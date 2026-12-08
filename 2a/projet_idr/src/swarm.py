from typing import List
from random import random
from satellite import Satellite
import math
import numpy as np


class Swarm:

    small_satellites: np.ndarray = None
    big_satellites: np.ndarray = None

    def __init__(
        this,
        num_small_satellites: int,
        num_big_satellites: int,
        small_satellites_max_mem: int,
        big_satellites_max_mem: int
    ) -> None:

        r = 500 + 6371  # 500km altitude in Low Earth Orbit

        this.small_satellites = this.generate_satellites(num_small_satellites, r, 0.0005, small_satellites_max_mem)
        this.big_satellites = this.generate_satellites(num_big_satellites, r, 0.0001, big_satellites_max_mem)

    def generate_satellites(self, count, r, consumption_per_mb, max_mem):
        temp_container = []

        for _ in range(count):
            phi = (random() - 0.5) * 2 * math.pi
            theta = random() * math.pi
            angle_offset = random() * 2 * math.pi

            temp_container.append(Satellite(r, phi, theta, angle_offset, consumption_per_mb, max_mem))
        
        return np.array(temp_container)

    def move_all(this, t):
        for satellite in np.concatenate((this.small_satellites, this.big_satellites)):
            satellite.move(t)