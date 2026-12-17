import React from 'react'
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Box,
  Button,
  FormControlLabel,
  TextField,
  Typography,
  useTheme,
} from '@mui/material'
import { ExpandMoreRounded } from '@mui/icons-material'
import { getAccordionBoxSx } from '../theme'
import { HintButton } from './HintButton'
import { CustomSwitcher } from './CustomSwitcher'

interface AutoScreenshotSectionProps {
  prefersDarkMode: boolean
  isAutoScreenshotEnabled: boolean
  onToggleAutoScreenshot: (value: boolean) => void
  screenshotWidth: string
  handleScreenshotWidthChange: (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => void
  screenshotHeight: string
  handleScreenshotHeightChange: (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => void
  applyBrowserWindowResolution: () => void
}

export const AutoScreenshotSection = ({
  prefersDarkMode,
  isAutoScreenshotEnabled,
  onToggleAutoScreenshot,
  screenshotWidth,
  handleScreenshotWidthChange,
  screenshotHeight,
  handleScreenshotHeightChange,
  applyBrowserWindowResolution,
}: AutoScreenshotSectionProps) => {
  const theme = useTheme()
  const accordionBoxSx = getAccordionBoxSx(theme)
  const [expanded, setExpanded] = React.useState(
    () => localStorage.getItem('__testlum:recorder:autoScreenshotExpanded') !== 'false'
  )

  const handleExpandChange = (_: React.SyntheticEvent, isExpanded: boolean) => {
    setExpanded(isExpanded)
    localStorage.setItem('__testlum:recorder:autoScreenshotExpanded', String(isExpanded))
  }

  return (
    <Accordion
      disableGutters
      expanded={expanded}
      onChange={handleExpandChange}
      sx={{ ...accordionBoxSx }}
    >
      <AccordionSummary
        expandIcon={<ExpandMoreRounded sx={{ color: '#717374' }} />}
        sx={{ minHeight: 44 }}
      >
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          {prefersDarkMode ? (
            <svg
              width="20"
              height="20"
              viewBox="0 0 20 20"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M3.33317 3.33317H5.83317L7.49984 1.6665H12.4998L14.1665 3.33317H16.6665C17.1085 3.33317 17.5325 3.50877 17.845 3.82133C18.1576 4.13389 18.3332 4.55781 18.3332 4.99984V14.9998C18.3332 15.4419 18.1576 15.8658 17.845 16.1783C17.5325 16.4909 17.1085 16.6665 16.6665 16.6665H3.33317C2.89114 16.6665 2.46722 16.4909 2.15466 16.1783C1.8421 15.8658 1.6665 15.4419 1.6665 14.9998V4.99984C1.6665 4.55781 1.8421 4.13389 2.15466 3.82133C2.46722 3.50877 2.89114 3.33317 3.33317 3.33317ZM9.99984 5.83317C8.89477 5.83317 7.83496 6.27216 7.05356 7.05356C6.27216 7.83496 5.83317 8.89477 5.83317 9.99984C5.83317 11.1049 6.27216 12.1647 7.05356 12.9461C7.83496 13.7275 8.89477 14.1665 9.99984 14.1665C11.1049 14.1665 12.1647 13.7275 12.9461 12.9461C13.7275 12.1647 14.1665 11.1049 14.1665 9.99984C14.1665 8.89477 13.7275 7.83496 12.9461 7.05356C12.1647 6.27216 11.1049 5.83317 9.99984 5.83317ZM9.99984 7.49984C10.6629 7.49984 11.2988 7.76323 11.7676 8.23207C12.2364 8.70091 12.4998 9.3368 12.4998 9.99984C12.4998 10.6629 12.2364 11.2988 11.7676 11.7676C11.2988 12.2364 10.6629 12.4998 9.99984 12.4998C9.3368 12.4998 8.70091 12.2364 8.23207 11.7676C7.76323 11.2988 7.49984 10.6629 7.49984 9.99984C7.49984 9.3368 7.76323 8.70091 8.23207 8.23207C8.70091 7.76323 9.3368 7.49984 9.99984 7.49984Z"
                fill="#E4E4E4"
              />
            </svg>
          ) : (
            <svg
              width="20"
              height="20"
              viewBox="0 0 20 20"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M3.33317 3.33317H5.83317L7.49984 1.6665H12.4998L14.1665 3.33317H16.6665C17.1085 3.33317 17.5325 3.50877 17.845 3.82133C18.1576 4.13389 18.3332 4.55781 18.3332 4.99984V14.9998C18.3332 15.4419 18.1576 15.8658 17.845 16.1783C17.5325 16.4909 17.1085 16.6665 16.6665 16.6665H3.33317C2.89114 16.6665 2.46722 16.4909 2.15466 16.1783C1.8421 15.8658 1.6665 15.4419 1.6665 14.9998V4.99984C1.6665 4.55781 1.8421 4.13389 2.15466 3.82133C2.46722 3.50877 2.89114 3.33317 3.33317 3.33317ZM9.99984 5.83317C8.89477 5.83317 7.83496 6.27216 7.05356 7.05356C6.27216 7.83496 5.83317 8.89477 5.83317 9.99984C5.83317 11.1049 6.27216 12.1647 7.05356 12.9461C7.83496 13.7275 8.89477 14.1665 9.99984 14.1665C11.1049 14.1665 12.1647 13.7275 12.9461 12.9461C13.7275 12.1647 14.1665 11.1049 14.1665 9.99984C14.1665 8.89477 13.7275 7.83496 12.9461 7.05356C12.1647 6.27216 11.1049 5.83317 9.99984 5.83317ZM9.99984 7.49984C10.6629 7.49984 11.2988 7.76323 11.7676 8.23207C12.2364 8.70091 12.4998 9.3368 12.4998 9.99984C12.4998 10.6629 12.2364 11.2988 11.7676 11.7676C11.2988 12.2364 10.6629 12.4998 9.99984 12.4998C9.3368 12.4998 8.70091 12.2364 8.23207 11.7676C7.76323 11.2988 7.49984 10.6629 7.49984 9.99984C7.49984 9.3368 7.76323 8.70091 8.23207 8.23207C8.70091 7.76323 9.3368 7.49984 9.99984 7.49984Z"
                fill="#565656"
              />
            </svg>
          )}
          <Typography variant="subtitle2">Auto Screenshot</Typography>
          <HintButton hint="Automatically adds a fullscreen screenshot comparison after every recorded action." />
        </Box>
      </AccordionSummary>
      <AccordionDetails sx={{ pt: 0 }}>
        <FormControlLabel
          control={
            <CustomSwitcher
              checked={isAutoScreenshotEnabled}
              onChange={(e: { target: { checked: any } }) =>
                onToggleAutoScreenshot(e.target.checked)
              }
            />
          }
          label={
            <Typography variant="body2">
              Add Visual Check After Each Step
            </Typography>
          }
        />
        <Box
          sx={{
            display: 'grid',
            gap: 1,
            gridTemplateColumns: '1fr 1fr',
            mt: 2,
          }}
        >
          <TextField
            size="small"
            label="Width"
            type="text"
            value={screenshotWidth}
            onChange={handleScreenshotWidthChange}
            title="Screenshot and viewport target width in pixels"
            sx={{
              '& .MuiOutlinedInput-root': {
                backgroundColor: (theme) =>
                  theme.palette.mode === 'dark' ? '#2F3132' : undefined,
              },
            }}
          />
          <TextField
            size="small"
            label="Height"
            type="text"
            value={screenshotHeight}
            onChange={handleScreenshotHeightChange}
            title="Screenshot and viewport target height in pixels"
            sx={{
              '& .MuiOutlinedInput-root': {
                backgroundColor: (theme) =>
                  theme.palette.mode === 'dark' ? '#2F3132' : undefined,
              },
            }}
          />
        </Box>
        <Button
          sx={{ mt: 1.5, width: 172 }}
          variant="outlined"
          onClick={applyBrowserWindowResolution}
          title="Apply dimension to active playback browser window"
        >
          Apply Browser Size
        </Button>
      </AccordionDetails>
    </Accordion>
  )
}
