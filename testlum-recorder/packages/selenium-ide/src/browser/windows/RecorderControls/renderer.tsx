import React from 'react'
import renderWhenReady from 'browser/helpers/renderWhenReady'
import { Box, CssBaseline, ThemeProvider } from '@mui/material'
import { useRecorderTheme } from './hooks/useRecorderTheme'
import { useRecordingState } from './hooks/useRecordingState'
import { useRecordingConfig } from './hooks/useRecordingConfig'
import { useClipboardHandler } from './hooks/useClipboardHandler'
import { StatusBar } from './components/StatusBar'
import { NavigationCard } from './components/NavigationCard'
import { AutoWaitSection } from './components/AutoWaitSection'
import { AutoScreenshotSection } from './components/AutoScreenshotSection'
import { RecordedActionsSection } from './components/RecordedActionsSection'
import { COLORS } from 'browser/windows/RecorderControls/constants'
import { getScrollbarSx } from './theme'

const RecorderControls = () => {
  const { theme, prefersDarkMode } = useRecorderTheme()
  const state = useRecordingState()
  const config = useRecordingConfig()
  useClipboardHandler()

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Box
        sx={{
          p: 2,
          height: '100vh',
          overflowY: 'auto',
          bgcolor: prefersDarkMode
            ? COLORS.dark.bg
            : COLORS.light.bg,
          ...getScrollbarSx(prefersDarkMode),
        }}
      >
        <StatusBar
          isRecording={state.isRecording}
          prefersDarkMode={prefersDarkMode}
        />
        <NavigationCard
          prefersDarkMode={prefersDarkMode}
          urlValue={state.urlValue}
          setUrlValue={state.setUrlValue}
        />
        <AutoWaitSection
          prefersDarkMode={prefersDarkMode}
          {...config.autoWait}
        />
        <AutoScreenshotSection
          prefersDarkMode={prefersDarkMode}
          {...config.autoScreenshot}
        />
        <RecordedActionsSection
          prefersDarkMode={prefersDarkMode}
          history={state.history}
          showRecordPopup={state.showRecordPopup}
          onToggleShowRecordPopup={state.handleToggleShowRecordPopup}
        />
      </Box>
    </ThemeProvider>
  )
}

renderWhenReady(RecorderControls)
