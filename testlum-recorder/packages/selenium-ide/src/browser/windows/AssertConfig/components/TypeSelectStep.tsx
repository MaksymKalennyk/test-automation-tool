import React, { useState } from 'react'
import {
  Box,
  Paper,
  Radio,
  Stack,
  Typography,
  alpha,
  useTheme,
} from '@mui/material'
import VisibilityOutlinedIcon from '@mui/icons-material/VisibilityOutlined'
import CheckBoxOutlinedIcon from '@mui/icons-material/CheckBoxOutlined'
import LabelOutlinedIcon from '@mui/icons-material/LabelOutlined'
import TitleOutlinedIcon from '@mui/icons-material/TitleOutlined'
import WarningAmberOutlinedIcon from '@mui/icons-material/WarningAmberOutlined'
import { StepFooter } from './StepFooter'
import { ASSERT_TYPE_OPTIONS, AssertType, AssertTypeOption } from '../types'

const ICONS: Record<AssertType, React.ReactNode> = {
  present: <VisibilityOutlinedIcon />,
  checked: <CheckBoxOutlinedIcon />,
  attribute: <LabelOutlinedIcon />,
  title: <TitleOutlinedIcon />,
  alert: <WarningAmberOutlinedIcon />,
}

interface OptionCardProps {
  option: AssertTypeOption
  selected: boolean
  disabled: boolean
  onSelect: () => void
}

const OptionCard: React.FC<OptionCardProps> = ({
  option,
  selected,
  disabled,
  onSelect,
}) => {
  const theme = useTheme()
  return (
    <Paper
      elevation={0}
      onClick={disabled ? undefined : onSelect}
      sx={{
        display: 'flex',
        alignItems: 'center',
        gap: 1.5,
        p: 1.5,
        cursor: disabled ? 'not-allowed' : 'pointer',
        opacity: disabled ? 0.5 : 1,
        border: '1px solid',
        borderColor: selected
          ? theme.palette.primary.main
          : alpha(theme.palette.text.primary, 0.12),
        bgcolor: selected
          ? alpha(theme.palette.primary.main, 0.08)
          : 'background.paper',
        transition: 'border-color .15s ease, background-color .15s ease',
        '&:hover': disabled
          ? {}
          : { borderColor: theme.palette.primary.main },
      }}
    >
      <Box
        sx={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          flexShrink: 0,
          width: 40,
          height: 40,
          borderRadius: 1.5,
          bgcolor: alpha(theme.palette.text.primary, 0.06),
          color: selected ? theme.palette.primary.main : 'text.secondary',
        }}
      >
        {ICONS[option.type]}
      </Box>
      <Box sx={{ flexGrow: 1, minWidth: 0 }}>
        <Typography variant="body1" sx={{ fontWeight: 600, lineHeight: 1.3 }}>
          {option.label}
        </Typography>
        <Typography variant="body2" color="text.secondary">
          {option.description}
          {disabled ? ' (no active alert)' : ''}
        </Typography>
      </Box>
      <Radio checked={selected} disabled={disabled} size="small" />
    </Paper>
  )
}

interface TypeSelectStepProps {
  alertAvailable: boolean
  onContinue: (type: AssertType) => void
  onCancel: () => void
}

export const TypeSelectStep: React.FC<TypeSelectStepProps> = ({
  alertAvailable,
  onContinue,
  onCancel,
}) => {
  const [selectedType, setSelectedType] = useState<AssertType>('present')

  return (
    <>
      <Typography variant="h6" sx={{ mb: 2 }}>
        Record assertion
      </Typography>
      <Stack spacing={1.25}>
        {ASSERT_TYPE_OPTIONS.map((option) => {
          const disabled = Boolean(option.needsAlert && !alertAvailable)
          return (
            <OptionCard
              key={option.type}
              option={option}
              selected={selectedType === option.type}
              disabled={disabled}
              onSelect={() => setSelectedType(option.type)}
            />
          )
        })}
      </Stack>
      <StepFooter
        primaryLabel="Continue"
        onPrimary={() => onContinue(selectedType)}
        onCancel={onCancel}
      />
    </>
  )
}
