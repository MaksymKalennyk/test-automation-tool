import { CommandShape, TestShape } from '@seleniumhq/side-model'
import update from 'lodash/fp/update'
import { Mutator } from '../../types/base'
import {
  getLastWebCommandOfTest,
  hasPath,
  isLastParentWeb,
} from '../../helpers'
import { loadingID } from '../../constants'
import { randomUUID } from 'crypto'

/**
 * Create test from server response
 */
export type Shape = (test: TestShape) => Promise<void>

export const mutator: Mutator<Shape> = (session, { params: [test] }) => {
  const newSession = update(
    'project.tests',
    (tests) => {
      if (!isLastParentWeb(test.commands)) {
        const webCommand: CommandShape = {
          id: randomUUID(),
          command: 'web',
          target: '',
          value: '',
          comment: 'Start web recording',
          attributes: [],
          tags: [],
        }
        test.commands.push(webCommand)
      }
      return tests.concat(test)
    },
    session
  )
  if (
    session.state.activeTestPath &&
    session.state.activeTestPath != loadingID
  ) {
    const activeTest = newSession.project.tests.find(
      hasPath(session.state.activeTestPath)
    )
    if (activeTest) {
      const lastWebCommand = getLastWebCommandOfTest(activeTest.commands)
      return {
        ...newSession,
        state: {
          ...newSession.state,
          activeTestID: activeTest.id,
          webId: lastWebCommand.id,
        },
      }
    }
  }
  return newSession
}
