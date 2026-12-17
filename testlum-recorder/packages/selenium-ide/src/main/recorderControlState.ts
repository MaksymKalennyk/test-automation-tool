import { BrowserWindow } from 'electron'

export interface RecorderControlState {
  isAssertionModeEnabled: boolean
  isCapturingElementScreenshotModeEnabled: boolean
  isHighlightingModeEnabled: boolean
  shouldCoveredElementsBeHighlighted: boolean
  shouldUncoveredElementsBeHighlighted: boolean
}

const state: RecorderControlState = {
  isAssertionModeEnabled: false,
  isCapturingElementScreenshotModeEnabled: false,
  isHighlightingModeEnabled: false,
  shouldCoveredElementsBeHighlighted: false,
  shouldUncoveredElementsBeHighlighted: false,
}

const sendToAllFrames = (
  window: BrowserWindow,
  channel: string,
  ...args: any[]
) => {
  const frames = window.webContents.mainFrame?.framesInSubtree ?? []
  if (!frames.length) {
    window.webContents.send(channel, ...args)
    return
  }
  frames.forEach((frame) => {
    try {
      frame.send(channel, ...args)
    } catch {
      // frame is gone
    }
  })
}

const broadcast = () => {
  const allWindows = BrowserWindow.getAllWindows()
  allWindows.forEach((window) => {
    if (window.isDestroyed()) return
    sendToAllFrames(
      window,
      'assertion-mode-status-updated',
      state.isAssertionModeEnabled
    )
    sendToAllFrames(
      window,
      'capturing-element-screenshot-mode-status-updated',
      state.isCapturingElementScreenshotModeEnabled
    )
    sendToAllFrames(
      window,
      'highlight-mode-status-updated',
      state.isHighlightingModeEnabled,
      state.shouldCoveredElementsBeHighlighted
    )
  })
}

export const getRecorderControlState = (): RecorderControlState => ({
  ...state,
})

export const setAssertionModeEnabled = (value: boolean) => {
  state.isAssertionModeEnabled = value
  if (value) {
    state.isCapturingElementScreenshotModeEnabled = false
  }
  broadcast()
}

export const setCapturingElementScreenshotModeEnabled = (value: boolean) => {
  state.isCapturingElementScreenshotModeEnabled = value
  if (value) {
    state.isAssertionModeEnabled = false
  }
  broadcast()
}

export const setHighlightingMode = (
  isEnabled: boolean,
  highlightCovered: boolean
) => {
  state.isHighlightingModeEnabled = isEnabled
  state.shouldCoveredElementsBeHighlighted = highlightCovered
  state.shouldUncoveredElementsBeHighlighted = !highlightCovered
  broadcast()
}

export const getSelectElementCommandName = (): string =>
  state.isAssertionModeEnabled ? 'assert' : 'element screenshot'
