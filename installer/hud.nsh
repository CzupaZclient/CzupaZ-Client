 StrCpy $1 "$LOCALAPPDATA\CzupaZ\data\instances\CzupaZ-1.21.11\minecraft\mods"
 StrCpy $2 "$1\CzupaZ-HUD-2.7.2.jar"
 IfFileExists "$2" found
 StrCpy $2 "$2.disabled"
 IfFileExists "$2" found done
 found:
 MessageBox MB_YESNO|MB_ICONQUESTION "Zaktualizować HUD w profilu Fabric 1.21.11 do 2.8.3? Instalator zachowa kopię poprzedniego pliku obok oryginału z rozszerzeniem .bak. Zamknij grę przed kontynuacją." /SD IDNO IDNO done
 DetailPrint "Aktualizacja modułu Auto Sync"
 GetTempFileName $3 "$1"
 IfErrors fail
 StrCpy $4 "$3.bak"
 IfFileExists "$4" failedcopy
 StrCpy $5 "$INSTDIR\Dane\hud1.21.11.jar"
 System::Call 'kernel32::CopyFileW(w r5, w r3, i 0) i.r6'
 StrCmp $6 1 0 failedcopy
 System::Call 'kernel32::ReplaceFileW(w r2, w r3, w r4, i 0, p 0, p 0) i.r6'
 StrCmp $6 1 success
 IfFileExists "$2" failedcopy
 IfFileExists "$4" 0 failedcopy
 Rename "$4" "$2"
 failedcopy:
 Delete "$3"
 fail:
 !insertmacro Note "Aktualizacja HUD nie powiodła się. Sprawdź $2"
 MessageBox MB_OK|MB_ICONSTOP "Nie udało się zaktualizować HUD. Zamknij grę i uruchom instalator ponownie. Sprawdź folder $1."
 Abort
 success:
 !insertmacro Note "Zaktualizowano $2. Kopia poprzedniego pliku w $4"
 done:
 ClearErrors
