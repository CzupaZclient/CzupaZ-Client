Target amd64-unicode
!include "MUI2.nsh"
!define ARP "Software\Microsoft\Windows\CurrentVersion\Uninstall\CzupaZ100"
Name "CzupaZ Client 1.0.0"
!ifdef PRODUCTION
 OutFile "CzupaZ-Setup-1.0.0-RC1.pending.exe"
 !uninstfinalize 'powershell.exe -NoProfile -NonInteractive -File "sign.ps1" -File "%1"' = 0
!else
 OutFile "CzupaZ-Setup-1.0.0-RC1-dev.exe"
!endif
InstallDir "$LOCALAPPDATA\Programs\CzupaZ-1.0.0"
RequestExecutionLevel user
ManifestDPIAware true
CRCCheck force
ShowInstDetails show
VIProductVersion "1.0.0.0"
VIAddVersionKey "ProductName" "CzupaZ Client"
VIAddVersionKey "FileDescription" "Instalator CzupaZ Client x64"
VIAddVersionKey "FileVersion" "1.0.0"
VIAddVersionKey "LegalCopyright" "CzupaZ Client"
Var LogName
!if /FileExists "logo.ico"
!define MUI_ICON "logo.ico"
!define MUI_UNICON "logo.ico"
!endif
!define MUI_WELCOMEPAGE_TITLE "CzupaZ Client 1.0.0"
!define MUI_WELCOMEPAGE_TEXT "Zamknij grę i launcher. Pakiet zawiera launcher 1.0.0 i HUD 1.0.0 dla Fabric 1.21.11. Instalator zapisze program w folderze $INSTDIR i doda skróty w menu Start. First Release RC1. Przy starcie profilu launcher zachowa kopię rozpoznanego starszego HUD.$\r$\n$\r$\nGra korzysta z Prism Portable. Pierwsze uruchomienie wymaga połączenia z internetem."
!define MUI_PAGE_CUSTOMFUNCTION_LEAVE CheckRuntime
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_COMPONENTS
!insertmacro MUI_PAGE_INSTFILES
!define MUI_FINISHPAGE_RUN
!define MUI_FINISHPAGE_RUN_FUNCTION Launch
!define MUI_FINISHPAGE_RUN_TEXT "Otwórz CzupaZ Client"
!define MUI_FINISHPAGE_TEXT "Aby udostępniać strój, włącz Auto Sync w ustawieniach garderoby. Jeśli launcher się nie otworzy, wybierz CzupaZ 1.0.0 - Tryb prosty w menu Start. Dzienniki są w folderze %LOCALAPPDATA%\CzupaZ."
!define MUI_FINISHPAGE_SHOWREADME "$LogName"
!define MUI_FINISHPAGE_SHOWREADME_TEXT "Pokaż dziennik instalacji"
!define MUI_FINISHPAGE_SHOWREADME_NOTCHECKED
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_UNPAGE_FINISH
!insertmacro MUI_LANGUAGE "Polish"
!macro Note msg
 FileOpen $9 "$LogName" a
 IfErrors +4
 FileSeek $9 0 END
 FileWriteUTF16LE $9 "${msg}$\r$\n"
 FileClose $9
 ClearErrors
!macroend
Function .onInit
 CreateDirectory "$LOCALAPPDATA\CzupaZ"
 StrCpy $LogName "$LOCALAPPDATA\CzupaZ\setup-100-kreator.log"
 FileOpen $9 "$LogName" w
 IfErrors +3
 FileWriteUTF16LE /BOM $9 "CzupaZ Setup 1.0.0$\r$\n"
 FileClose $9
 ClearErrors
FunctionEnd
Function CheckRuntime
 SetRegView 64
 ReadRegDWORD $0 HKLM "SOFTWARE\Microsoft\NET Framework Setup\NDP\v4\Full" "Release"
 ${If} $0 < 528040
 SetRegView 32
 ReadRegDWORD $0 HKLM "SOFTWARE\Microsoft\NET Framework Setup\NDP\v4\Full" "Release"
 SetRegView 64
 ${EndIf}
 !insertmacro Note "NET Framework Release = $0"
 ${If} $0 < 528040
 MessageBox MB_OK|MB_ICONSTOP "Nie wykryto .NET Framework 4.8 lub nowszego. Zainstaluj go ze strony Microsoft i ponów próbę."
 Abort
 ${EndIf}
FunctionEnd
Function .onInstFailed
 !insertmacro Note "Nie udało się dokończyć instalacji."
 MessageBox MB_OK|MB_ICONSTOP "Instalacja nie została ukończona. Dziennik $LogName"
