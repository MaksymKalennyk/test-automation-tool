import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { CommandShape } from '@seleniumhq/side-model'
import { CoreSessionData } from '@seleniumhq/side-api'
import React, { FC } from 'react'
import CommandSelector from './CommandFields/CommandSelector'
import ArgField from './CommandFields/ArgField'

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

const CommandEditor: FC<CommandEditorProps> = ({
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
    command:
      command.command == 'file' &&
      command.attributes?.find((a) => a.name == 'bucket')
        ? 's3File'
        : command.command,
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
      <ArgField command={correctedCommand} {...props} fieldName="locatorId" />
      <ArgField command={correctedCommand} {...props} fieldName="locatorFile" />
      <ArgField command={correctedCommand} {...props} fieldName="spel" />
      <ArgField command={correctedCommand} {...props} fieldName="percent" />
      <ArgField command={correctedCommand} {...props} fieldName="quantity" />
      <ArgField command={correctedCommand} {...props} fieldName="conditionName" />
      <ArgField command={correctedCommand} {...props} fieldName="variations" />
      <ArgField command={correctedCommand} {...props} fieldName="destinationPhoneNumber" />
      <ArgField command={correctedCommand} {...props} fieldName="target" />
      <ArgField command={correctedCommand} {...props} fieldName="value" />
      <ArgField command={correctedCommand} {...props} fieldName="clearCookiesAfterExecution" />
      <ArgField command={correctedCommand} {...props} fieldName="clearLocalStorageByKey" />
      <ArgField command={correctedCommand} {...props} fieldName="locator" />
      <ArgField command={correctedCommand} {...props} fieldName="locatorStrategy" />
      <ArgField command={correctedCommand} {...props} fieldName="method" />
      <ArgField command={correctedCommand} {...props} fieldName="highlight" />
      <ArgField command={correctedCommand} {...props} fieldName="highlightDifference" />
      <ArgField command={correctedCommand} {...props} fieldName="attributeName" />
      <ArgField command={correctedCommand} {...props} fieldName="negative" />
      <ArgField command={correctedCommand} {...props} fieldName="type" />
      <ArgField command={correctedCommand} {...props} fieldName="by" />
      <ArgField command={correctedCommand} {...props} fieldName="time" />
      <ArgField command={correctedCommand} {...props} fieldName="unit" />
      <ArgField command={correctedCommand} {...props} fieldName="direction" />
      <ArgField command={correctedCommand} {...props} fieldName="measure" />
      <ArgField command={correctedCommand} {...props} fieldName="attribute" />
      <ArgField command={correctedCommand} {...props} fieldName="percentage" />
      <ArgField command={correctedCommand} {...props} fieldName="path" />
      <ArgField command={correctedCommand} {...props} fieldName="pattern" />
      <ArgField command={correctedCommand} {...props} fieldName="command" />
      <ArgField command={correctedCommand} {...props} fieldName="moveToEmptySpace" />
      <ArgField command={correctedCommand} {...props} fieldName="toLocator" />
      <ArgField command={correctedCommand} {...props} fieldName="toLocatorStrategy" />
      <ArgField command={correctedCommand} {...props} fieldName="times" />
      <ArgField command={correctedCommand} {...props} fieldName="index" />
      <ArgField command={correctedCommand} {...props} fieldName="url" />
      <ArgField command={correctedCommand} {...props} fieldName="varName" />
      <ArgField command={correctedCommand} {...props} fieldName="scenario" />
      <ArgField command={correctedCommand} {...props} fieldName="apiAlias" />
      <ArgField command={correctedCommand} {...props} fieldName="credentials" />
      <ArgField command={correctedCommand} {...props} fieldName="loginEndpoint" />
      <ArgField command={correctedCommand} {...props} fieldName="alias" />
      <ArgField command={correctedCommand} {...props} fieldName="endpoint" />
      <ArgField command={correctedCommand} {...props} fieldName="code" />
      <ArgField command={correctedCommand} {...props} fieldName="file" />
      <ArgField command={correctedCommand} {...props} fieldName="headerName" />
      <ArgField command={correctedCommand} {...props} fieldName="data" />
      <ArgField command={correctedCommand} {...props} fieldName="body" />
      <ArgField command={correctedCommand} {...props} fieldName="paramName" />
      <ArgField command={correctedCommand} {...props} fieldName="contentType" />
      <ArgField command={correctedCommand} {...props} fieldName="pName" />
      <ArgField command={correctedCommand} {...props} fieldName="storageName" />
      <ArgField command={correctedCommand} {...props} fieldName="routingKey" />
      <ArgField command={correctedCommand} {...props} fieldName="exchange" />
      <ArgField command={correctedCommand} {...props} fieldName="correlationId" />
      <ArgField command={correctedCommand} {...props} fieldName="headers" />
      <ArgField command={correctedCommand} {...props} fieldName="queue" />
      <ArgField command={correctedCommand} {...props} fieldName="prefetchCount" />
      <ArgField command={correctedCommand} {...props} fieldName="timeoutMillis" />
      <ArgField command={correctedCommand} {...props} fieldName="topic" />
      <ArgField command={correctedCommand} {...props} fieldName="commit" />
      <ArgField command={correctedCommand} {...props} fieldName="bucket" />
      <ArgField command={correctedCommand} {...props} fieldName="charset" />
      <ArgField command={correctedCommand} {...props} fieldName="comment" />
      <ArgField command={correctedCommand} {...props} fieldName="create" />
      <ArgField command={correctedCommand} {...props} fieldName="delaySeconds" />
      <ArgField command={correctedCommand} {...props} fieldName="destination" />
      <ArgField command={correctedCommand} {...props} fieldName="disconnect" />
      <ArgField command={correctedCommand} {...props} fieldName="functionName" />
      <ArgField command={correctedCommand} {...props} fieldName="html" />
      <ArgField command={correctedCommand} {...props} fieldName="key" />
      <ArgField command={correctedCommand} {...props} fieldName="limit" />
      <ArgField command={correctedCommand} {...props} fieldName="messageDeduplicationId" />
      <ArgField command={correctedCommand} {...props} fieldName="messageGroupId" />
      <ArgField command={correctedCommand} {...props} fieldName="sesMessage" />
      <ArgField command={correctedCommand} {...props} fieldName="maxNumberOfMessages" />
      <ArgField command={correctedCommand} {...props} fieldName="queryParam" />
      <ArgField command={correctedCommand} {...props} fieldName="recipientEmail" />
      <ArgField command={correctedCommand} {...props} fieldName="source" />
      <ArgField command={correctedCommand} {...props} fieldName="subject" />
      <ArgField command={correctedCommand} {...props} fieldName="sesText" />
      <ArgField command={correctedCommand} {...props} fieldName="visibilityTimeout" />
      <ArgField command={correctedCommand} {...props} fieldName="warningName" />
      <ArgField command={correctedCommand} {...props} fieldName="waitTimeSeconds" />
      <ArgField command={correctedCommand} {...props} fieldName="websocketReceive" />
      <ArgField command={correctedCommand} {...props} fieldName="websocketSend" />
      <ArgField command={correctedCommand} {...props} fieldName="swipePage" />
      <ArgField command={correctedCommand} {...props} fieldName="swipeElement" />
      <ArgField command={correctedCommand} {...props} fieldName="threshold" />
      <ArgField command={correctedCommand} {...props} fieldName="condition" />
      <ArgField command={correctedCommand} {...props} fieldName="action" />
      <ArgField command={correctedCommand} {...props} fieldName="timeout" />
      <ArgField command={correctedCommand} {...props} fieldName="text" />
      <ArgField command={correctedCommand} {...props} fieldName="waitUntilVisible" />
      <ArgField command={correctedCommand} {...props} fieldName="aiName" />
      <ArgField command={correctedCommand} {...props} fieldName="prompt" />
      <ArgField command={correctedCommand} {...props} fieldName="format" />
      <ArgField command={correctedCommand} {...props} fieldName="timezone" />
      <ArgField command={correctedCommand} {...props} fieldName="x" />
      <ArgField command={correctedCommand} {...props} fieldName="y" />
      <ArgField command={correctedCommand} {...props} fieldName="width" />
      <ArgField command={correctedCommand} {...props} fieldName="height" />
    </Stack>
  )
}

export default CommandEditor
