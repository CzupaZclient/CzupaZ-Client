#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
fetch(){
  local path="$temp/$1"
  curl -fsSL --retry 3 --proto '=https' --proto-redir '=https' "$2" -o "$path"
  echo "$3  $path" | sha256sum -c -
}
if [[ -n ${CZUPAZ_ASSETS_URL:-} ]]; then
  curl -fsSL --proto '=https' --proto-redir '=https' --max-filesize 104857600 "$CZUPAZ_ASSETS_URL" -o "$temp/assets.zip"
  /usr/bin/python3 - "$temp" <<'PY'
import sys, zipfile, pathlib
root=pathlib.Path(sys.argv[1])
with zipfile.ZipFile(root/'assets.zip') as archive:
    for name in ['hud1.21.11.jar','atlas.png','logo.png','orbit.png','mono.png','winter.png']:
        member=archive.getinfo('Dane/'+name)
        if member.file_size>32*1024*1024: raise ValueError(name)
        archive.extract(member,root)
PY
  python3 import_assets.py "$temp"
else
  echo '::notice::Graphics unavailable. Test fixtures only. No executable artifacts will be published.'
  /usr/bin/python3 ci/fixtures.py
fi
bash setup14
fetch ref.zip https://api.nuget.org/v3-flatcontainer/microsoft.netframework.referenceassemblies.net48/1.0.3/microsoft.netframework.referenceassemblies.net48.1.0.3.nupkg 8a7e348538e7eb91351696911689f49e3d4f63f8bab517432bbe159b8b1104a2
unzip -q "$temp/ref.zip" -d "$temp/ref"
fetch seven.deb https://deb.debian.org/debian/pool/main/7/7zip/7zip_25.01+dfsg-1~deb13u2_amd64.deb b2cb210bee3be6a10230b38b8645d71846d19364b157f44fd08e1a54cae1652f
dpkg-deb -x "$temp/seven.deb" "$temp/seven"
base=https://deb.debian.org/debian/pool/main/n/nsis
fetch nsis.deb "$base/nsis_3.11-1_amd64.deb" e6eb6ffb70f0df09e95dedb2d2cf55ad3c2679f7c2ae357d0c00cc4c83178690
fetch common.deb "$base/nsis-common_3.11-1_all.deb" 103a3284c1a5356efa0aba90fdfc391c3cde8e7df8726377cef0f98471584047
for pkg in nsis common; do dpkg-deb -x "$temp/$pkg.deb" "$temp/nsis"; done
args=(-noconfig -nostdlib -platform:anycpu)
for lib in System.Security System.Xaml System.Web.Extensions WindowsBase PresentationCore mscorlib System System.Core System.Xml System.Runtime.Serialization System.Drawing System.Windows.Forms System.IO.Compression; do
  args+=("-r:$temp/ref/build/.NETFramework/v4.8/$lib.dll")
done
mkdir installer/App
mkdir installer/App/Dane
cp installer/CzupaZ.exe.config installer/App/
cp proto/{downloads.txt,catalog.txt,libraries.txt,icons.txt,mods.txt,hud1.21.11.jar,fabricprofile,atlas.png,logo.png,orbit.png,mono.png,winter.png} installer/App/Dane/
mcs "${args[@]}" -target:winexe -out:installer/App/CzupaZ.exe proto/*.cs
mcs "${args[@]}" -target:exe -main:FirstTests -out:installer/App/Tests.exe proto/*.cs tests/FirstTests.cs
mono installer/App/Tests.exe
(
  cd installer
  printf 'Delete "$INSTDIR\\Dane\\%s"\n' $(ls App/Dane) > files.nsh
  NSISDIR="$temp/nsis/usr/share/nsis" "$temp/nsis/usr/bin/makensis" -WX -INPUTCHARSET UTF8 -V2 wizard.nsi
  setup=CzupaZ-Setup-1.0.0-RC1-dev.exe
  "$temp/seven/usr/lib/7zip/7z" x -o"$temp/check" "$setup"
  diff -qr App/Dane "$temp/check/Dane"
  cmp App/CzupaZ.exe "$temp/check/CzupaZ.exe"
  cmp App/CzupaZ.exe.config "$temp/check/CzupaZ.exe.config"
  test ! -f "$temp/check/Tests.exe"
)
sha256sum installer/CzupaZ-Setup-1.0.0-RC1-dev.exe proto/hud1.21.11.jar | tee checksums.txt
