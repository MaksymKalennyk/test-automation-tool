import { Attribute, CommandShape } from '@seleniumhq/side-model'
import merge from 'lodash/fp/merge'
import update from 'lodash/fp/update'
import { getCommandIndex } from '../../helpers/getActiveData'
import { hasID } from '../../helpers/hasID'
import { CoreSessionData, Mutator } from '../../types/base'
import CommandTypes from '@seleniumhq/side-model/dist/Commands'
// import { sendTest } from '../../helpers'

/**
 * Update the shape of a command
 */
export type Shape = (
  testID: string,
  stepID: string,
  step: Partial<CommandShape>
) => Promise<void>

export const mutator: Mutator<Shape> = (
  session: CoreSessionData,
  { params: [testID, stepID, step] }
) => {
  if (!step || Object.keys(step).length === 0) {
    return session
  }

  const testIndex = session.project.tests.findIndex(hasID(testID))
  const stepIndex = getCommandIndex(
    session,
    stepID,
    session.project.tests[testIndex]
  )
  const commands = session.project.tests[testIndex].commands
  const commandInList = commands[stepIndex]
  const updatedStep = updateStepLocator(
    step,
    commandInList.locatorId,
    commandInList.locatorFile
  )

  if (
    commandInList.command !== 'byArea' &&
    commandInList.command !== 'byLocator'
  ) {
    updatedStep.comment = updateCommandComment(commandInList, updatedStep)
  }
  updatedStep.attributes = updateCommandAttributes(commandInList, updatedStep)
  let updated = session
  let path = findPath(commandInList, commands, session, testIndex, '', 0)
  if (path.path !== '') {
    updated = update(
      `project.tests[${testIndex}].commands[${path.parent}]${path.path}`,
      (command: CommandShape) => {
        const merged = merge(command, updatedStep)
        return {
          ...merged,
          attributes: updatedStep.attributes,
        }
      },
      updated
    )
  }
  const updatedSession = update(
    `project.tests[${testIndex}].commands[${stepIndex}]`,
    (command: CommandShape) => {
      const merged = merge(command, updatedStep)
      return {
        ...merged,
        attributes: updatedStep.attributes,
      }
    },
    updated
  )
  if (commandInList.parentId) {
    const parentIndex = getCommandIndex(
      session,
      commandInList.parentId,
      session.project.tests[testIndex]
    )
    if (parentIndex !== -1) {
      const parentCommand = commands[parentIndex]
      if (parentCommand.tags && parentCommand.tags.length > 0) {
        const childIndex = parentCommand.tags.findIndex(
          (c) => c.id === commandInList.id
        )
        if (childIndex !== -1) {
          parentCommand.tags[childIndex] = {
            ...parentCommand.tags[childIndex],
            ...updatedStep,
          }
        }
      }
    }
  }
  return sendUpdated(updatedStep, updatedSession)
}

function sendUpdated(
  step: Partial<CommandShape>,
  session: CoreSessionData
): CoreSessionData {
  const regexString =
    '(^[\\\\\\/][^\\\\\\/]+[\\\\\\/]locators(?:[\\\\\\/][^\\\\\\/]+)*[\\\\\\/]?\\.xml$)|(^default\\.xml$)'
  const regExp = new RegExp(regexString)
  if (
    step.locatorFile == undefined ||
    step.locatorFile === '' ||
    regExp.test(step.locatorFile)
  ) {
    return {
      ...session,
      state: {
        ...session.state,
        isUpdated: true,
      },
    }
  } else {
    return session
  }
}
interface PathObj {
  parent: number
  path: string
}

function updateStepLocator(
  step: Partial<CommandShape>,
  locator: string | undefined,
  locatorPath: string | undefined
): Partial<CommandShape> {
  if (step.locatorFile) {
    return {
      ...step,
      locatorFile: step.locatorFile,
      attributes: [
        {
          name: 'locator',
          value:
            step.locatorFile.split('/')?.at(-1)?.split('.')[0] + '.' + locator,
        },
      ],
    }
  } else if (step.locatorId) {
    return {
      ...step,
      locatorId: step.locatorId,
      attributes: [
        {
          name: 'locator',
          value:
            locatorPath?.split('/')?.at(-1)?.split('.')[0] +
            '.' +
            step.locatorId,
        },
      ],
    }
  } else return step
}

