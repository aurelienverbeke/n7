from random import randint

class Data:
    size: int = 10  # in MB
    age: int = 0  # in seconds

    def __init__(self, age):
        self.age = age
        self.size = randint(1, 10)
