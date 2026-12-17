import { Switch, styled } from '@mui/material'

export const CustomSwitcher = styled(Switch)(() => ({
  padding: 8,
  '&:hover': 'none',
  '& .MuiSwitch-switchBase': {
    transitionDuration: '500ms',
    '&.Mui-checked': {
      color: '#FFFFFF',
      opacity: 1,
      '& + .MuiSwitch-track': {
        backgroundColor: '#2563EB',
        opacity: 1,
      },
    },
  },
  '& .MuiSwitch-track': {
    borderRadius: 22 / 2,
    '&::before, &::after': {
      content: '""',
      position: 'absolute',
      top: '50%',
      transform: 'translateY(-50%)',
      width: 16,
      height: 16,
    },
    '&::before': {
      left: 12,
    },
    '&::after': {
      right: 12,
    },
  },
  '& .MuiSwitch-thumb': {
    boxShadow: 'none',
    width: 16,
    height: 16,
    margin: 2,
  },
}))
