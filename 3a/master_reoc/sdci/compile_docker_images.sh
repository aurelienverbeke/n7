stages=("server" "device" "gateway" "app")

for stage in "${stages[@]}"
do
    echo "$stage"
    docker build -t "sdci_$stage" --target "$stage" dockers
done