BeknunBoomRod 1.3.0

Pelny projekt Maven dla Paper / Java 21.

Budowanie przez GitHub Actions:
1. Wgraj CALA zawartosc tego folderu do glownego katalogu repozytorium.
2. Upewnij sie, ze domyslna galaz nazywa sie main.
3. Otworz Actions i uruchom workflow Build BeknunBoomRod.
4. Po zielonym Success pobierz artifact BeknunBoomRod-JAR.
5. Rozpakuj artifact ZIP; plik JAR skopiuj do katalogu plugins serwera Paper.
6. Uruchom ponownie serwer.

Komenda: /boomrod (wymaga boomrod.give; domyslnie OP).

Uwaga: plugin wywoluje efekt wizualny eksplozji bez niszczenia blokow. Ustawia zdrowie graczy w promieniu na 4 HP (2 serca) i podpala ich, a teren podpala w ukladzie 3x3.
Wymaga serwera Paper zgodnego z API 1.21.11 oraz Java 21. Kompilacja musi byc wykonana w GitHub Actions.
