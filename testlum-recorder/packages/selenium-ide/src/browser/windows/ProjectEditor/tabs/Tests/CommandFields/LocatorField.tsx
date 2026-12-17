import HelpCenter from '@mui/icons-material/HelpCenter'
import AddToHomeScreenIcon from '@mui/icons-material/AddToHomeScreen'
import FindInPageIcon from '@mui/icons-material/FindInPage';
import Autocomplete from '@mui/material/Autocomplete'
import FormControl from '@mui/material/FormControl'
import IconButton from '@mui/material/IconButton'
import TextField from '@mui/material/TextField'
import Tooltip from '@mui/material/Tooltip'
import React, { FC, useEffect } from 'react'
// import { updateField, updateFieldAutoComplete } from './utils'
import { CommandArgFieldProps } from '../types'
import startCase from "lodash/fp/startCase";

type PluralField = 'targets' | 'values'

const CommandLocatorField: FC<CommandArgFieldProps> = ({
  command,
  commands,
  fieldName,
  // testID,
}) => {
  const fieldNames = (fieldName + 's') as PluralField
  const FieldName = startCase(fieldName)

  const fullnote = commands[command.command][fieldName]?.description ?? ''
  const label = FieldName

  // const updateTarget = updateField(fieldName)
  // const updateTargetAutoComplete = updateFieldAutoComplete(fieldName)
  const [localValue, setLocalValue] = React.useState(command['attributes']?.find((a) => a.name === fieldName)?.value as string)
  // const onChange = (e: any) => {
  //   setLocalValue(e)
  //   updateTarget(testID, command.id)(e)
  // }
  // const onChangeAutoComplete = (e: any, value: string) => {
  //   setLocalValue(value)
  //   updateTargetAutoComplete(testID, command.id)(e, value)
  // }
  useEffect(() => {
    setLocalValue(command['attributes']?.find((a) => a.name === fieldName)?.value as string)
  }, [command.id])
  return (
    <FormControl className="flex flex-row" sx={{ bottom: '8px', height: '52px', top: '4px'}}>
      <Autocomplete
        className="flex-1"
        freeSolo
        inputValue={localValue || ''}
        componentsProps={{
          paper: {
            sx: {
              zIndex: 3000,
            },
          },
        }}
        // onBlur={(event: any,) => {
        //   console.log(event)
        //   onChange(event?.target?.value)
        // }}
        onContextMenu={() => {
          window.sideAPI.menus.open('textField')
        }}
        // onInputChange={(event, newInputValue) => {
        //   onChangeAutoComplete(event, newInputValue)
        // }}
        options={(command[fieldNames] ?? []).map((entry) => entry[0])}
        renderInput={(params) => (
          <TextField
            {...params}
            inputProps={{
              ...params.inputProps,
              ['data-overridearrowkeys']: true,
                readOnly: true
            }}

            label={label}
            name={fieldName}
          />
        )}
        size="small"
        text-overflow="ellipsis"
        value={localValue || ''}
      />
      <IconButton
        className="ml-4"
        onClick={() =>
          window.sideAPI.recorder.requestHighlightElement(fieldName)
        }
      >
        <FindInPageIcon />
      </IconButton>
      <IconButton
        onClick={() =>
          window.sideAPI.recorder.requestSelectElement(true, fieldName)
        }
      >
        <AddToHomeScreenIcon />
      </IconButton>
      <Tooltip className="mx-2 my-auto" title={fullnote} placement="top-end">
        <HelpCenter />
      </Tooltip>
    </FormControl>
  )
}

export default CommandLocatorField
