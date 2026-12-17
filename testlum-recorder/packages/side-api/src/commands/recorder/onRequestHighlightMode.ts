import { BaseListener } from '../../types/base'

export type Shape = BaseListener<OnRequestHighlightModeRecorder>
export type OnRequestHighlightModeRecorder = [boolean, boolean]
