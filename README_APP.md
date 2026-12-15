# SRG-5000P – natywna aplikacja Android (Kotlin, bez HTML/WebView)

Projekt Android Studio. Obudowa rysowana natywnie (Canvas), w "ekranie" tester ramek RGPROTOCOL przez konwerter USB-RS485 (OTG).
**To NIE jest oryginalny program autokomputer** (ten jest binarką Linux/Qt5 i nie da się go wbudować w natywną aplikację APK) – to nowa aplikacja
z potwierdzonym formatem ramki z analizy kodu. Pełny oryginalny system na telefonie = wersja Termux (RG_ANDROID.zip).

## Budowanie
Android Studio -> Open -> ten folder -> Sync (potrzebuje internetu: Google, Maven Central, JitPack) -> Run / Build APK.

## Obsluga (przyciski wg zdjecia)
- ▷1/▷2: adres -1/+1 (0–63; start 17). ▷3/▷4: komenda poprzednia/nastepna.
- ⊘: polacz/rozlacz konwerter USB. ⇄: predkosc 4800/9600/19200 (9600 8N1 NIEPOTWIERDZONE dla tablic).
- ENTER: pokazuje dokladna ramke i pyta o zatwierdzenie; dopiero "Potwierdzam" nadaje JEDNA ramke.
- C: czyszczenie logu; dlugie przytrzymanie C: TRYB ZAPISU (komendy 0x0A wyczysc, 0x08 wyswietl) po potwierdzeniu.
- Czerwony: wyjscie (z potwierdzeniem). Stacyjka/czytnik/czujnik: tylko wyglad.

## Bezpieczenstwo
Nic nie wysyla sie po starcie/polaczeniu/zmianie adresu; zero skanowania adresow, zero petli; brak 0x38 (reset), brak komend zmieniajacych adres/konfiguracje/firmware.
RTS/DTR nietkniete. Odpowiedzi (RX) sa tylko logowane.

## Status
Kod napisany bez mozliwosci kompilacji (brak Android SDK w moim srodowisku) – moga trafic sie drobne bledy kompilacji. Nie testowane na telefonie ani sprzecie.
Brak komendy tekstowej 0x3B (wymaga edytora tekstu) – do dodania.
