# SRG-5000P na Androidzie
- **APK** (folder app/): natywna obudowa SRG-5000P (Canvas) + klient VNC. W otworze ekran oryginalnego programu, dotyk = mysz, przyciski = klawisze (F1-F6, Backspace=C, Enter - HIPOTETYCZNE).
  Dlugie przytrzymanie ⊘: zmiana adresu VNC (domyslnie 127.0.0.1:5900). Czerwony: odlacz/podlacz ekran (nie wylacza programu).
- **Backend** (folder termux/): oryginalny program ARM w Termux/proot + Xvfb 640x480 + x11vnc. Patrz termux/README_TERMUX.md.
Nietestowane na sprzecie. Paczki klienta (program) NIE ma w repo.
