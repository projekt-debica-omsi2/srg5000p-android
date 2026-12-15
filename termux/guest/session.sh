#!/bin/sh
# Ekran 640x480 (jak oryginalny wyswietlacz) + VNC tylko na localhost:5900 + program. Aplikacja SRG5000P pokazuje ten ekran w obudowie.
export DISPLAY=:0
Xvfb :0 -screen 0 640x480x24 -ac -nolisten tcp >/root/rg/xvfb.log 2>&1 &
sleep 2
x11vnc -display :0 -localhost -nopw -forever -shared -rfbport 5900 -noxdamage -quiet >/root/rg/x11vnc.log 2>&1 &
sleep 1
/usr/local/bin/rg-app.sh start
exec tail -f /dev/null
