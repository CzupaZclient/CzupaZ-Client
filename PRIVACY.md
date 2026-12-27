# Prywatność w CzupaZ Client

Launcher przechowuje profile i ustawienia lokalnie w folderze CzupaZ w LocalAppData. Przygotowanie gry wymaga pobierania plików od dostawców gry, Prism, Fabric i modów. Wyszukiwanie wysyła zapytania do Modrinth. Podgląd skina może pobierać teksturę z serwera Minecraft. Dodanie listy Spotify wymaga połączenia z usługą zewnętrzną. Dostawcy połączeń mogą widzieć adres IP. Nie udostępniaj katalogów kont i dzienników publicznie.

## Garderoba

Synchronizacja internetowa wymaga adresu API oraz włączenia funkcji. Auto Sync włącza też odbiór. Odbiór przesyła do operatora identyfikatory UUID innych graczy z listy TAB. Konto do publikacji weryfikuje usługa sesji Minecraft. API otrzymuje nick, UUID, kod stroju i dane jednorazowego wyzwania. Token Minecrafta pozostaje poza API garderoby. Inni użytkownicy znający UUID mogą pobrać opublikowany kod stroju.

Wyzwanie jest ważne 90 sekund. Każdy zapis odnawia widoczność stroju na 30 dni. Fizyczne usunięcie wygasłych rekordów następuje podczas sprzątania bazy. Operator powinien skonfigurować harmonogram czyszczenia. Wyłączenie synchronizacji nie kasuje istniejącej publikacji. Wyłącz Auto Sync na wszystkich urządzeniach, skorzystaj z opcji usunięcia w garderobie, sprawdź potwierdzenie i wyłącz odbiór. Po zmianie operatora usunięcie starego wpisu wymaga połączenia z poprzednim API.

Na serwerach Minecraft z Clover Relay działa odrębna wymiana informacji o stroju z tym serwerem. Wyłączenie odbioru z chmury nie blokuje tego mechanizmu. Przed uruchomieniem własnego publicznego API opisz operatora, kontakt i zasady przechowywania danych.

## Wersja 1.0.0 RC1

Centrum zapisuje ostatni wybrany serwer, profil, preferencje i do 50 wpisów o czasie procesu Prism lokalnie. Sprawdzanie aktualizacji przy starcie jest domyślnie wyłączone. Po włączeniu launcher pyta GitHub o ostatnie publiczne wydanie. Streamer HUD ukrywa wybrane dane w nakładce CzupaZ, ale pozostałe ekrany oraz inne mody mogą pokazywać dane gracza.
