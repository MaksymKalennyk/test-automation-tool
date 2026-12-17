import FormControl from '@mui/material/FormControl'
import HelpCenter from '@mui/icons-material/HelpCenter'
import TextField from 'browser/components/UncontrolledTextField'
import startCase from 'lodash/fp/startCase'
import React, { FC } from 'react'
import { CommandFieldProps } from '../types'
import { updateField } from './utils'
import Tooltip from '@mui/material/Tooltip'
import { LocatorFields } from '@seleniumhq/side-api'
import { validateCommandField } from './validation'

const CommandTextField: FC<CommandFieldProps> = ({
  commands,
  command,
  fieldName,
  note,
  testID,
}) => {
  const FieldName = startCase(fieldName)
  const recorderSpecificNameFields = new Set([
    'attributeName',
    'varName',
    'storageName',
    'conditionName',
    'pName',
    'aiName',
    'headerName',
  ])
  const hasRecorderSpecificNameAttribute = Boolean(
    command['attributes']?.some((a) => a.name === 'name')
  )
  const resolvedAttributeName =
    recorderSpecificNameFields.has(fieldName) && hasRecorderSpecificNameAttribute
      ? 'name'
      : fieldName
  const updateText = updateField(fieldName, resolvedAttributeName)
  const fullNote =
    (note ||
      commands[command.command][fieldName as LocatorFields]?.description) ??
    ''

  const getValue = (): string => {
    if (fieldName === 'comment' || fieldName === 'locatorId') {
      return (command[fieldName] ?? '') as string
    }

    if (
      fieldName === 'value' &&
      command.value !== undefined &&
      command.value != null &&
      command.value !== ''
    ) {
      return (command[fieldName] ?? '') as string
    }

    const attribute = command['attributes']?.find(
      (a) => a.name === resolvedAttributeName
    )
    return (attribute?.value ?? '') as string
  }

  const rawValue = getValue()

  const allValues: Record<string, string> = {
    command: command.command,
    value: (command.value as string) || '',
    target: (command.target as string) || '',
    comment: (command.comment as string) || ''
  }
  if (command.attributes) {
    command.attributes.forEach((attr) => {
      allValues[attr.name] = attr.value || ''
    })
  }
  let error =
    validateCommandField({
      commandName: command.command,
      fieldName,
      value: rawValue,
      mode: 'onChange',
      allValues: allValues
    }) ?? undefined

  if (fieldName === 'locatorFile') {
    const strategyAttr = command['attributes']?.find(
      (a) => a.name === 'locatorStrategy'
    )
    const locatorStrategy = (strategyAttr?.value ?? '').trim()
    const locatorFileEmpty = rawValue.trim() === ''

    if (
      locatorFileEmpty &&
      (locatorStrategy === '' || locatorStrategy === 'locatorId')
    ) {
      error = undefined
    }
  }

  return (
    <FormControl className="flex flex-row">
      <TextField
        className="flex-1"
        id={`${fieldName}-${command.id}`}
        label={FieldName}
        InputLabelProps={{
          sx: {
            textOverflow: 'ellipsis',
          },
        }}
        name={fieldName}
        onBlur={updateText(testID, command.id)}
        onContextMenu={() => {
          window.sideAPI.menus.open('textField')
        }}
        size="small"
        error={Boolean(error)}
        helperText={error ?? ''}
        value={rawValue}
      />
      {fullNote && (
        <Tooltip className="mx-2 my-auto" title={fullNote} placement="top-end">
          <HelpCenter />
        </Tooltip>
      )}
    </FormControl>
  )
}

export default CommandTextField