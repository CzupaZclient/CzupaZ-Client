param([switch]$Development)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$fx = Join-Path $env:WINDIR 'Microsoft.NET\Framework64\v4.0.30319'
$refs = @('System.Xaml','System.Security','System.Web.Extensions','System.Runtime.Serialization','System.Drawing','System.Windows.Forms','System.IO.Compression','System.Xml','System.Core','System') | ForEach-Object { "/r:$fx\$_.dll" }
$refs += @('WindowsBase','PresentationCore') | ForEach-Object { "/r:$fx\WPF\$_.dll" }
if (!(Test-Path '../proto/hud1.21.11.jar')) { throw 'Build the Fabric mod first.' }
if (Test-Path App) { throw 'Move the previous App build directory before rebuilding.' }
New-Item -ItemType Directory -Path App/Dane -Force | Out-Null
$src = (Get-ChildItem '../proto/*.cs').FullName
$icons = @()
if (Test-Path logo.ico) { $icons = @('/win32icon:logo.ico','/resource:logo.ico,CzupaZ.ico') }
& csc.exe /nologo /codepage:65001 /platform:anycpu /target:winexe @icons /out:App/CzupaZ.exe @refs @src
if ($LASTEXITCODE) {throw 'C# compile failed'}
Copy-Item CzupaZ.exe.config App/
$names = @('downloads.txt','catalog.txt','libraries.txt','icons.txt','mods.txt','fabricprofile','hud1.21.11.jar','atlas.png','logo.png','orbit.png','mono.png','winter.png')
foreach($file in $names) { Copy-Item "../proto/$file" App/Dane/ }
$names | ForEach-Object { 'Delete "$INSTDIR\Dane\' + $_ + '"' } | Set-Content -Encoding ASCII files.nsh
if ($Development) {
 & makensis /WX /INPUTCHARSET UTF8 wizard.nsi
 if ($LASTEXITCODE) {throw 'Development installer build failed'}
 return
}
$pending = 'CzupaZ-Setup-1.0.0-RC1.pending.exe'
$output = 'CzupaZ-Setup-1.0.0-RC1.exe'
if ((Test-Path $pending) -or (Test-Path $output)) { throw 'Move the previous installer before rebuilding.' }
& ./sign.ps1 -File App/CzupaZ.exe
try {
 & makensis /WX /INPUTCHARSET UTF8 /DPRODUCTION wizard.nsi
 if ($LASTEXITCODE) {throw 'Installer or uninstaller signing failed'}
 & ./sign.ps1 -File $pending
 Move-Item -LiteralPath $pending -Destination $output
 Get-FileHash -Algorithm SHA256 -LiteralPath $output
} finally {
 if (Test-Path $pending) { Remove-Item -LiteralPath $pending }
}
