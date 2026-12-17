import set from 'lodash/fp/set'
import { Mutator } from '../../types/base'
import { flushCommandBuffer } from '../../helpers/commandBuffer'

export type Shape = () => Promise<void>

const setToIdle = set('state.status', 'idle')

export const mutator: Mutator<Shape> = (session) => {
  flushCommandBuffer()
  return setToIdle(session)
}
