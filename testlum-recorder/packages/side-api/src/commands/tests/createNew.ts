import { TestShape } from '@seleniumhq/side-model'
import update from 'lodash/fp/update'
import { Mutator } from '../../types/base'

/**
 * Create a new test
 */
export type Shape = (
  name?: string,
  path?: string,
  jwt?: string
) => Promise<TestShape>

export const mutator: Mutator<Shape> = (session, { result }) => {
  const newSession = update(
    'project.tests',
    (tests) => tests.concat(result),
    session
  )
  return newSession
}
