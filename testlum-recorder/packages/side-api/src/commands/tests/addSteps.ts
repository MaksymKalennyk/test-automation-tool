import { CommandShape, TestShape } from '@seleniumhq/side-model'
import update from 'lodash/fp/update'
import { mutator as updateStepSelection } from '../state/updateStepSelection'
import { hasID } from '../../helpers/hasID'
import { CoreSessionData, Mutator } from '../../types/base'
import {
  getActiveCommand,
  getCommandIndex,
  getParentSwitchToFrameCommandIndex,
} from '../../helpers'
import { camelCase } from 'lodash'
import { randomUUID } from 'crypto'
import * as process from 'node:process'
import {
  commandsWithoutLocator,
  doubleNestedCommands,
  hotKeyCommands,
} from './constant'

// const generateName = require('sillyname')

// TODO: refactor this after regression
/**
 * Append steps at the chosen index in the selected test
 */
export type Shape = (
  testID: string,
  index: number,
  stepFields?: Partial<CommandShape>[]
) => Promise<CommandShape[]>

/**
 * @param session global session object of app
 * @param result recorded command to add to test
 * @param testID active test id to add new commands
 * @param index index of last existing command
 */
export const mutator: Mutator<Shape> = (
  session,
  { params: [testID, index], result }
) => {
  const targetTestId = resolveTestId(session, testID)
  if (!targetTestId) {
    return session
  }

  if (session.state.activeTestID !== targetTestId) {
    session.state.activeTestID = targetTestId
  }

  let updatedStepSession = session
  updatedStepSession = addCommand(
    targetTestId,
    index,
    result,
    updatedStepSession
  )
  return updatedStepSession
}

