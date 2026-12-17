import { createTheme, alpha, Theme } from '@mui/material'
import { COLORS } from './constants'

export const createRecorderTheme = (prefersDarkMode: boolean): Theme =>
  createTheme({
    palette: {
      mode: prefersDarkMode ? 'dark' : 'light',
      primary: {
        main: prefersDarkMode ? COLORS.dark.primary : COLORS.light.primary,
      },
      background: {
        default: prefersDarkMode ? COLORS.dark.bg : COLORS.light.bg,
        paper: prefersDarkMode ? COLORS.dark.paper : COLORS.light.paper,
      },
    },
    shape: { borderRadius: 8 },
    typography: {
      fontFamily: '"Inter", "Segoe UI", Roboto, sans-serif',
      h6: { fontSize: '0.95rem', fontWeight: 600, letterSpacing: '0.02em' },
      subtitle2: {
        fontSize: '0.75rem',
        fontWeight: 700,
        textTransform: 'uppercase',
        color: prefersDarkMode
          ? COLORS.dark.boxTitleText
          : COLORS.light.boxTitleText,
      },
    },
    components: {
      MuiButton: {
        styleOverrides: {
          root: {
            textTransform: 'none',
            fontWeight: 600,
            boxShadow: 'none',
          },
          contained: { '&:hover': { boxShadow: 'none' } },
        },
      },
      MuiTextField: {
        styleOverrides: {
          root: {
            '& .MuiOutlinedInput-root': {
              backgroundColor: prefersDarkMode
                ? alpha('#000', 0.2)
                : alpha('#fff', 0.9),
            },
          },
        },
      },
      MuiTooltip: {
        styleOverrides: {
          tooltip: {
            fontSize: '1.05rem',
          },
        },
      },
    },
  })

export const getScrollbarSx = (prefersDarkMode: boolean) => {
  const thumb = prefersDarkMode ? '255, 255, 255' : '44, 46, 48'
  return {
    scrollbarWidth: 'thin' as const,
    scrollbarColor: 'transparent transparent',
    '&::-webkit-scrollbar': {
      width: 8,
      height: 8,
    },
    '&::-webkit-scrollbar-track': {
      backgroundColor: 'transparent',
    },
    '&::-webkit-scrollbar-thumb': {
      borderRadius: 8,
      border: '2px solid transparent',
      backgroundClip: 'padding-box',
      backgroundColor: 'transparent',
      transition: 'background-color 0.2s ease',
    },
    '&:hover': {
      scrollbarColor: `rgba(${thumb}, 0.25) transparent`,
    },
    '&:hover::-webkit-scrollbar-thumb': {
      backgroundColor: `rgba(${thumb}, 0.25)`,
    },
    '&::-webkit-scrollbar-thumb:hover': {
      backgroundColor: `rgba(${thumb}, 0.4)`,
    },
  }
}

export const getAccordionBoxSx = (theme: Theme) => ({
  border: '1px solid',
  borderColor: alpha(theme.palette.text.primary, 0.08),
  bgcolor: 'background.paper',
  borderRadius: 1.5,
  overflow: 'hidden',
  '& .MuiAccordionSummary-root': {
    bgcolor: 'background.paper',
  },
  '& .MuiAccordionDetails-root': {
    bgcolor: 'background.paper',
  },
  '&::before': { display: 'none' },
  '&.Mui-expanded': { mb: 2 },
})
