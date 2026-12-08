#!/bin/bash

mkdir -p build
cd build
printf "\n----------\nCompilation de compresser\n----------\n"
gnatmake -aI../src -f -gnata -gnatwa -g compresser.adb
printf "\n----------\nCompilation de decompresser\n----------\n"
gnatmake -aI../src -f -gnata -gnatwa -g decompresser.adb
printf "\n----------\nCompilation de test arbre huffman\n----------\n"
gnatmake -aI../src -f -gnata -gnatwa -g test_arbre_huffman.adb
printf "\n----------\nCompilation de test utils\n----------\n"
gnatmake -aI../src -f -gnata -gnatwa -g test_utils_lancement_unique.adb
gnatmake -aI../src -f -gnata -gnatwa -g test_utils_lancements_multiples.adb
printf "\n----------\nFin de compilation\n----------\n\n"