function addCommand(
  testID: string,
  index: number,
  result: CommandShape[],
  session: CoreSessionData
): CoreSessionData {
  const testIndex = session.project.tests.findIndex(hasID(testID))
  if (testIndex < 0) {
    return session
  }

  let locatorPath = session.project.tests[testIndex]?.locatorPath

  const previousCommand = session.project.tests[testIndex]?.commands[index]

  let finalIndex = index + 1

  if (previousCommand != undefined && previousCommand.parentId != undefined) {
    const parentIndex = getCommandIndex(
      session,
      previousCommand.parentId,
      session.project.tests[testIndex]
    )
    const parent = session.project.tests[testIndex].commands[parentIndex]
    finalIndex =
      Math.max(
        getCommandIndex(
          session,
          parent.tags != undefined && parent.tags.length
            ? parent.tags.slice(-1)[0].id
            : previousCommand.parentId,
          session.project.tests[testIndex]
        ),
        0
      ) + 1
  } else if (previousCommand?.command == 'web') {
    if (previousCommand?.tags) {
      finalIndex = finalIndex + previousCommand?.tags.length
    }
  }

  fillEmptyFields(result, locatorPath)

  const editorInsertIndex =
    session.state.userPrefs.insertCommandPref === 'After'
      ? finalIndex
      : getEditorInsertIndex(session.state.editor.selectedCommandIndexes)

  const selectIndex =
    session.state.status === 'recording' ? finalIndex : editorInsertIndex

  let sessionWithNewCommands = update(
    'project.tests',
    (tests: TestShape[]) => {
      const testIndex = tests.findIndex(hasID(testID))
      return update(
        `${testIndex}.commands`,
        (commands: CommandShape[]) => {
          const commandsWithNewEntry = commands.slice(0)
          fillEmptyFields(commandsWithNewEntry, locatorPath)
          if (shouldSkipClear(commandsWithNewEntry, selectIndex, result)) {
            return commandsWithNewEntry
          }
          commandsWithNewEntry.splice(selectIndex, 0, ...result)
          return commandsWithNewEntry
        },
        tests
      )
    },
    session
  )

  let updatedStepSession = updateStepSelection(sessionWithNewCommands, {
    params: [selectIndex, false, false, true],
    result: undefined,
  })

  for (let i = 0; i < result.length; i++) {
    const activeCommand =
      result[i].command === 'web'
        ? getActiveCommand(updatedStepSession)
        : (updatedStepSession.project.tests[testIndex].commands.find(
            (c) => c.id === result[i].id
          ) as CommandShape)

    if (activeCommand.command && activeCommand.command != 'web') {
      const parentIndex = getCommandIndex(
        updatedStepSession,
        activeCommand.parentId
          ? activeCommand.parentId
          : updatedStepSession.state.webId,
        updatedStepSession.project.tests[testIndex]
      )

      const webIndex = getCommandIndex(
        updatedStepSession,
        updatedStepSession.state.webId,
        updatedStepSession.project.tests[testIndex]
      )

      let parentCommand =
        updatedStepSession.project.tests[testIndex].commands[parentIndex]

      if (!parentCommand) {
        parentCommand =
          updatedStepSession.project.tests[testIndex].commands[webIndex]
      }

      if (parentCommand.command != 'web') {
        const path = findPath(
          parentCommand,
          updatedStepSession.project.tests[testIndex].commands,
          updatedStepSession,
          testIndex,
          '',
          0
        )
        if (path.path !== '') {
          updatedStepSession = update(
            `project.tests[${testIndex}].commands[${webIndex}]${path.path}`,
            (command: CommandShape) =>
              Object.assign({}, command, {
                // eslint-disable-next-line no-unsafe-optional-chaining
                tags: [...command?.tags, activeCommand],
              }),
            updatedStepSession
          )
          updatedStepSession = update(
            `project.tests[${testIndex}].commands[${parentIndex}]`,
            (command: CommandShape) =>
              Object.assign({}, command, {
                tags: [...command.tags, activeCommand],
              }),
            updatedStepSession
          )
          const parentSwitchToFrameCommandIndex =
            getParentSwitchToFrameCommandIndex(
              updatedStepSession,
              activeCommand
            )
          if (
            doubleNestedCommands.has(activeCommand.command) &&
            parentSwitchToFrameCommandIndex
          ) {
            updatedStepSession = update(
              `project.tests[${testIndex}].commands[${parentSwitchToFrameCommandIndex}]${path.path.replace(
                /^\.tags\[\d+\]/,
                ''
              )}`,
              (command: CommandShape) =>
                Object.assign({}, command, {
                  // eslint-disable-next-line no-unsafe-optional-chaining
                  tags: [...command?.tags, activeCommand],
                }),
              updatedStepSession
            )
          }
        }
      } else {
        const insideCommands = updatedStepSession.project.tests[
          testIndex
        ].commands
          .slice(0)
          .filter((c) => c.parentId == updatedStepSession.state.webId)
        updatedStepSession = update(
          `project.tests[${testIndex}].commands[${webIndex}]`,
          (command: CommandShape) =>
            Object.assign({}, command, { tags: insideCommands }),
          updatedStepSession
        )
      }
    }
  }
  process.env.IS_TESTS_UPDATED = 'false'
  return updatedStepSession
}

function resolveTestId(session: CoreSessionData, preferredId: string): string {
  if (session.project.tests.some(hasID(preferredId))) {
    return preferredId
  }
  return session.project.tests[0]?.id ?? ''
}

function getEditorInsertIndex(selectedCommandIndexes: number[]): number {
  if (!selectedCommandIndexes?.length) {
    return 0
  }
  return Math.min(...selectedCommandIndexes)
}

function shouldSkipClear(
  commands: CommandShape[],
  selectIndex: number,
  result: CommandShape[]
): boolean {
  if (!result || result.length !== 1 || result[0].command !== 'clear') {
    return false
  }

  const prev = commands[selectIndex - 1]
  const prevPrev = commands[selectIndex - 2]

  return (
    (prev && prev.command === 'cut') ||
    (prev && prev.command === 'wait' && prevPrev && prevPrev.command === 'cut')
  )
}

