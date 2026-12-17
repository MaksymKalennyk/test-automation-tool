import React from 'react'
import renderWhenReady from 'browser/helpers/renderWhenReady'
import {
  Box,
  CssBaseline,
  GlobalStyles,
  Paper,
  ThemeProvider,
  Typography,
} from '@mui/material'
import { useRecorderTheme } from 'browser/windows/RecorderControls/hooks/useRecorderTheme'
import { COLORS } from 'browser/windows/RecorderControls/constants'
import { useAssertConfig } from './hooks/useAssertConfig'
import { TypeSelectStep } from './components/TypeSelectStep'
import { ConfigStep } from './components/ConfigStep'

const AssertConfig = () => {
  const { theme, prefersDarkMode } = useRecorderTheme()
  const { state, selectType, save, cancel } = useAssertConfig()

  const renderStep = () => {
    if (state.step === 'config' && state.selectedType) {
      return (
        <ConfigStep
          type={state.selectedType}
          state={state}
          onSave={save}
          onCancel={cancel}
        />
      )
    }
    if (state.step === 'select-type') {
      return (
        <TypeSelectStep
          alertAvailable={state.alertAvailable}
          onContinue={selectType}
          onCancel={cancel}
        />
      )
    }
    return (
      <Typography variant="body2" color="text.secondary">
        Click an element on the page to assert…
      </Typography>
    )
  }

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      {/* The BrowserView fills a large area; keep everything but the floating
          card fully transparent so the page shows through. */}
      <GlobalStyles
        styles={{
          'html, body, #root': {
            background: 'transparent !important',
            backgroundColor: 'transparent !important',
          },
        }}
      />
      <Box
        sx={{
          p: 2,
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'flex-start',
          justifyContent: 'center',
          background: 'transparent',
        }}
      >
        <Paper
          elevation={0}
          sx={{
            width: '100%',
            p: 2,
            border: '1px solid',
            borderColor: prefersDarkMode
              ? COLORS.dark.liveBorder
              : COLORS.light.liveBorder,
          }}
        >
          {renderStep()}
        </Paper>
      </Box>
    </ThemeProvider>
  )
}

renderWhenReady(AssertConfig)