FunctionEnd
Function Launch
 SetOutPath "$INSTDIR"
 !insertmacro Note "Start CzupaZ.exe"
 Exec '"$INSTDIR\CzupaZ.exe"'
 ${If} ${Errors}
 System::Call 'kernel32::GetLastError() i.r1'
 !insertmacro Note "Blad uruchomienia Win32 $1"
 MessageBox MB_ICONSTOP "Windows nie uruchomił CzupaZ.exe. Kod $1. Sprawdź $LogName"
 Return
 ${EndIf}
 !insertmacro Note "Proces uruchomiony. Dalszy zapis w start-100.log"
FunctionEnd
Section "Launcher i tryb prosty" main
 SectionIn RO
 SetShellVarContext current
 !insertmacro Note "Pliki programu"
 SetOutPath "$INSTDIR"
 File "App\CzupaZ.exe"
 File "App\CzupaZ.exe.config"
 !insertmacro Note "Zasoby"
 SetOutPath "$INSTDIR\Dane"
 File "App\Dane\*.*"
 SetOutPath "$INSTDIR"
 ClearErrors
 DetailPrint "Sprawdzanie plików launchera i modułu Auto Sync"
 IfFileExists "$INSTDIR\CzupaZ.exe" 0 missing
 IfFileExists "$INSTDIR\CzupaZ.exe.config" 0 missing
 IfFileExists "$INSTDIR\Dane\hud1.21.11.jar" checked missing
 missing:
 !insertmacro Note "Po kopiowaniu brakuje plików. Sprawdź Historię ochrony Windows."
 MessageBox MB_OK|MB_ICONSTOP "Brakuje launchera, jego konfiguracji lub modułu HUD. Sprawdź Historię ochrony w Zabezpieczeniach Windows."
 Abort
 checked:
 !insertmacro Note "Potwierdzono obecność launchera, konfiguracji i HUD 1.21.11."
 ClearErrors

 !insertmacro Note "Skróty i deinstalator"
 WriteUninstaller "$INSTDIR\Odinstaluj.exe"
 CreateShortcut "$SMPROGRAMS\CzupaZ 1.0.0.lnk" "$INSTDIR\CzupaZ.exe"
 CreateShortcut "$SMPROGRAMS\CzupaZ 1.0.0 - Tryb prosty.lnk" "$INSTDIR\CzupaZ.exe" "--simple"
 WriteRegStr HKCU "${ARP}" "DisplayName" "CzupaZ Client 1.0.0"
 WriteRegStr HKCU "${ARP}" "DisplayVersion" "1.0.0"
 WriteRegStr HKCU "${ARP}" "DisplayIcon" "$INSTDIR\CzupaZ.exe"
 WriteRegStr HKCU "${ARP}" "InstallLocation" "$INSTDIR"
 WriteRegStr HKCU "${ARP}" "UninstallString" '"$INSTDIR\Odinstaluj.exe"'
 WriteRegDWORD HKCU "${ARP}" "NoModify" 1
 WriteRegDWORD HKCU "${ARP}" "NoRepair" 1
 ${If} ${Errors}
 !insertmacro Note "Problem podczas tworzenia skrótów lub rejestracji aplikacji"
 MessageBox MB_ICONEXCLAMATION "Sprawdź skróty i wpis aplikacji w ustawieniach Windows. Folder programu to $INSTDIR."
 ${EndIf}
 !insertmacro Note "Koniec kopiowania"
SectionEnd
Section "Skrót na pulpicie" desk
 CreateShortcut "$DESKTOP\CzupaZ 1.0.0.lnk" "$INSTDIR\CzupaZ.exe"
 IfErrors 0 +2
 MessageBox MB_ICONEXCLAMATION "Nie udało się dodać skrótu na pulpicie. Sprawdź menu Start."
SectionEnd
!insertmacro MUI_FUNCTION_DESCRIPTION_BEGIN
 !insertmacro MUI_DESCRIPTION_TEXT ${main} "Program i dwa skróty w menu Start. Tryb prosty pomija grafikę launchera."
 !insertmacro MUI_DESCRIPTION_TEXT ${desk} "Dodaje ikonę żabki na pulpicie."
!insertmacro MUI_FUNCTION_DESCRIPTION_END
Section "Uninstall"
 SetShellVarContext current
 SetRegView 64
 Delete "$INSTDIR\CzupaZ.exe"
 IfFileExists "$INSTDIR\CzupaZ.exe" 0 +3
 MessageBox MB_ICONSTOP "Zamknij CzupaZ Client i spróbuj ponownie."
 Abort
 Delete "$INSTDIR\CzupaZ.exe.config"
 !include "files.nsh"
 RMDir "$INSTDIR\Dane"
 Delete "$DESKTOP\CzupaZ 1.0.0.lnk"
 Delete "$SMPROGRAMS\CzupaZ 1.0.0.lnk"
 Delete "$SMPROGRAMS\CzupaZ 1.0.0 - Tryb prosty.lnk"
 DeleteRegKey HKCU "${ARP}"
 Delete "$INSTDIR\Odinstaluj.exe"
 RMDir "$INSTDIR"
SectionEnd