interface PathObj {
  parent: number
  path: string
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
      command?.parentId as string,
      session.project.tests[testIndex]
    )
    const parent = commands[parentIndex]
    const innerIndex = parent.tags.findIndex((c) => c.id === command.id)
    path = `.tags[${innerIndex}]` + path
    return findPath(parent, commands, session, testIndex, path, parentIndex)
  }
  return { path: path, parent: parentIndex }
}

function prepareOpenTabCommand(command: CommandShape) {
  const tabCommandId = command.id
  command.comment = `Open new tab with URL ${command.tabMetaInfo}`
  command.targets = undefined
  command.locatorId = undefined
  command.locatorFile = undefined
  command.tags = [
    {
      id: randomUUID(),
      command: 'open',
      targets: undefined,
      locatorFile: undefined,
      locatorId: undefined,
      value: undefined,
      parentId: tabCommandId,
      comment: undefined,
      attributes: [
        {
          name: 'url',
          value: command.tabMetaInfo ?? '',
        },
      ],
      tags: [],
    },
  ]
  command.value = undefined
}

function prepareCloseTabCommand(command: CommandShape) {
  const tabCommandId = command.id
  command.comment = `Close tab with index ${command.tabMetaInfo}`
  command.targets = undefined
  command.locatorId = undefined
  command.locatorFile = undefined
  command.tags = [
    {
      id: randomUUID(),
      command: 'close',
      targets: undefined,
      locatorFile: undefined,
      locatorId: undefined,
      value: undefined,
      parentId: tabCommandId,
      comment: undefined,
      attributes: [
        {
          name: 'index',
          value: command.tabMetaInfo ?? '',
        },
      ],
      tags: [],
    },
  ]
  command.value = undefined
}

function prepareNavigateToCommand(command: CommandShape) {
  command.comment = `Navigate to ${command.tabMetaInfo}`
  command.targets = undefined
  command.locatorId = undefined
  command.locatorFile = undefined
  command.tags = []
  command.attributes = [
    {
      name: 'command',
      value: 'to',
    },
    {
      name: 'path',
      value: command.tabMetaInfo ?? '',
    },
  ]
  command.value = undefined
}

function prepareSwitchTabCommand(command: CommandShape) {
  const tabCommandId = command.id
  command.comment = `Switch to tab with index ${command.tabMetaInfo}`
  command.targets = undefined
  command.locatorId = undefined
  command.locatorFile = undefined
  command.tags = [
    {
      id: randomUUID(),
      command: 'switch',
      targets: undefined,
      locatorFile: undefined,
      locatorId: undefined,
      value: undefined,
      parentId: tabCommandId,
      comment: undefined,
      attributes: [
        {
          name: 'index',
          value: command.tabMetaInfo ?? '',
        },
      ],
      tags: [],
    },
  ]
  command.value = undefined
}