function updateCommandAttributes(
  command: CommandShape,
  step: Partial<CommandShape>
): Attribute[] {
  if (
    !Object.prototype.hasOwnProperty.call(step, 'attributes') &&
    !Object.prototype.hasOwnProperty.call(step, 'command')
  ) {
    return command.attributes || []
  }

  const commandType = step.command || command.command
  const commandSchema = CommandTypes[commandType as keyof typeof CommandTypes]

  if (!commandSchema) {
    return command.attributes || []
  }

  const allowedKeys = Object.keys(commandSchema).filter(
    (key) => key !== 'name' && key !== 'description'
  )

  const currentMap = new Map(
    (command.attributes || []).map((a) => [a.name, a.value])
  )

  ;(step.attributes || []).forEach((attr) => {
    currentMap.set(attr.name, attr.value)
  })

  const recorderSpecificNameAttrByCommand: Record<string, string> = {
    ai: 'aiName',
    condition: 'conditionName',
    var: 'varName',
    partFile: 'pName',
    migrate: 'storageName',
    attribute: 'attributeName',
    header: 'headerName',
  }
  const recorderSpecificSchemaKey =
    recorderSpecificNameAttrByCommand[commandType as string]
  const preferRecorderSpecificNameKey =
    Boolean(recorderSpecificSchemaKey) &&
    currentMap.has('name') &&
    !currentMap.has(recorderSpecificSchemaKey) &&
    !(step.attributes || []).some(
      (attr) => attr.name === recorderSpecificSchemaKey
    )

  const scrollType =
    commandType === 'scroll' ? currentMap.get('type') ?? 'inner' : undefined
  const keysToBuild =
    commandType === 'scroll' && scrollType !== 'inner'
      ? allowedKeys.filter(
          (key) =>
            key !== 'locator' &&
            key !== 'locatorId' &&
            key !== 'locatorFile' &&
            key !== 'locatorStrategy'
        )
      : allowedKeys

  return keysToBuild.map((key) => {
    const effectiveLookupKey =
      preferRecorderSpecificNameKey && key === recorderSpecificSchemaKey
        ? 'name'
        : key
    const effectiveOutputKey =
      preferRecorderSpecificNameKey && key === recorderSpecificSchemaKey
        ? 'name'
        : key
    const value = currentMap.get(effectiveLookupKey)
    const argType = (commandSchema as any)[key]
    const hasValue = value !== undefined && value !== null
    const isScrollLocatorField =
      commandType === 'scroll' &&
      (key === 'locator' ||
        key === 'locatorId' ||
        key === 'locatorFile' ||
        key === 'locatorStrategy')
    const defaultValue =
      key === 'negative'
        ? 'false'
        : isScrollLocatorField
        ? ''
        : argType.defaultValue ?? ''
    return {
      name: effectiveOutputKey,
      value: hasValue ? value : defaultValue,
    }
  })
}

function updateCommandComment(
  command: CommandShape,
  step: Partial<CommandShape>
): string | undefined {
  const commandType = step.command || command.command
  const commandSchema = CommandTypes[commandType as keyof typeof CommandTypes]

  if (
    command.command === 'part' ||
    command.command === 'byArea' ||
    command.command === 'byLocator' ||
    command.command === 'header' ||
    (commandSchema && !Object.prototype.hasOwnProperty.call(commandSchema, 'comment'))
  ) {
    return undefined
  }

  if (Object.prototype.hasOwnProperty.call(step, 'comment')) {
    return (step.comment ?? '') as string
  }

  if (step.attributes && step.attributes.length > 0) {
    if (command.comment) {
      return command.comment
    }
    return `Run ${command.command}`
  }

  if (step.comment) {
    return step.comment
  }

  if (
    step.command &&
    command.comment &&
    command.comment.includes(command.command)
  ) {
    return command.comment.split(command.command).join(step.command)
  }

  return command.comment || `Run ${step.command || command.command}`
}

function findPath(
  command: CommandShape,
  commands: CommandShape[],
  session: CoreSessionData,
  testIndex: number,
  path: string = '',
  parentIndex: number
): PathObj {
  if (command?.parentId !== undefined && command?.parentId !== null) {
    parentIndex = getCommandIndex(
      session,
      command.parentId,
      session.project.tests[testIndex]
    )
    const parent = commands[parentIndex]
    const innerIndex = parent.tags.findIndex((c) => c.id === command.id)
    path = `.tags[${innerIndex}]` + path
    return findPath(parent, commands, session, testIndex, path, parentIndex)
  }
  return { path: path, parent: parentIndex }
}
