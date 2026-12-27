# CzupaZ Client

Kod launchera Windows, modułu HUD 1.0.0-rc1 dla Minecraft Java 1.21.11 Fabric i opcjonalnego API strojów. Launcher korzysta z Prism Portable do uruchamiania gry. Mod dodaje m.in. edytor HUD, menu pod prawym Shiftem, podgląd skórek i garderobę. Projekt jest niezależny od Mojang i Microsoft.

## Zakres

Ta wersja źródłowa obsługuje profil 1.21.11. Pozostałe profile z historycznego wydania korzystały z wcześniej zbudowanych modów. Ich plików wykonywalnych nie publikujemy. Repozytorium nie zawiera gry, bibliotek, kont, ikon aplikacji ani paczki graficznej. Do pełnego odtworzenia widoku potrzebna jest lokalna kopia zasobów CzupaZ Portable 2.8.3 lub folder instalacji RC1. To ograniczenie dotyczy także testu podglądu.

## Budowanie

W Linux lub WSL użyj JDK 21, Pythona 3.10+, curl, zip i sha256sum. W katalogu głównym uruchom poniższe polecenia. Argument importera wskazuje katalog zawierający folder Dane. Importer wybiera wyłącznie grafiki i fonty o oczekiwanych sumach SHA-256.

```sh
python3 import_assets.py /sciezka/do/CzupaZ-Portable
bash setup14
```

Skrypt pobiera narzędzia i zależności lokalnie do lib, kompiluje mod, testuje interfejs i tworzy proto/hud1.21.11.jar. Do kolejnych kompilacji służy bash package14. W osobnym profilu Fabric z Fabric API umieść jedną kopię moda w mods. Przed wymianą wcześniejszej wersji zrób kopię zapasową.

Launcher wymaga Windows x64, .NET Framework 4.8, kompilatora C# z Visual Studio Build Tools i NSIS 3.11 z obsługą amd64-unicode. Po przygotowaniu JAR uruchom w Developer PowerShell `./installer/build.ps1`. Skrypt zakłada dostępność csc.exe i makensis w PATH. Opcjonalna lokalna ikona to installer/logo.ico. Wydanie podpisane trafia do installer/CzupaZ-Setup-1.0.0-RC1.exe. Wymagania podpisu opisano poniżej. Budowanie Windows wymaga osobnego sprawdzenia na tym systemie. Deinstalator znajduje się w ustawieniach aplikacji Windows. Usunięcie programu pozostawia profile gracza.

## Synchronizacja

Testy API działają niezależnie od zasobów gry. Uruchom `node api/test.mjs` w Node.js 24. Test używa SQLite w pamięci i symulacji odpowiedzi Mojang. Przy wdrożeniu api/worker.mjs w Cloudflare Workers podłącz bazę D1 pod nazwą DB. Sprawdź endpoint /health. Możesz skonfigurować harmonogram czyszczenia wygasłych wpisów.

Własną usługę wskazuje argument JVM `-Dczupaz.api=https://nazwa.subdomena.workers.dev`. W publicznej kompilacji brak domyślnego operatora. Włącz Auto Sync w ustawieniach garderoby dopiero po zapoznaniu się z [prywatnością](PRIVACY.md).

## Code signing policy

Skrypt Windows do wydania produkcyjnego wymaga SignTool z Windows SDK i dostępnego w magazynie CurrentUser/My zaufanego certyfikatu podpisywania kodu. Ustaw CZUPAZ_CERT_THUMBPRINT na odcisk certyfikatu, a CZUPAZ_TIMESTAMP_URL na adres HTTPS serwera RFC 3161 wydawcy. Nie przechowuj kluczy w repozytorium. Skrypt podpisuje i sprawdza launcher przed pakowaniem, deinstalator w trakcie kompilacji NSIS i instalator przed nadaniem końcowej nazwy. Ten wariant korzysta z magazynu Windows. Nie jest integracją z SignPath Foundation.

Opcja `./installer/build.ps1 -Development` tworzy niepodpisany plik z końcówką -dev.exe do lokalnych testów kompilacji. Nie publikuj go jako wersji produkcyjnej. Podpisywanie wymaga testu na Windows z rzeczywistym certyfikatem.

Ta wersja nie ma podpisu cyfrowego. Nie uzyskano zatwierdzenia SignPath. Przed wydaniem sprawdzamy pochodzenie składników, wyniki testów i sposób budowania. Klucze, tokeny i pliki profili nie należą do repozytorium. Zgłoszenia błędów powinny zawierać wersję i opis odtworzenia, bez haseł, tokenów ani pełnych dzienników użytkownika.

## Licencja

Własny kod CzupaZ udostępniamy na licencji [MIT](LICENSE). Licencja nie obejmuje Minecrafta, Prism Launcher, modów pobieranych z Modrinth, grafik ani cudzych znaków towarowych. Inter ma [osobną licencję OFL](design/assets/czupazhud/OFL.txt).

## GitHub Actions

Workflow CzupaZ build uruchamia się po zmianie main lub release/** i przy pull requestach do tych gałęzi. Testuje API, kompiluje mod Fabric, launcher i instalator deweloperski. Sprawdza też integralność wypakowanych plików. Nie uruchamia gry, nie podpisuje kodu i nie tworzy publicznego wydania.

Bez oryginalnych grafik kompilacja korzysta z obrazów testowych. Takie pliki wykonywalne nie są udostępniane. Do kompilacji z grafikami ustaw zmienną repozytorium CZUPAZ_ASSETS_URL na publiczny adres HTTPS archiwum ZIP z katalogiem Dane zawierającym hud1.21.11.jar, atlas.png, logo.png, orbit.png, mono.png i winter.png. Używaj tylko zasobów dopuszczonych do dystrybucji. Importer weryfikuje sumy z assets.json. Nie wpisuj tokenów do adresu URL. Po udanym pushu z kompletem grafik niezależny pakiet testowy dla 1.21.11 pozostaje dostępny przez 7 dni w Actions.
