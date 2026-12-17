import { Menu } from 'electron'
import { MenuComponent, Session } from 'main/types'
import {
  getRecorderControlState,
  setAssertionModeEnabled,
  setCapturingElementScreenshotModeEnabled,
  setHighlightingMode,
} from 'main/recorderControlState'

export const recordingConfigurationCommands: MenuComponent = (session) => async () =>
  (async () => {
    const state = getRecorderControlState()
    const sessionData = await session.state.get()
    return [
      {
        accelerator: 'CommandOrControl+Shift+K',
        click: async () => {
          await session.windows.toggleRecorderControlsForFocusedPlayback()
        },
        label: '🔧 Toggle Recorder Controls Panel',
      },
      { type: 'separator' },
      {
        label: '🔍 Record Assert',
        enabled: sessionData.state.status === 'recording',
        accelerator: 'CommandOrControl+Shift+A',
        click: async () => {
          if (session.windows.isAssertConfigFlowActive()) {
            await session.windows.closeAssertConfigFlow()
            return
          }
          setCapturingElementScreenshotModeEnabled(false)
          await session.api.recorder.requestSelectElement(false, 'target')
          const window = session.windows.getLastPlaybackWindow()
          if (window) {
            await session.windows.openAssertConfigFlow(window)
          }
        },
      },
      {
        label: '📸 Record Element Screenshot',
        type: 'checkbox',
        checked: state.isCapturingElementScreenshotModeEnabled,
        enabled: sessionData.state.status === 'recording',
        accelerator: 'CommandOrControl+Shift+S',
        click: async (item) => {
          const enabled = Boolean(item.checked)
          setCapturingElementScreenshotModeEnabled(enabled)
          if (enabled) {
            await session.api.recorder.requestSelectElement(false, 'target')
            setAssertionModeEnabled(false)
            await session.api.recorder.requestSelectElement(true, 'target')
          } else {
            await session.api.recorder.requestSelectElement(false, 'target')
          }
          await session.menus.openApplication()
        },
      },
      { type: 'separator' },
      {
        label: '🔦 Highlight Mode',
        submenu: [
          {
            label: '✅ Covered Elements',
            type: 'checkbox',
            accelerator: 'CommandOrControl+Shift+C',
            checked:
              state.isHighlightingModeEnabled &&
              state.shouldCoveredElementsBeHighlighted,
            click: async (item) => {
              const enabled = Boolean(item.checked)
              setHighlightingMode(enabled, true)
              await session.api.recorder.requestHighlightMode(enabled, true)
              await session.menus.openApplication()
            },
          },
          {
            label: '❌ Uncovered Elements',
            type: 'checkbox',
            checked:
              state.isHighlightingModeEnabled &&
              state.shouldUncoveredElementsBeHighlighted,
            accelerator: 'CommandOrControl+Shift+U',
            click: async (item) => {
              const enabled = Boolean(item.checked)
              setHighlightingMode(enabled, false)
              await session.api.recorder.requestHighlightMode(enabled, false)
              await session.menus.openApplication()
            },
          },
        ],
      },
    ]
  })()

const recordingConfigurationMenu = (session: Session) => async () => {
  const menuItems = await recordingConfigurationCommands(session)()
  return Menu.buildFromTemplate(menuItems)
}

export default recordingConfigurationMenu
