# CzupaZ 1.0.0 RC1

Wersja do testów dla Windows x64, .NET Framework 4.8 i Minecraft Java 1.21.11. Instalator oraz launcher nie zostały podpisane. Nie wyłączaj zabezpieczeń Windows. W przypadku blokady poczekaj na podpisane wydanie.

## Pierwsze uruchomienie

1. Zamknij grę i Prism. Zachowaj kopię folderu %LOCALAPPDATA%\\CzupaZ przed migracją. Instalator RC1 korzysta z osobnego katalogu programu i współdzieli dane poprzednika.
2. Wybierz Konto. Po pobraniu Prism dodaj konto Microsoft z Minecraft Java w menedżerze kont Prism i zamknij Prism.
3. Wybierz profil w Centrum. Standard korzysta z dotychczasowej instancji. PvP, Survival i FPS Boost mają własne światy, mody i początkowe ustawienia HUD. Vanilla nie ładuje Fabric. RAM dobierany jest przy tworzeniu instancji.
4. Kliknij GRAJ. Pierwsze pobieranie gry i Javy wymaga internetu. Przycisk Serwer zapamiętuje jeden adres. Historia dotyczy procesu Prism i może obejmować czas poza grą.

## Co sprawdzić

- Przeciąganie skina na ekranie startowym, animację logo, tryb Eco i spowolnienie odświeżania w tle.
- Centrum udostępnia galerię PNG, import i eksport wybranych pól HUD oraz kopię przy imporcie. Przywracanie dotyczy ostatniego zapisanego pliku. Zmiany kamery obowiązują od startu gry.
- Streamer HUD ukrywa wybrane dane w menu i nakładce CzupaZ. Nie ukrywa czatu, TAB, wszystkich ekranów i innych modów.
- Przycisk nagrywania wyszukuje ReplayMod na Modrinth. Nagrywanie wymaga instalacji kompatybilnego moda i testu z pozostałymi modami.
- Skaner analizuje główne pliki JAR Fabric, powtórzone ID i bezwarunkowe deklaracje breaks. Nie rozwiązuje wszystkich zależności. Napraw sprawdza pakiet modów, odtwarza HUD i obsługuje niekompletny folder Prism bez pliku programu. Nie usuwa samodzielnie modów użytkownika.
- W garderobie First Release zajmuje miejsce wariantu Północ Frost (ID 38). Jest dostępny dla wszystkich użytkowników RC1. Starsze klienty widzą wcześniejszy wzór. Do synchronizacji potrzebne są zgodne klienty, skonfigurowane API i włączenie synchronizacji.
- Sprawdzanie wydań w GitHub jest opcjonalne. Instalacja aktualizacji pozostaje ręczna. W profilu Standard można cofnąć migrację ze znanej wersji 2.8.3 i ponownie uruchomić stary launcher ze starego skrótu. Nie cofa to ustawień, światów ani modów użytkownika.

## Zakres weryfikacji

Automatyczne testy logiki C#, Java i lokalnego API nie zastępują uruchomienia gry na Windows. Przed wydaniem produkcyjnym potrzebne są czyste maszyny Windows 10 i 11, logowanie i wznowienie sesji, test pobierania po przerwaniu połączenia, środowisko 8 GB, pomiary obciążenia i dwie prawdziwe sesje graczy. Publiczny kod obejmuje 1.21.11. Instalator przekazany do prywatnych testów dodatkowo udostępnia archiwalne profile Beta.
