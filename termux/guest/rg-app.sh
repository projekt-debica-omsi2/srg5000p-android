#!/bin/sh
# start|stop|status oryginalnego autokomputer (ARM) w proot-Debian. Natywnie (jesli CPU ma AArch32) albo przez qemu-arm-static.
PID=/tmp/rg-app.pid; LOG=/root/rg/autokomputer.out
runner() {
  if /lib/ld-linux-armhf.so.3 --version >/dev/null 2>&1; then
    LD_PRELOAD=/opt/rgshim.so exec /opt/autokomputer -platform xcb
  else
    exec qemu-arm-static -E LD_PRELOAD=/opt/rgshim.so -L / /opt/autokomputer -platform xcb
  fi
}
case "$1" in
 start) [ -f $PID ] && kill -0 "$(cat $PID)" 2>/dev/null && exit 0
        mkdir -p /root/rg; export DISPLAY=:0 LANG=pl_PL.UTF-8 HOME=/root QT_QPA_PLATFORM=xcb
        ( runner ) >>$LOG 2>&1 & echo $! > $PID ;;
 stop)  [ -f $PID ] && kill "$(cat $PID)" 2>/dev/null; pkill -f /opt/autokomputer 2>/dev/null; rm -f $PID ;;
 status) if [ -f $PID ] && kill -0 "$(cat $PID)" 2>/dev/null; then echo active; else echo inactive; fi ;;
esac
