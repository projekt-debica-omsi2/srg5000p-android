#!/data/data/com.termux/files/usr/bin/bash
# Uruchom W TERMUX: bash install_android.sh   (folder RG_ANDROID z paczka klienta w RG_ANDROID/paczka)
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
[ -d "$HOME/storage" ] || termux-setup-storage
pkg update -y
pkg install -y proot-distro socat
[ -d "$PREFIX/var/lib/proot-distro/installed-rootfs/debian" ] || proot-distro install debian
mkdir -p ~/rg; cp -r "$HERE/guest" ~/rg/ ; cp "$HERE/start_rg.sh" ~/rg/; chmod +x ~/rg/start_rg.sh
proot-distro login debian --shared-tmp --bind "$HERE:/mnt/rgsrc" -- bash /mnt/rgsrc/guest/setup_guest.sh /mnt/rgsrc/paczka
mkdir -p ~/.termux/boot; cp "$HERE/boot/rg-boot.sh" ~/.termux/boot/; chmod +x ~/.termux/boot/rg-boot.sh
echo "GOTOWE. Uruchom: bash ~/rg/start_rg.sh  (oraz zainstaluj aplikacje Termux:X11 i Termux:Boot)"
