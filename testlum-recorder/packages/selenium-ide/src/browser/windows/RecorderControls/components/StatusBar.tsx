import React from 'react'
import { Box, Button, Typography, alpha, useTheme } from '@mui/material'
import { FiberManualRecord, VisibilityOffRounded } from '@mui/icons-material'
import { ipcRenderer } from 'electron'
import { COLORS } from '../constants'

interface StatusBarProps {
  isRecording: boolean
  prefersDarkMode: boolean
}

export const StatusBar = ({ isRecording, prefersDarkMode }: StatusBarProps) => {
  const theme = useTheme()

  const hideRecorderControls = async () => {
    await ipcRenderer.invoke('recorder-controls:toggle-panel')
  }

  return (
    <Box
      sx={{
        mb: 2,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        gap: 1,
      }}
    >
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          gap: 1,
          px: 1.5,
          py: 0.5,
          borderRadius: 10,
          bgcolor: isRecording
            ? prefersDarkMode
              ? COLORS.dark.liveFill
              : COLORS.light.liveFill
            : alpha(theme.palette.text.primary, 0.05),
          border: `1px solid ${
            isRecording
              ? prefersDarkMode
                ? COLORS.dark.liveBorder
                : COLORS.light.liveBorder
              : alpha(theme.palette.text.primary, 0.15)
          }`,
        }}
      >
        <FiberManualRecord
          sx={{
            fontSize: 12,
            color: isRecording
              ? prefersDarkMode
                ? COLORS.dark.liveText
                : COLORS.light.liveText
              : '#666',
            animation: isRecording ? 'pulse 2s infinite' : 'none',
            '@keyframes pulse': {
              '0%': { opacity: 1 },
              '50%': { opacity: 0.4 },
              '100%': { opacity: 1 },
            },
          }}
        />
        <Typography
          variant="caption"
          sx={{
            fontWeight: 700,
            color: isRecording
              ? prefersDarkMode
                ? COLORS.dark.liveText
                : COLORS.light.liveText
              : 'text.secondary',
          }}
        >
          {isRecording ? 'LIVE' : 'IDLE'}
        </Typography>
      </Box>

      <Button
        size="small"
        variant="text"
        startIcon={<VisibilityOffRounded />}
        onClick={hideRecorderControls}
        sx={{
          alignSelf: 'flex-start',
          mb: 2,
          gap: 1,
          marginTop: 2,
          color: COLORS.shared.hideButton,
        }}
        title="Hide Recording Controls"
      >
        Hide Recording Controls
      </Button>
    </Box>
  )
}
