import { CommandShape } from '@seleniumhq/side-model'
import update from 'lodash/fp/update'
import { CoreSessionData, Mutator } from '../../types/base'
import { hasID } from '../../helpers/hasID'
import { getActiveTest, getCommandIndex } from '../../helpers'
import { loadingID } from '../../constants'

export type Shape = (testID: string, stepIndexes: number[]) => Promise<void>

/**
 * Recursively removes a command ID from all levels of a tags tree
 */
function removeCommandFromTags(
  tags: CommandShape[],
  commandId: string
): CommandShape[] {
  return tags
    .map((tag) => ({
      ...tag,
      tags: tag.tags ? removeCommandFromTags(tag.tags, commandId) : [],
    }))
    .filter((tag) => tag.id !== commandId)
}

/**
 * Recursively walks up parent chain and removes commandId from nested tags of parent commands
 */
export function removeCommandIdFromAllParents(
  session: CoreSessionData,
  testIndex: number,
  commandId: string,
  parentId: string | undefined | null,
  updatedSession: CoreSessionData
): CoreSessionData {
  if (!parentId) return updatedSession

  const test = session.project.tests[testIndex]
  const parentIndex = getCommandIndex(session, parentId, test)
  if (parentIndex === -1) return updatedSession

  updatedSession = update(
    `project.tests[${testIndex}].commands[${parentIndex}].tags`,
    (tags: CommandShape[] = []) => removeCommandFromTags(tags, commandId),
    updatedSession
  )

  const parentCommand = test.commands[parentIndex]
  return removeCommandIdFromAllParents(
    session,
    testIndex,
    commandId,
    parentCommand.parentId,
    updatedSession
  )
}

export const mutator: Mutator<Shape> = (
  session,
  { params: [testID, stepIndexes] }
) => {
  const {
    project: { tests },
  } = session
  const testIndex = tests.findIndex(hasID(testID))
  let updated = session
  let removedCommand = session.project.tests[testIndex].commands[0]
  let updatedIndexes: number[] = []

  stepIndexes.forEach((index) => {
    removedCommand = session.project.tests[testIndex].commands[index]
    updatedIndexes = calculateIndexes(
      removedCommand,
      updated,
      updatedIndexes
    ).concat(stepIndexes)

    if (
      removedCommand?.parentId !== undefined &&
      removedCommand.parentId !== null
    ) {
      updated = removeCommandIdFromAllParents(
        session,
        testIndex,
        removedCommand.id,
        removedCommand.parentId,
        updated
      )
    }
  })

  // Deduplicate indexes
  updatedIndexes = Array.from(new Set(updatedIndexes))

  let sessionWithRemovedCommands = update(
    `project.tests.${testIndex}.commands`,
    (commands: CommandShape[]) =>
      commands.filter((_cmd, index) => !updatedIndexes.includes(index)),
    updated
  )
  sessionWithRemovedCommands = update(
    `state.editor.selectedCommandIndexes`,
    (selectedCommandIndexes: number[]): number[] => {
      const filteredCommands = selectedCommandIndexes.filter(
        (index) => !updatedIndexes.includes(index)
      )
      if (filteredCommands.length) {
        return filteredCommands
      }
      // Go to just before the command block
      return [Math.max(Math.min(...selectedCommandIndexes) - 1, 0)]
    },
    sessionWithRemovedCommands
  )
  if (removedCommand.id == sessionWithRemovedCommands.state.webId) {
    sessionWithRemovedCommands.state.webId = loadingID
    sessionWithRemovedCommands = update(
      `state.editor.selectedCommandIndexes`,
      (): number[] => {
        const ind = getActiveTest(sessionWithRemovedCommands)
          .commands.slice()
          .filter((c) => c.parentId == undefined)
        return ind.length
          ? [
              getActiveTest(sessionWithRemovedCommands).commands.findIndex(
                hasID(ind[ind.length - 1].id)
              ),
            ]
          : []
      },
      sessionWithRemovedCommands
    )
  }
  return sessionWithRemovedCommands
}

function calculateIndexes(
  command: CommandShape,
  session: CoreSessionData,
  indexes: number[]
): number[] {
  if (command.tags && command.tags.length) {
    command.tags.forEach((tag) => {
      const idx = getActiveTest(session).commands.findIndex(hasID(tag.id))
      if (idx !== -1 && !indexes.includes(idx)) {
        indexes.push(idx)
        calculateIndexes(tag, session, indexes)
      }
    })
  }
  return indexes
}
