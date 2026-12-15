#!/bin/bash
# Uruchamiany WEWNATRZ proot-Debiana (jako root) przez install_android.sh.
set -e
P="${1:-/mnt/rgpkg}"   # folder z paczka klienta (autokomputer, .db, zapowiedzi mp3)
export DEBIAN_FRONTEND=noninteractive
dpkg --add-architecture armhf
apt-get update -qq
apt-get install -y -qq qemu-user-static xvfb x11vnc socat x11-utils fonts-dejavu-core locales ca-certificates gcc-arm-linux-gnueabihf libc6-dev-armhf-cross libc6:armhf
# biblioteki armhf: nazwy roznia sie w Debianie 13 (t64) - probujemy obu
for p in libqt5widgets5 libqt5gui5 libqt5core5a libqt5network5 libqt5xml5 libqt5sql5 libqt5sql5-sqlite libqt5script5 libqt5positioning5 libqt5multimedia5 libqt5multimedia5-plugins libcurl4 libvorbisfile3 libmad0 libopus0 libuuid1 libudev1 libasound2 libxcb-xinerama0 libxcb-icccm4 libxcb-image0 libxcb-keysyms1 libxcb-render-util0 libxcb-xkb1 libxkbcommon-x11-0 fonts-ubuntu; do
  apt-get install -y -qq "$p:armhf" 2>/dev/null || apt-get install -y -qq "${p}t64:armhf" 2>/dev/null || apt-get install -y -qq "$p" 2>/dev/null || echo "UWAGA: brak pakietu $p"
done
sed -i 's/# pl_PL.UTF-8/pl_PL.UTF-8/' /etc/locale.gen; locale-gen >/dev/null; fc-cache -f
SRC="$(find "$P" -maxdepth 3 -name autokomputer -type f -printf '%h\n' | head -1)"; [ -n "$SRC" ] || { echo "brak autokomputer w $P"; exit 1; }
install -d /opt /data/cfg /mnt/usb/data/mp3 /mnt/usb/mstr /root/.config/RGPlus /root/rg
install -m 777 "$SRC/autokomputer" /opt/autokomputer
cp "$SRC"/*.db /data/ 2>/dev/null || true; cp "$SRC"/*.db /mnt/usb/data/ 2>/dev/null || true
[ -d "$SRC/zapowiedzi mp3" ] && cp -r "$SRC/zapowiedzi mp3/." /mnt/usb/data/mp3/
find "$SRC" -maxdepth 1 -name '.*' ! -name . ! -name .. -exec cp -a {} /root/ \; 2>/dev/null || true
G="$(dirname "$0")"
arm-linux-gnueabihf-gcc -O2 -shared -fPIC -o /opt/rgshim.so "$G/rgshim.c" -ldl
install -m 755 "$G/rg-app.sh" /usr/local/bin/rg-app.sh
install -m 755 "$G/session.sh" /root/rg/session.sh
echo "OK: guest skonfigurowany"
