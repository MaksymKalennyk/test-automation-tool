import React from 'react'
import {
  Accordion,
  AccordionDetails,
  AccordionSummary,
  Box,
  FormControlLabel,
  List,
  ListItem,
  ListItemText,
  Typography,
  useTheme,
} from '@mui/material'
import { ExpandMoreRounded } from '@mui/icons-material'
import { getAccordionBoxSx, getScrollbarSx } from '../theme'
import { COLORS } from '../constants'
import { HistoryEntry } from '../types'
import { HintButton } from './HintButton'
import { CustomSwitcher } from './CustomSwitcher'

interface RecordedActionsSectionProps {
  prefersDarkMode: boolean
  history: HistoryEntry[]
  showRecordPopup: boolean
  onToggleShowRecordPopup: (value: boolean) => void
}

const formatHistoryTime = (iso: string) => {
  const date = new Date(iso)
  return date.toLocaleTimeString([], {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

export const RecordedActionsSection = ({
  prefersDarkMode,
  history,
  showRecordPopup,
  onToggleShowRecordPopup,
}: RecordedActionsSectionProps) => {
  const theme = useTheme()
  const accordionBoxSx = getAccordionBoxSx(theme)
  const [expanded, setExpanded] = React.useState(
    () => localStorage.getItem('__testlum:recorder:recordedActionsExpanded') !== 'false'
  )

  const handleExpandChange = (_: React.SyntheticEvent, isExpanded: boolean) => {
    setExpanded(isExpanded)
    localStorage.setItem('__testlum:recorder:recordedActionsExpanded', String(isExpanded))
  }

  return (
    <Accordion
      disableGutters
      expanded={expanded}
      onChange={handleExpandChange}
      sx={{ mt: 1.5, ...accordionBoxSx }}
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
                d="M9.99984 17.7087C14.257 17.7087 17.7082 14.2575 17.7082 10.0003C17.7082 5.74313 14.257 2.29199 9.99984 2.29199C5.74264 2.29199 2.2915 5.74313 2.2915 10.0003C2.2915 14.2575 5.74264 17.7087 9.99984 17.7087Z"
                stroke="#E4E4E4"
                stroke-width="1.25"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
              <path
                d="M9.99967 14.1673C12.3009 14.1673 14.1663 12.3018 14.1663 10.0007C14.1663 7.69946 12.3009 5.83398 9.99967 5.83398C7.69849 5.83398 5.83301 7.69946 5.83301 10.0007C5.83301 12.3018 7.69849 14.1673 9.99967 14.1673Z"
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
                d="M9.99984 17.7082C14.257 17.7082 17.7082 14.257 17.7082 9.99984C17.7082 5.74264 14.257 2.2915 9.99984 2.2915C5.74264 2.2915 2.2915 5.74264 2.2915 9.99984C2.2915 14.257 5.74264 17.7082 9.99984 17.7082Z"
                stroke="#565656"
                stroke-width="1.25"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
              <path
                d="M9.99967 14.1668C12.3009 14.1668 14.1663 12.3013 14.1663 10.0002C14.1663 7.69898 12.3009 5.8335 9.99967 5.8335C7.69849 5.8335 5.83301 7.69898 5.83301 10.0002C5.83301 12.3013 7.69849 14.1668 9.99967 14.1668Z"
                fill="#565656"
              />
            </svg>
          )}
          <Typography variant="subtitle2">Recorded Actions</Typography>
          <HintButton hint="History of recorded actions. Works even while this panel is hidden." />
        </Box>
      </AccordionSummary>
      <AccordionDetails sx={{ pt: 0, px: 0 }}>
        <FormControlLabel
          sx={{ px: 1.5, py: 0.5, mr: 0 }}
          control={
            <CustomSwitcher
              checked={showRecordPopup}
              onChange={async (e: { target: { checked: any } }) =>
                onToggleShowRecordPopup(e.target.checked)
              }
            />
          }
          label={<Typography variant="body2">Enable success popups</Typography>}
        />
        <Box
          sx={{
            ...(history.length && {
              backgroundColor: prefersDarkMode
                ? COLORS.dark.historyBg
                : COLORS.light.historyBg,
            }),
            ml: 1.5,
            mr: 1.5,
            borderRadius: 1.5,
          }}
        >
          <List
            dense
            sx={{
              maxHeight: 240,
              overflow: 'auto',
              p: 0,
              ...getScrollbarSx(prefersDarkMode),
            }}
          >
            {!history.length ? (
              <ListItem>
                <ListItemText
                  primaryTypographyProps={{
                    sx: {
                      fontWeight: 200,
                      fontStyle: 'italic',
                      fontSize: '14px',
                      lineHeight: '140%',
                      letterSpacing: '0%',
                      color:
                        theme.palette.mode === 'dark' ? '#DADADA' : '#2C2E30',
                    },
                  }}
                  primary="No recorded actions yet..."
                />
              </ListItem>
            ) : (
              history.map((entry) => (
                <ListItem key={entry.id}>
                  <ListItemText
                    primaryTypographyProps={
                      {
                        variant: 'body2',
                        component: 'div',
                      } as any
                    }
                    secondaryTypographyProps={{ variant: 'caption' }}
                    primary={
                      <Box
                        sx={{
                          display: 'flex',
                          flexDirection: 'column',
                          gap: 0.25,
                        }}
                      >
                        <Box
                          sx={{ display: 'flex', alignItems: 'center', gap: 1 }}
                        >
                          <Box
                            component="span"
                            sx={{
                              width: 4,
                              height: 4,
                              borderRadius: '50%',
                              backgroundColor: prefersDarkMode
                                ? COLORS.dark.actionsEllipse
                                : COLORS.light.actionsEllipse,
                              flexShrink: 0,
                            }}
                          />
                          {entry.command}
                        </Box>
                        {entry.comment && (
                          <Typography
                            variant="caption"
                            sx={{
                              color: 'text.secondary',
                              pl: '12px',
                              wordBreak: 'break-word',
                            }}
                          >
                            {entry.comment}
                          </Typography>
                        )}
                      </Box>
                    }
                    secondary={formatHistoryTime(entry.createdAt)}
                  />
                </ListItem>
              ))
            )}
          </List>
        </Box>
      </AccordionDetails>
    </Accordion>
  )
}
