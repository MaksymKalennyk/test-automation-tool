import { BaseListener } from '../../types/base'

export type OnRecordingStartedRecorder = []

/**
 * Called when the recorder transitions to the recording state,
 * allowing preload scripts to reset any per-session state.
 */
export type Shape = BaseListener<OnRecordingStartedRecorder>
