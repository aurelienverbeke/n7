import numpy as np


class Antenna:
    # Coordonnées cartésiennes
    x: int = 0
    y: int = 0
    z: int = 0
    # Coordonnées terrestres
    lat: float = 0
    lon: float = 0
    # Nom
    name: str = ""

    # stocke les données reçues
    datas = {}

    def __init__(self, lat, lon, name=""):
        self.lat = lat
        self.lon = lon
        self.name = name

        self.x = 6371 * np.cos(np.radians(self.lat)) * np.cos(np.radians(self.lon))
        self.y = 6371 * np.cos(np.radians(self.lat)) * np.sin(np.radians(self.lon))
        self.z = 6371 * np.sin(np.radians(self.lat))

        # stocke les données reçues
        self.datas = {}

    def get_cartesian_coordinates(self):
        return self.x, self.y, self.z

    def receive(self, data, t):
        if t not in self.datas.keys():
            self.datas[t] = []
        self.datas[t].extend(data)

    # Calcul de l'âge moyen = au bout de combien de temps il reçoit les données
    # Représente la pertinence du choix de localisation de la station de base
    def meanAge(self):
        age = 0
        numberData = 0
        for key, data_list in self.datas.items():
            for data in data_list:
                age += key - data.age
                numberData += 1
                # key le moment de récéption de la donnée
                # data.age le moment de création de la donnée
        if numberData == 0:
            return 0
        return age / numberData


def generate_antennas():
    # Antennas in Paris, New York, Tokyo, Sydney, Cape Town, Brasilia, Moscow, Mumbai, Toronto, Los Angeles, Johannesburg, Buenos Aires, Riyadh, Dubai, Singapore, Hong Kong, Barcelona, Rome, Berlin, Istanbul
    return [
        Antenna(48.8566, 2.3522, "Paris"),
        Antenna(40.7128, -74.0060, "New York"),
        Antenna(35.6895, 139.6917, "Tokyo"),
        Antenna(-33.8688, 151.2093, "Sydney"),
        Antenna(-33.9249, 18.4241, "Cape Town"),
        Antenna(-15.8267, -47.9218, "Brasilia"),
        Antenna(55.7558, 37.6173, "Moscow"),
        Antenna(19.0760, 72.8777, "Mumbai"),
        Antenna(43.6532, -79.3832, "Toronto"),
        Antenna(34.0522, -118.2437, "Los Angeles"),
        Antenna(-26.2041, 28.0473, "Johannesburg"),
        Antenna(-34.6037, -58.3816, "Buenos Aires"),
        Antenna(24.7136, 46.6753, "Riyadh"),
        Antenna(25.2048, 55.2708, "Dubai"),
        Antenna(1.3521, 103.8198, "Singapore"),
        Antenna(22.3193, 114.1694, "Hong Kong"),
        Antenna(41.3851, 2.1734, "Barcelona"),
        Antenna(41.9028, 12.4964, "Rome"),
        Antenna(52.5200, 13.4050, "Berlin"),
        Antenna(41.0082, 28.9784, "Istanbul"),
    ]
