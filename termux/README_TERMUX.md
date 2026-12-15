# Backend: oryginalny autokomputer w Termux (proot Debian)
Apka SRG5000P (APK) rysuje obudowe i pokazuje ekran programu przez VNC z tego backendu (127.0.0.1:5900, tylko lokalnie).
Instalacja: Termux (F-Droid) -> `pkg install git` -> `git clone https://github.com/projekt-debica-omsi2/srg5000p-android` -> skopiuj paczke klienta do `~/storage/shared/RG_ANDROID/paczka`
-> `cd srg5000p-android/termux && bash install_android.sh` -> start: `bash ~/rg/start_rg.sh` -> otworz apke SRG5000P.
Porty ttyHS1/ttyHS3: domyslnie sniffer. Prawdziwy RS485 tylko przez mostek TCP w ~/rg/rg.conf (rg.conf.przyklad), program nadaje wtedy sam.
UWAGA: install_android.sh szuka paczki w $HERE/paczka - skopiuj ja do folderu termux/paczka. Nietestowane. Czerwony przycisk w apce tylko odlacza ekran.
