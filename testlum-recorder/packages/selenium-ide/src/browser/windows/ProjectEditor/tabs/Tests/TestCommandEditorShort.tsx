import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { CommandShape } from '@seleniumhq/side-model'
import { CoreSessionData } from '@seleniumhq/side-api'
import React, { FC } from 'react'
import CommandSelector from './CommandFields/CommandSelector'
import ArgField from "browser/windows/ProjectEditor/tabs/Tests/CommandFields/ArgField";

export interface CommandEditorProps {
  command: CommandShape
  commands: CoreSessionData['state']['commands']
  selectedCommandIndexes: number[]
  testID: string
}

export interface MiniCommandShape {
  id: string
  name: string
}

const ShortCommandEditor: FC<CommandEditorProps> = ({
  command,
  selectedCommandIndexes,
  ...props
}) => {
  if (typeof command.command != 'string') {
    command.command = '//unknown - could not process'
  }
  const { commands } = props
  const isDisabled = command.command.startsWith('//')
  const correctedCommand: CommandShape = {
    ...command,
    command: isDisabled ? command.command.slice(2) : command.command,
  }
  if (
    selectedCommandIndexes.length !== 1 ||
    !commands[correctedCommand.command]
  ) {
    return (
      <Stack className="p-4" spacing={1}>
        <Typography className="centered py-4" variant="body2">
          {selectedCommandIndexes.length === 0
            ? 'No commands selected'
            : `${selectedCommandIndexes.length} commands selected`}
        </Typography>
      </Stack>
    )
  }
  return (
    <Stack className="p-4" spacing={1}>
      <CommandSelector
        command={correctedCommand}
        isDisabled={isDisabled}
        {...props}
      />
      <ArgField command={correctedCommand} {...props} fieldName="comment" />
    </Stack>
  )
}

export default ShortCommandEditor
