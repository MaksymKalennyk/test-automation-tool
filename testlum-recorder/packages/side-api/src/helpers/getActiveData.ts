import { CommandShape, SuiteShape, TestShape } from '@seleniumhq/side-model'
import { command as defaultCommand } from '../models/project/command'
import { suite as defaultSuite } from '../models/project/suite'
import { test as defaultTest } from '../models/project/test'
import { CoreSessionData } from '../types/base'
import { hasID } from './hasID'

export const getActiveSuite = (session: CoreSessionData): SuiteShape => {
  const {
    project,
    state: { activeSuiteID },
  } = session

  return project.suites.find(hasID(activeSuiteID)) || defaultSuite
}

export const getActiveTest = (session: CoreSessionData): TestShape => {
  const {
    project,
    state: { activeTestID },
  } = session
  return project.tests.find(hasID(activeTestID)) || defaultTest
}

export const getActiveTestIndex = (session: CoreSessionData): number => {
  const {
    project,
    state: { activeTestID },
  } = session
  return project.tests.findIndex(hasID(activeTestID))
}

export const getActiveCommand = (
  session: CoreSessionData,
  activeTest: TestShape = getActiveTest(session)
): CommandShape => {
  const activeCommandIndex = getActiveCommandIndex(session)
  return activeTest.commands[activeCommandIndex] || defaultCommand
}

export const getLastCommandIndex = (session: CoreSessionData): number => {
  const commands = getActiveTest(session).commands
  return getCommandIndex(session, commands[commands.length - 1].id)
}

export const getLastCommand = (session: CoreSessionData): CommandShape => {
  const commands = getActiveTest(session).commands
  return commands[commands.length - 1]
}

export const getLastWebCommandIndex = (session: CoreSessionData): number => {
  const commands = getActiveTest(session).commands
  if (!commands.length) {
    return -1
  }

  const lastCommand = commands[commands.length - 1]

  const rootParentCommand = findRootParentCommand(commands, lastCommand)

  if (rootParentCommand.command !== 'web') {
    return -1
  }

  for (let i = commands.length - 1; i >= 0; i--) {
    if (commands[i].command === 'web') {
      return getCommandIndex(session, commands[i].id)
    }
  }

  return -1
}

export const isLastParentWeb = (commands: CommandShape[]): boolean => {
  if (!commands.length) {
    return false
  }

  const lastCommand = commands[commands.length - 1]
  if (lastCommand.command === 'web') {
    return true
  }

  const rootParentCommand = findRootParentCommand(commands, lastCommand)

  return rootParentCommand.command === 'web'
}

export const getLastWebCommand = (session: CoreSessionData): CommandShape => {
  const commands = getActiveTest(session).commands
  for (let i = commands.length - 1; i >= 0; i--) {
    if (commands[i].command === 'web') {
      return commands[i]
    }
  }
  return commands[commands.length - 1]
}

export const getLastWebCommandOfTest = (commands: CommandShape[]) => {
  for (let i = commands.length - 1; i >= 0; i--) {
    if (commands[i].command === 'web') {
      return commands[i]
    }
  }
  return commands[commands.length - 1]
}

export const findRootParentCommand = (
  commands: CommandShape[],
  command: CommandShape
): CommandShape => {
  let currentCommand = command

  while (currentCommand.parentId) {
    const parentCommand = commands.find(
      (cmd) => cmd.id === currentCommand.parentId
    )
    if (!parentCommand) {
      break
    }
    currentCommand = parentCommand
  }

  return currentCommand
}

export const getActiveCommandIndex = (session: CoreSessionData): number => {
  const commands = getActiveTest(session).commands
  if (!commands.length) {
    return -1
  }
  return session.state.editor.selectedCommandIndexes.slice(-1)[0]
}

export const getCommandIndex = (
  session: CoreSessionData,
  commandID: string,
  activeTest: TestShape = getActiveTest(session)
): number => {
  return activeTest.commands.findIndex(hasID(commandID))
}

export const getCommandById = (
  session: CoreSessionData,
  commandID: string,
  activeTest: TestShape = getActiveTest(session)
): CommandShape | undefined => {
  return activeTest.commands.find(hasID(commandID))
}

export const getParentSwitchToFrameCommandIndex = (
  session: CoreSessionData,
  activeCommand: CommandShape,
  activeTest: TestShape = getActiveTest(session)
): number | undefined => {
  if (!activeCommand.parentId) return undefined

  const commands = activeTest.commands
  let currentCommand: CommandShape | undefined = activeCommand

  while (currentCommand?.parentId) {
    const parent = commands.find((cmd) => cmd.id === currentCommand!.parentId)
    if (!parent) break

    if (parent.command === 'switchToFrame') {
      return commands.findIndex((cmd) => cmd.id === parent.id)
    }

    currentCommand = parent
  }

  return undefined
}