function fillEmptyFields(
  commands: CommandShape[],
  locatorPath: string | undefined
): void {
  for (const command of commands) {
    const scrollType =
      command.attributes?.find((a) => a.name === 'type')?.value ?? 'inner'
    const isScrollInner = command.command === 'scroll' && scrollType === 'inner'
    const isCommandWithoutLocator =
      commandsWithoutLocator.has(command.command) ||
      (command.command === 'scroll' && !isScrollInner)
    const locatorStrategy = command.attributes?.find(
      (a) => a.name === 'locatorStrategy'
    )?.value
    const usesLocatorId = !locatorStrategy || locatorStrategy === 'locatorId'

    if (!usesLocatorId) {
      command.locatorId = undefined
    } else if (!command.locatorId || command.locatorId === '') {
      const targetsForLocator =
        command.command === 'dragAndDrop' && command.values?.length
          ? command.values
          : command.targets
      if (targetsForLocator) {
        if (
          (command.command !== 'scroll' || isScrollInner) &&
          command.command !== 'oneValue' &&
          command.command !== 'assert' &&
          command.command !== 'image'
        ) {
          const name = generateSingleReadableLocator(targetsForLocator)
          command.targets = command.targets?.filter(
            ([key]) => !(key === 'readableName')
          )
          const camelCasedLocatorId = camelCase(
            name.toString().replace(' ', '')
          )
          command.locatorId = camelCasedLocatorId.replace(
            /([A-Z])([A-Z])/g,
            (_match, firstLetter, secondLetter) => {
              return firstLetter.toLowerCase() + secondLetter
            }
          )
        }
      }
    }
    let originalLocatorId = 'default.'
    if (command.locatorFile && command.locatorFile.charAt(0) !== '/') {
      if (!isCommandWithoutLocator) {
        originalLocatorId = command.locatorFile.replace('xml', '')
        command.locatorFile = locatorPath + command.locatorFile
      }
    } else if (command.locatorFile) {
      originalLocatorId =
        command.locatorFile.match(/\/([^/]+)xml$/)?.[1] || 'default.'
    }
    if (!command.comment) {
      if (command.command === 'webAlert') {
        const actionAttr = command.attributes.find((a) => a.name === 'action')
        command.comment = actionAttr?.value
          ? `Handle browser alert (${actionAttr.value})`
          : 'Handle browser alert'
      } else if (command.command === 'scroll') {
        const direction = command.attributes.find(
          (attr) => attr.name === 'direction'
        )!.value
        const value = command.attributes.find(
          (attr) => attr.name === 'value'
        )!.value
        command.comment = `Scroll ${direction} by ${value} pixels`
      } else {
        command.comment = buildFriendlyComment(command)
      }
      if (command.command === 'image' && command.targets) {
        command.comment = `Compare image of ${generateSingleReadableLocator(
          command.targets
        )} element`
      }
      if (
        command.command === 'part' ||
        command.command === 'byArea' ||
        command.command === 'byLocator'
      ) {
        command.comment = undefined
      }
      if (command.command === 'assert') {
        command.comment = 'Verify element is present on the page'
      }
      if (hotKeyCommands.has(command.command)) {
        command.comment = `Use keyboard action: ${command.command}`
      }
      if (command.command === 'hotKey') {
        command.comment = 'Use keyboard shortcut'
      }
      if (command.command === 'alert') {
        command.comment = 'Handle alert'
      }
    }
    if (
      (command.attributes?.length === 0 ||
        command.attributes?.find((a) => a.name === 'locator') == undefined) &&
      (command.command === 'click' ||
        command.command === 'input' ||
        command.command === 'dropDown' ||
        command.command === 'hover' ||
        command.command === 'doubleClick' ||
        command.command === 'clear')
    ) {
      command.attributes.push({
        name: 'locator',
        value:
          command.locatorId && command.locatorId.includes('.')
            ? command.locatorId
            : `${originalLocatorId}${command.locatorId}`,
      })
    }
    if (command.command === 'dragAndDrop' && command.attributes) {
      const toLocatorAttribute = command.attributes.find(
        (attribute) => attribute.name === 'toLocator'
      )
      if (toLocatorAttribute && command.values) {
        const toReadableName = command.values.find(
          ([key]) => key === 'readableName'
        )?.[1]
        if (toReadableName) {
          const toLocatorId = camelCase(
            toReadableName.toString().replace(' ', '')
          ).replace(
            /([A-Z])([A-Z])/g,
            (_match, firstLetter, secondLetter) =>
              firstLetter.toLowerCase() + secondLetter
          )
          toLocatorAttribute.value = `${originalLocatorId}${toLocatorId}`
        }
      }
    }
    if (command.command === 'present' && command.attributes) {
      const locatorAttribute = command.attributes.find(
        (attribute) => attribute.name === 'locator'
      )
      if (!locatorAttribute) {
        command.attributes.push({
          name: 'locator',
          value: `${originalLocatorId}${command.locatorId}`,
        })
      }
    }
    if (command.command === 'scroll' && command.attributes && isScrollInner) {
      const locatorAttribute = command.attributes.find(
        (attribute) => attribute.name === 'locator'
      )
      if (!locatorAttribute && command.locatorId) {
        command.attributes.push({
          name: 'locator',
          value: `${originalLocatorId}${command.locatorId}`,
        })
      }
    }
    if (command.command === 'part' && command.attributes) {
      const locatorAttribute = command.attributes.find(
        (attribute) => attribute.name === 'locator'
      )
      if (!locatorAttribute) {
        command.attributes.push({
          name: 'locator',
          value: `${originalLocatorId}${command.locatorId}`,
        })
      }
      if (command.comment) {
        command.comment = undefined
      }
    }
    if (command.command === 'fromLocator') {
      command.comment = undefined
    }
    if (command.command === 'oneValue') {
      command.comment = undefined
      command.locatorFile = undefined
      command.locatorId = undefined
    }
    if (command.command === 'assert') {
      command.comment =
        command.comment === 'Make assertion for element presence on the page'
          ? 'Make assertion for element presence on the page'
          : command.comment
      command.locatorFile = undefined
      command.locatorId = undefined
    }
    if (command.command === 'image' && command.targets) {
      const readableName = findReadableLocatorName(command.targets)
      if (readableName && command.comment?.startsWith('Compare image of')) {
        command.comment = `Compare image of ${readableName} element`
      }
    }

    if (
      command.command == 'input' &&
      command.attributes?.find((a) => a.name === 'value') == undefined
    ) {
      if (command.value === '') {
        command.command = 'clear'
        command.comment =
          command.comment === 'Clear input field'
            ? 'Clear input field'
            : command.comment
        command.value = undefined
      } else {
        command.attributes.push({
          name: 'value',
          value: command.value as string,
        })
        command.value = undefined
      }
    }
    if (command.command === 'browserTab') {
      switch (command.target) {
        case 'new': {
          prepareOpenTabCommand(command)
          break
        }
        case 'close': {
          prepareCloseTabCommand(command)
          break
        }
        case 'switch': {
          prepareSwitchTabCommand(command)
          break
        }
      }
    }

    if (command.command === 'navigate') {
      switch (command.target) {
        case 'to': {
          prepareNavigateToCommand(command)
          break
        }
      }
    }

    if (hotKeyCommands.has(command.command)) {
      command.locatorFile = undefined
      command.locatorId = undefined
    }

    if (command.command === 'hotKey') {
      command.locatorFile = undefined
      command.locatorId = undefined
    }
  }
}

