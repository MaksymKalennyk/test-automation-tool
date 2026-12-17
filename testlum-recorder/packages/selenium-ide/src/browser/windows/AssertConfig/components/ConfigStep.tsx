import React, { useMemo, useState } from 'react'
import {
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
} from '@mui/material'
import { StepFooter } from './StepFooter'
import { ASSERT_TYPE_OPTIONS, AssertConfigState, AssertType } from '../types'

interface ConfigStepProps {
  type: AssertType
  state: AssertConfigState
  onSave: (config: Record<string, unknown>) => void
  onCancel: () => void
}

const AttributeConfig: React.FC<{
  state: AssertConfigState
  onSave: (config: Record<string, unknown>) => void
  onCancel: () => void
}> = ({ state, onSave, onCancel }) => {
  const attributes = state.element?.attributes ?? []
  const [attributeName, setAttributeName] = useState<string>(
    attributes.some((a) => a.name === 'innerText')
      ? 'innerText'
      : attributes.find((a) => a.value.trim())?.name ??
        attributes[0]?.name ??
        ''
  )

  const attributeValue = useMemo(
    () => attributes.find((a) => a.name === attributeName)?.value ?? '',
    [attributes, attributeName]
  )

  return (
    <>
      <Typography variant="h6" sx={{ mb: 2 }}>
        Assert element attribute
      </Typography>
      <FormControl fullWidth size="small" sx={{ mb: 2 }}>
        <InputLabel id="attr-name-label">Attribute</InputLabel>
        <Select
          labelId="attr-name-label"
          label="Attribute"
          value={attributeName}
          onChange={(e) => setAttributeName(e.target.value)}
        >
          {attributes.map((attr) => (
            <MenuItem key={attr.name} value={attr.name}>
              {attr.name}
            </MenuItem>
          ))}
        </Select>
      </FormControl>
      <TextField
        fullWidth
        size="small"
        label="Value"
        value={attributeValue}
        placeholder="(empty)"
        multiline
        maxRows={8}
        InputProps={{ readOnly: true }}
      />
      <StepFooter
        primaryLabel="Save"
        primaryDisabled={!attributeName || !attributeValue.trim()}
        onPrimary={() => onSave({ attributeName, attributeValue })}
        onCancel={onCancel}
      />
    </>
  )
}

const TextValueConfig: React.FC<{
  title: string
  label: string
  initialValue: string
  field: string
  requireValue?: boolean
  onSave: (config: Record<string, unknown>) => void
  onCancel: () => void
}> = ({
  title,
  label,
  initialValue,
  field,
  requireValue,
  onSave,
  onCancel,
}) => {
  const [value, setValue] = useState<string>(initialValue)
  return (
    <>
      <Typography variant="h6" sx={{ mb: 2 }}>
        {title}
      </Typography>
      <TextField
        fullWidth
        size="small"
        label={label}
        value={value}
        onChange={(e) => setValue(e.target.value)}
      />
      <StepFooter
        primaryLabel="Save"
        primaryDisabled={requireValue && !value.trim()}
        onPrimary={() => onSave({ [field]: value })}
        onCancel={onCancel}
      />
    </>
  )
}

const PresenceConfig: React.FC<{
  type: AssertType
  state: AssertConfigState
  onSave: (config: Record<string, unknown>) => void
  onCancel: () => void
}> = ({ type, state, onSave, onCancel }) => {
  const option = ASSERT_TYPE_OPTIONS.find((o) => o.type === type)
  const text = state.element?.textContent
  return (
    <>
      <Typography variant="h6" sx={{ mb: 2 }}>
        {option?.label}
      </Typography>
      <Typography variant="body2" color="text.secondary">
        {option?.description}
      </Typography>
      {text ? (
        <Typography variant="body2" sx={{ mt: 1.5, fontStyle: 'italic' }}>
          Selected element: “{text.slice(0, 80)}”
        </Typography>
      ) : null}
      <StepFooter
        primaryLabel="Save"
        onPrimary={() => onSave({})}
        onCancel={onCancel}
      />
    </>
  )
}

export const ConfigStep: React.FC<ConfigStepProps> = ({
  type,
  state,
  onSave,
  onCancel,
}) => {
  switch (type) {
    case 'attribute':
      return <AttributeConfig state={state} onSave={onSave} onCancel={onCancel} />
    case 'title':
      return (
        <TextValueConfig
          title="Assert page title"
          label="Title"
          field="title"
          requireValue
          initialValue={state.pageTitle}
          onSave={onSave}
          onCancel={onCancel}
        />
      )
    case 'alert':
      return (
        <TextValueConfig
          title="Assert alert text"
          label="Alert text"
          field="text"
          initialValue={state.alertText}
          onSave={onSave}
          onCancel={onCancel}
        />
      )
    default:
      return (
        <PresenceConfig
          type={type}
          state={state}
          onSave={onSave}
          onCancel={onCancel}
        />
      )
  }
}
