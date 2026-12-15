#!/data/data/com.termux/files/usr/bin/bash
# Uruchom W TERMUX: bash install_android.sh   (folder RG_ANDROID z paczka klienta w RG_ANDROID/paczka)
set -e
HERE="$(cd "$(dirname "$0")" && pwd)"
[ -d "$HOME/storage" ] || termux-setup-storage
pkg update -y
pkg install -y proot-distro socat
[ -d "$PREFIX/var/lib/proot-distro/installed-rootfs/debian" ] || proot-distro install debian
mkdir -p ~/rg; cp -r "$HERE/guest" ~/rg/ ; cp "$HERE/start_rg.sh" ~/rg/; chmod +x ~/rg/start_rg.sh
# Paczka klienta: folder RG_ANDROID/paczka ALBO zip pobrany na telefon (np. z Dysku do Pobranych) - sam rozpakuje
PAK="${RG_PAK:-$HOME/storage/shared/RG_ANDROID/paczka}"
if [ ! -d "$PAK" ]; then
  Z="$(ls -t "$HOME"/storage/shared/Download/*paczka*klienta*.zip "$HOME"/storage/shared/Download/*paczka*.zip 2>/dev/null | head -1)"
  if [ -n "$Z" ]; then pkg install -y unzip; mkdir -p "$HOME/rg/paczka"; unzip -oq "$Z" -d "$HOME/rg/paczka"; PAK="$HOME/rg/paczka"; fi
fi
[ -d "$PAK" ] || [ -d "$HERE/paczka" ] && { [ -d "$PAK" ] || PAK="$HERE/paczka"; }
[ -d "$PAK" ] || { echo "Brak paczki klienta: pobierz zip (paczka_dla_klienta...zip) do Pobranych albo wrzuc folder do RG_ANDROID/paczka"; exit 1; }
proot-distro login debian --shared-tmp --bind "$HERE:/mnt/rgsrc" --bind "$PAK:/mnt/rgpkg" -- bash /mnt/rgsrc/guest/setup_guest.sh /mnt/rgpkg
mkdir -p ~/.termux/boot; cp "$HERE/boot/rg-boot.sh" ~/.termux/boot/; chmod +x ~/.termux/boot/rg-boot.sh
echo "GOTOWE. Uruchom: bash ~/rg/start_rg.sh  (oraz zainstaluj aplikacje Termux:X11 i Termux:Boot)"