function buildFriendlyComment(command: CommandShape): string {
  const targetLabel = getTargetLabel(command)
  const onTarget = targetLabel ? ` ${targetLabel}` : ''

  switch (command.command) {
    case 'click':
      return `Click${onTarget}`
    case 'doubleClick':
      return `Double-click${onTarget}`
    case 'hover':
      return `Hover over${onTarget}`
    case 'input':
      return `Type text into${onTarget}`
    case 'clear':
      return `Clear input${onTarget}`
    case 'dropDown':
      return `Open dropdown${onTarget}`
    case 'present':
      return `Verify${onTarget} is present`
    case 'wait': {
      const timeAttr = command.attributes?.find((attr) => attr.name === 'time')
      return timeAttr?.value
        ? `Wait ${timeAttr.value} seconds`
        : 'Wait for stability'
    }
    default:
      return `Run ${command.command}${onTarget}`
  }
}

function getTargetLabel(command: CommandShape): string {
  if (command.targets?.length) {
    const readableName = command.targets.find(([key]) => key === 'readableName')
    if (readableName?.[1]) {
      return readableName[1]
    }
  }
  if (command.locatorId) {
    return humanizeLocatorId(command.locatorId)
  }
  return ''
}

function humanizeLocatorId(locatorId: string): string {
  return locatorId
    .replace(/^[^.]+\./, '')
    .replace(/([a-z0-9])([A-Z])/g, '$1 $2')
    .replace(/[_-]+/g, ' ')
    .trim()
}

function findReadableLocatorName(
  locatorArray: [string, string][]
): string | undefined {
  const entry = locatorArray.find(([key]) => key === 'readableName')
  return entry ? entry[1] : undefined
}

function generateSingleReadableLocator(
  locatorArray: [string, string][]
): string {
  return findReadableLocatorName(locatorArray) ?? randomUUID()
}
