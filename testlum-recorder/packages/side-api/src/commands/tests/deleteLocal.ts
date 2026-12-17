import update from 'lodash/fp/update'
import { hasPath, notHasPath } from '../../helpers'
import { CoreSessionData, Mutator } from '../../types/base'

/**
 * Delete the selected test
 */
export type Shape = (testID: string) => Promise<void>

export const mutator: Mutator<Shape> = (session, { params: [testID] }) => {
  const sessionWithoutTest: CoreSessionData = update(
    'project.tests',
    (tests) => tests.filter(notHasPath(testID)),
    session
  )
  const oldTests = session.project.tests
  // @ts-ignore
  const testIndex = oldTests.findIndex(hasPath(testID))
  const idTest = session.project.tests[testIndex].id
  const sessionWithNoTestRefs: CoreSessionData = update(
    'project.suites',
    (suites) =>
      suites.map(
        update('tests', (tests: string[]) =>
          tests.filter((id) => id !== idTest)
        )
      ),
    sessionWithoutTest
  )
 // const newTestIndex = Math.max(testIndex - 1, 0)
  //const newActiveTest = sessionWithNoTestRefs.project.tests[newTestIndex]
  return {
    ...sessionWithNoTestRefs,
    state: {
      ...sessionWithNoTestRefs.state,
    },
  }
}
