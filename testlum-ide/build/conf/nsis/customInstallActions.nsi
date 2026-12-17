!define INSTALL_OPTION_ELEMENTS 7
!define CUSTOM_SILENT_CONFIG 0

Function customPreInstallActions
  DetailPrint "There are no custom pre-install actions."
FunctionEnd

Function customSilentConfigReader
  DetailPrint "There are no custom silent install actions."
FunctionEnd

Function customInstallActions
  DetailPrint "There are no custom install actions."
FunctionEnd

Function customPostInstallActions
  DetailPrint "There are no custom post-install actions."
FunctionEnd

Function un.customUninstallActions
  DetailPrint "Custom uninstall v4: removing TestlumRecorderWin (robust)"
  DetailPrint "Custom uninstall: INSTDIR=$INSTDIR"

  SetOutPath "$TEMP"

  StrCpy $R8 "$INSTDIR\TestlumRecorderWin"
  DetailPrint "Recorder uninstall: target dir = $R8"

  ${IfThen} ${Errors} ${|} Return ${|}
  IfFileExists "$R8\*.*" 0 done

  nsExec::ExecToLog 'cmd /c taskkill /F /IM TestlumRecorderWin.exe /T >nul 2>&1'
  nsExec::ExecToLog 'cmd /c taskkill /F /IM selenium-manager.exe /T >nul 2>&1'
  nsExec::ExecToLog 'cmd /c taskkill /F /IM chromedriver.exe /T >nul 2>&1'
  nsExec::ExecToLog 'cmd /c taskkill /F /IM msedgewebview2.exe /T >nul 2>&1'
  nsExec::ExecToLog 'cmd /c taskkill /F /IM electron.exe /T >nul 2>&1'
  nsExec::ExecToLog 'cmd /c taskkill /F /IM node.exe /T >nul 2>&1'
  Sleep 800

  nsExec::ExecToLog 'cmd /c attrib -R -S -H "$R8\*.*" /S /D >nul 2>&1'

  StrCpy $R0 "$TEMP\TestlumRecorderWin_del_${VER_BUILD}"
  nsExec::ExecToLog 'cmd /c rd /s /q "$R0" >nul 2>&1'

  DetailPrint "Recorder uninstall: try move to $R0"
  ClearErrors
  Rename "$R8" "$R0"
  ${If} ${Errors}
    DetailPrint "Recorder uninstall: move failed. Will try SUBST+RD."
  ${Else}
    DetailPrint "Recorder uninstall: moved ok, deleting temp copy"
    nsExec::ExecToLog 'cmd /c rd /s /q "$R0"'
    Pop $9
    DetailPrint "Recorder uninstall: rd exit=$9"
    RmDir /r "$R0"
    Goto final_check
  ${EndIf}

  StrCpy $R1 "X"
find_drive:
  IfFileExists "$R1:\*" next_drive do_subst
next_drive:
  ${If} $R1 == "Z"
    Goto no_subst
  ${EndIf}
  ${If} $R1 == "X"
    StrCpy $R1 "Y"
    Goto find_drive
  ${EndIf}
  ${If} $R1 == "Y"
    StrCpy $R1 "Z"
    Goto find_drive
  ${EndIf}

do_subst:
  DetailPrint "Recorder uninstall: subst $R1: -> $R8"
  nsExec::ExecToLog 'cmd /c subst $R1: "$R8"'
  Pop $9
  DetailPrint "Recorder uninstall: subst exit=$9"

  nsExec::ExecToLog 'cmd /c rd /s /q $R1:\'
  Pop $9
  DetailPrint "Recorder uninstall: rd via subst exit=$9"

  nsExec::ExecToLog 'cmd /c subst $R1: /d'
  Pop $9
  DetailPrint "Recorder uninstall: subst /d exit=$9"

  RmDir /r "$R8"
  Goto final_check

no_subst:
  DetailPrint "Recorder uninstall: no free drive letter for subst, trying plain rd"
  nsExec::ExecToLog 'cmd /c rd /s /q "$R8"'
  Pop $9
  DetailPrint "Recorder uninstall: plain rd exit=$9"
  RmDir /r "$R8"

final_check:
  IfFileExists "$R8\*.*" 0 done

  DetailPrint "Recorder uninstall: still exists -> schedule delete on reboot"
  SetRebootFlag true
  RMDir /r /REBOOTOK "$R8"

  Delete /REBOOTOK "$R8\*.*"

  IfFileExists "$R8\*.*" 0 done
  DetailPrint "Recorder uninstall: WARNING – $R8 still exists after /REBOOTOK (most likely locked)."

done:
  DetailPrint "Custom uninstall: end"
FunctionEnd
