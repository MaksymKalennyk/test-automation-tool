import { useMemo, useState, useEffect } from 'react'
import { useMediaQuery } from '@mui/material'
import { ThemePref } from '@seleniumhq/side-api'
import { createRecorderTheme } from '../theme'

export const useRecorderTheme = () => {
  const [themePref, setThemePref] = useState<ThemePref>('System')
  const systemPrefersDarkMode = useMediaQuery('(prefers-color-scheme: dark)')
  const prefersDarkMode =
    themePref === 'System' ? systemPrefersDarkMode : themePref === 'Dark'

  useEffect(() => {
    window.sideAPI?.state
      .getUserPrefs()
      .then((prefs) => setThemePref(prefs.themePref || 'System'))
      .catch(console.error)
  }, [])

  const theme = useMemo(
    () => createRecorderTheme(prefersDarkMode),
    [prefersDarkMode]
  )

  return { theme, prefersDarkMode }
}
