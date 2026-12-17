import set from 'lodash/fp/set'
import { Mutator } from '../../types/base'
import { randomUUID } from 'crypto'

export type Shape = () => Promise<string | null>

const setToRecording = set('state.status', 'recording')

export const mutator: Mutator<Shape> = (session, { result }) => {
  const newId = result ?? randomUUID()
  return set('state.webId', newId, setToRecording(session))
}
