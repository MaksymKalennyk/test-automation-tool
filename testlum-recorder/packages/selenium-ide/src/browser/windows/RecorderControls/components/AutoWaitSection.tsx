import React from 'react'
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Box,
  FormControlLabel,
  InputAdornment,
  TextField,
  Typography,
  useTheme,
} from '@mui/material'
import { ExpandMoreRounded } from '@mui/icons-material'
import { getAccordionBoxSx } from '../theme'
import { HintButton } from './HintButton'
import { CustomSwitcher } from './CustomSwitcher'

interface AutoWaitSectionProps {
  prefersDarkMode: boolean
  isAutoWaitEnabled: boolean
  onToggleAutoWait: (value: boolean) => void
  autoWaitTime: string
  handleAutoWaitTimeChange: (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => void
}

export const AutoWaitSection = ({
  prefersDarkMode,
  isAutoWaitEnabled,
  onToggleAutoWait,
  autoWaitTime,
  handleAutoWaitTimeChange,
}: AutoWaitSectionProps) => {
  const theme = useTheme()
  const accordionBoxSx = getAccordionBoxSx(theme)
  const [expanded, setExpanded] = React.useState(
    () => localStorage.getItem('__testlum:recorder:autoWaitExpanded') !== 'false'
  )

  const handleExpandChange = (_: React.SyntheticEvent, isExpanded: boolean) => {
    setExpanded(isExpanded)
    localStorage.setItem('__testlum:recorder:autoWaitExpanded', String(isExpanded))
  }

  return (
    <Accordion
      disableGutters
      expanded={expanded}
      onChange={handleExpandChange}
      sx={{ ...accordionBoxSx, mb: 2 }}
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
                d="M7.5 2.50016V0.833496H12.5V2.50016H7.5ZM9.16667 11.6668H10.8333V6.66683H9.16667V11.6668ZM7.09333 17.7402C6.18389 17.3441 5.38889 16.8057 4.70833 16.1252C4.02778 15.4446 3.48972 14.6493 3.09417 13.7393C2.69861 12.8293 2.50056 11.8607 2.5 10.8335C2.49945 9.80627 2.6975 8.83739 3.09417 7.92683C3.49083 7.01627 4.02889 6.22127 4.70833 5.54183C5.38778 4.86238 6.18306 4.32433 7.09417 3.92766C8.00528 3.531 8.97389 3.33294 10 3.3335C10.8611 3.3335 11.6875 3.47238 12.4792 3.75016C13.2708 4.02794 14.0139 4.43072 14.7083 4.9585L15.875 3.79183L17.0417 4.9585L15.875 6.12516C16.4028 6.81961 16.8056 7.56266 17.0833 8.35433C17.3611 9.146 17.5 9.97238 17.5 10.8335C17.5 11.8613 17.3019 12.8302 16.9058 13.7402C16.5097 14.6502 15.9717 15.4452 15.2917 16.1252C14.6117 16.8052 13.8164 17.3435 12.9058 17.7402C11.9953 18.1368 11.0267 18.3346 10 18.3335C8.97333 18.3324 8.00445 18.1346 7.09333 17.7402Z"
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
                d="M7.5 2.50016V0.833496H12.5V2.50016H7.5ZM9.16667 11.6668H10.8333V6.66683H9.16667V11.6668ZM7.09333 17.7402C6.18389 17.3441 5.38889 16.8057 4.70833 16.1252C4.02778 15.4446 3.48972 14.6493 3.09417 13.7393C2.69861 12.8293 2.50056 11.8607 2.5 10.8335C2.49945 9.80627 2.6975 8.83739 3.09417 7.92683C3.49083 7.01627 4.02889 6.22127 4.70833 5.54183C5.38778 4.86238 6.18306 4.32433 7.09417 3.92766C8.00528 3.531 8.97389 3.33294 10 3.3335C10.8611 3.3335 11.6875 3.47238 12.4792 3.75016C13.2708 4.02794 14.0139 4.43072 14.7083 4.9585L15.875 3.79183L17.0417 4.9585L15.875 6.12516C16.4028 6.81961 16.8056 7.56266 17.0833 8.35433C17.3611 9.146 17.5 9.97238 17.5 10.8335C17.5 11.8613 17.3019 12.8302 16.9058 13.7402C16.5097 14.6502 15.9717 15.4452 15.2917 16.1252C14.6117 16.8052 13.8164 17.3435 12.9058 17.7402C11.9953 18.1368 11.0267 18.3346 10 18.3335C8.97333 18.3324 8.00445 18.1346 7.09333 17.7402Z"
                fill="#565656"
              />
            </svg>
          )}
          <Typography variant="subtitle2">Auto Wait</Typography>
          <HintButton hint="Automatically inserts a wait command after every recorded action." />
        </Box>
      </AccordionSummary>
      <AccordionDetails sx={{ pt: 0 }}>
        <FormControlLabel
          control={
            <CustomSwitcher
              checked={isAutoWaitEnabled}
              onChange={(e: { target: { checked: any } }) =>
                onToggleAutoWait(e.target.checked)
              }
            />
          }
          label={
            <Typography variant="body2">Add Wait After Each Step</Typography>
          }
        />
        <TextField
          size="small"
          type="text"
          label="Wait time"
          value={autoWaitTime}
          onChange={handleAutoWaitTimeChange}
          disabled={!isAutoWaitEnabled}
          title="Wait duration in seconds"
          sx={{
            width: 186,
            mt: 2,
            '& .MuiOutlinedInput-root': {
              backgroundColor: (theme) =>
                theme.palette.mode === 'dark' ? '#2F3132' : undefined,
            },
          }}
          InputProps={{
            endAdornment: <InputAdornment position="end">sec</InputAdornment>,
          }}
        />
      </AccordionDetails>
    </Accordion>
  )
}
