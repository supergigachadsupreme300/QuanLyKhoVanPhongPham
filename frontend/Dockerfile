FROM maven:3.9-eclipse-temurin-17

# GUI + VNC + noVNC for the Swing desktop app
RUN apt-get update && apt-get install -y --no-install-recommends \
        xvfb x11vnc websockify novnc fluxbox xauth x11-utils \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
# parent pom
COPY pom.xml .
# module poms
COPY backend/pom.xml backend/
COPY frontend/pom.xml frontend/
RUN --mount=type=cache,target=/root/.m2 mvn -q -N install -DskipTests
# source
COPY frontend/src frontend/src

ENV DISPLAY=:99
ENV API_URL=http://backend:8080/api

RUN printf '%s\n' \
'#!/bin/bash' \
'rm -f /tmp/.X99-lock /tmp/.X11-unix/X99 /tmp/.Xauthority' \
'XAUTHORITY=/tmp/.Xauthority' \
'export XAUTHORITY' \
'xauth -q -f /tmp/.Xauthority add :99 . "$(mcookie)"' \
'Xvfb :99 -screen 0 1280x800x24 -ac -nolisten tcp -auth /tmp/.Xauthority &' \
'for i in $(seq 1 50); do xdpyinfo -display :99 >/dev/null 2>&1 && break; sleep 0.2; done' \
'x11vnc -display :99 -auth /tmp/.Xauthority -nopw -forever -shared -bg -rfbport 5900 -xkb' \
'websockify --web=/usr/share/novnc 6080 localhost:5900 &' \
'exec mvn -q -pl frontend compile exec:java -Dexec.mainClass=com.quanlykhov.ui.MainFrame' \
> /usr/local/bin/start-frontend.sh && chmod +x /usr/local/bin/start-frontend.sh

EXPOSE 6080

CMD ["/usr/local/bin/start-frontend.sh"]