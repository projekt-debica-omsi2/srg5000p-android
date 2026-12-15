#!/data/data/com.termux/files/usr/bin/bash
# Start calego systemu: ekran Xvfb 640x480 + VNC na 127.0.0.1:5900 (czyta go aplikacja SRG5000P) + sniffer portow ttyHS1/ttyHS3 + obudowa SRG-5000P + program.
termux-wake-lock 2>/dev/null
mkdir -p ~/rg/log
# Tryb portow: domyslnie SNIFFER (nic nie wychodzi na RS485). Prawdziwy RS485 tylko gdy swiadomie wpiszesz mostek TCP w ~/rg/rg.conf
[ -f ~/rg/rg.conf ] && . ~/rg/rg.conf
for N in 1 3; do
  rm -f "$TMPDIR/ttyHS$N"
  eval T=\$HS${N}_TCP
  if [ -n "$T" ]; then
    echo "UWAGA: ttyHS$N -> RZECZYWISTY RS485 przez mostek $T (program nadaje sam!)"
    socat -x -d -d pty,raw,echo=0,link="$TMPDIR/ttyHS$N" TCP:"$T" 2>"$HOME/rg/log/hs$N.hex" &
  else
    socat -x -d -d pty,raw,echo=0,link="$TMPDIR/ttyHS$N" CREATE:"$HOME/rg/log/hs$N.bin" 2>"$HOME/rg/log/hs$N.hex" &
  fi
done
sleep 1
exec proot-distro login debian --shared-tmp \
  --bind "$TMPDIR/ttyHS1:/dev/ttyHS1" --bind "$TMPDIR/ttyHS3:/dev/ttyHS3" -- /root/rg/session.sh
