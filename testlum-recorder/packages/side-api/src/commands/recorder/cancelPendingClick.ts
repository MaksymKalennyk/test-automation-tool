import { Mutator } from '../../types/base'
import { cancelPendingClick as cancelPendingClickFromBuffer } from '../../helpers/commandBuffer'

export type Shape = () => Promise<void>

export const mutator: Mutator<Shape> = (session) => {
  cancelPendingClickFromBuffer()
  return session
}
