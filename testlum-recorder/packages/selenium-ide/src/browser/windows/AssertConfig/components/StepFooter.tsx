import React from 'react'
import { Box, Button } from '@mui/material'

interface StepFooterProps {
  primaryLabel: string
  onPrimary: () => void
  primaryDisabled?: boolean
  onCancel: () => void
}

export const StepFooter: React.FC<StepFooterProps> = ({
  primaryLabel,
  onPrimary,
  primaryDisabled,
  onCancel,
}) => (
  <Box sx={{ display: 'flex', justifyContent: 'flex-end', gap: 1, mt: 3 }}>
    <Button variant="text" color="inherit" onClick={onCancel}>
      Cancel
    </Button>
    <Button
      variant="contained"
      onClick={onPrimary}
      disabled={primaryDisabled}
    >
      {primaryLabel}
    </Button>
  </Box>
)
