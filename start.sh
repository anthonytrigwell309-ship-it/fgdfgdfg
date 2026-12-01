#!/bin/bash
# Starts the Paper server with the SnowWars plugin.
# Place this file in your server root (same folder as paper.jar, plugins/, etc.)
# and run it with:  ./start.sh
#
# First run only: this will create eula.txt - open it and set eula=true,
# then run ./start.sh again.

SERVER_JAR="paper.jar"   # change if your server jar has a different name
MIN_RAM="2G"
MAX_RAM="4G"             # bump this up if your server lags

if [ ! -f "$SERVER_JAR" ]; then
    echo "Could not find $SERVER_JAR in this folder."
    echo "Download a Paper server build from https://papermc.io/downloads and place it here,"
    echo "or edit SERVER_JAR in this script to match the filename you downloaded."
    exit 1
fi

if [ ! -f "plugins/SnowWars.jar" ]; then
    echo "Warning: plugins/SnowWars.jar not found. Build it first with:"
    echo "  mvn clean package"
    echo "then copy target/SnowWars.jar into the plugins/ folder."
fi

java -Xms${MIN_RAM} -Xmx${MAX_RAM} \
    -XX:+UseG1GC \
    -XX:+ParallelRefProcEnabled \
    -XX:MaxGCPauseMillis=200 \
    -XX:+UnlockExperimentalVMOptions \
    -XX:+DisableExplicitGC \
    -XX:G1NewSizePercent=30 \
    -XX:G1MaxNewSizePercent=40 \
    -XX:G1HeapRegionSize=8M \
    -XX:G1ReservePercent=20 \
    -jar "$SERVER_JAR" nogui
