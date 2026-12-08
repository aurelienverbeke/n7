FROM node:alpine AS base

RUN apk add --update --no-cache \
        bash \
        tcpdump \
        iperf \
        busybox-extras \
        iproute2 \
        iputils \
        net-tools \
        curl

WORKDIR /app

RUN npm install express systeminformation yargs

CMD /bin/bash



FROM base AS server
COPY server.js /app/
CMD node server.js --local_ip "$IP" --local_port 8080 --local_name "$NAME"



FROM base as device
COPY device.js /app/
CMD node device.js --local_ip "$IP" --local_port 9001 --local_name "$NAME" --remote_ip "$REMOTE_IP" --remote_port 8282 --remote_name "$REMOTE_NAME" --send_period 3000



FROM base as gateway
COPY gateway.js /app/
ENV VIM_EMU_CMD "node gateway.js --local_ip '$IP' --local_port 8282 --local_name '$NAME' --remote_ip '$REMOTE_IP' --remote_port 8181 --remote_name '$REMOTE_NAME'"
ENV VIM_EMU_CMD_STOP "echo 'Stopping the container...'"



FROM base as app
COPY app.js /app/
CMD node app.js --remote_ip "$REMOTE_IP" --remote_port 8080 --device_name "$DEVICE_NAME" --send_period 5000