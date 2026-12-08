import numpy as np

# First simulation: any satellite transfers its data to an antenna if it is close enough
def simulate(swarm, antennas, t):
    antenna_range_km = 510 # ~11°

    satellites = np.concatenate((
        swarm.small_satellites,
        swarm.big_satellites
    ))

    # Positions satellites -> (N, 3)
    sat_pos = np.array([(s.x, s.y, s.z) for s in satellites])

    # Positions antennes -> (M, 3)
    ant_pos = np.array([(a.x, a.y, a.z) for a in antennas])

    # Distances au carré
    diff = sat_pos[:, None, :] - ant_pos[None, :, :]
    dist2 = np.sum(diff**2, axis=2)  # (N, M)

    # Antenne la plus proche pour chaque satellite
    nearest_idx = np.argmin(dist2, axis=1)

    # Distance minimale
    nearest_dist2 = dist2[np.arange(len(satellites)), nearest_idx]

    # Envoi seulement si dans la portée
    in_range = nearest_dist2 <= antenna_range_km**2

    for sat_i in np.where(in_range)[0]:
        ant_i = nearest_idx[sat_i]
        satellites[sat_i].send(antennas[ant_i], t)



# Second simulation: small satellites transfer their data to big satellites
# if they are close enough, big satellites transfer their data to an antenna if they are close enough
def simulate2(swarm, antennas, t):
    relay_range_km = 100
    # Relay satellites can use a stronger downlink budget.
    big_to_antenna_range_km = 600 # ~33°

    smalls = swarm.small_satellites
    bigs = swarm.big_satellites

    # Small satellites to big satellites first so relayed data can be forwarded
    # in the same simulation step.
    small_pos = np.array([(s.x, s.y, s.z) for s in smalls])  # (Ns, 3)
    big_pos = np.array([(b.x, b.y, b.z) for b in bigs])      # (Nb, 3)

    # Distances squared
    diff = small_pos[:, None, :] - big_pos[None, :, :]
    dist2 = np.sum(diff**2, axis=2)

    # Nearest big satellite for each small satellite
    nearest_big_idx = np.argmin(dist2, axis=1)

    nearest_big_dist2 = dist2[
        np.arange(len(smalls)),
        nearest_big_idx
    ]

    in_range = nearest_big_dist2 <= relay_range_km**2

    for small_i in np.where(in_range)[0]:
        big_i = nearest_big_idx[small_i]
        smalls[small_i].send(bigs[big_i], t)

    # Big satellites to antennas
    antenna_pos = np.array([(a.x, a.y, a.z) for a in antennas])

    diff = big_pos[:, None, :] - antenna_pos[None, :, :]
    dist2 = np.sum(diff**2, axis=2)

    nearest_ant_idx = np.argmin(dist2, axis=1)

    nearest_ant_dist2 = dist2[
        np.arange(len(bigs)),
        nearest_ant_idx
    ]

    in_range = nearest_ant_dist2 <= big_to_antenna_range_km**2

    for big_i in np.where(in_range)[0]:
        ant_i = nearest_ant_idx[big_i]
        bigs[big_i].send(antennas[ant_i], t)