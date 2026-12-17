import 'v8-compile-cache'
import 'source-map-support/register'
import { app, BrowserWindow, dialog, ipcMain, Notification } from 'electron'
import { configureLogging, connectSessionLogging } from './log'
import store from './store'
import createSession from './session'
import {
  getRecorderControlState,
  getSelectElementCommandName,
  setAssertionModeEnabled,
  setCapturingElementScreenshotModeEnabled,
  setHighlightingMode,
} from './recorderControlState'
import {
  RecordedActionEntry,
  addRecordedActionHistoryEntries,
  getRecordedActionHistory,
  isRecordPopupEnabled,
  setRecordPopupEnabled,
} from './recordingActionFeed'
import {
  AssertElement,
  AssertFlowState,
  AssertType,
  buildAssertHistoryComment,
  getAssertFlowState,
  isLocatorAssertType,
  setAssertAlertSeen,
  setAssertElement,
  setAssertPageTitle,
  setAssertSelectedType,
  setAssertStep,
} from './assertFlowState'
import { buildComment, extractReadableName } from '@seleniumhq/side-api'
import process from 'node:process'
import nodePath from 'node:path'
import { randomUUID } from 'node:crypto'

// Configure logging
configureLogging();

// Enable debugging - required for electron-chromedriver
app.commandLine.appendSwitch('remote-debugging-port', '8315')

// Capture and show unhandled exceptions
process.on('unhandledRejection', function handleWarning(reason) {
  console.log('[PROCESS] Unhandled Promise Rejection')
  console.log('- - - - - - - - - - - - - - - - - - -')
  console.log(reason)
  console.log('- -')
})

process.on('uncaughtException', (error) => {
  console.error('Unhandled Error', error)
})

// Instantiate the session
const session = createSession(app, store)
connectSessionLogging(session)

const pushRecordedActionEntries = (entries: RecordedActionEntry[]) => {
  const { added, removedIds } = addRecordedActionHistoryEntries(entries)

  if (!added.length && !removedIds.length) {
    return
  }

  session.windows.broadcastToRecorderControls('recorder-action-recorded', added, removedIds)

  if (isRecordPopupEnabled()) {
    const first = added[0]
    const notificationOptions: Electron.NotificationConstructorOptions = {
      title: process.platform === 'win32' ? undefined : 'Testlum Recorder',
      body: `${first.command} has been recorded`,
      silent: true,
    }
    if (process.platform === 'win32') {
      notificationOptions.icon = app.isPackaged
        ? nodePath.join(process.resourcesPath, 'icon.ico')
        : nodePath.resolve(__dirname, '..', 'resources', 'icon.ico')
    }
    const notification = new Notification(notificationOptions)

    notification.show()
    setTimeout(() => notification.close(), 3000)
  }
}

session.api.state.onMutate.addListener((path, payload: any) => {
  if (path !== 'recorder.recordNewCommand') {
    return
  }

  const commands = Array.isArray(payload?.result) ? payload.result : []
  pushRecordedActionEntries(
    commands
      .filter(
        (cmd: any) =>
          !!cmd?.command &&
          !cmd.suppressHistory &&
          (cmd.command !== 'switchToFrame' || cmd.historyOnly)
      )
      .map((cmd: any) => {
        if (cmd.command === 'browserTab') {
          const meta = String(cmd.tabMetaInfo || '')
          switch (cmd.target) {
            case 'new':
              return {
                id: String(cmd.id || `${Date.now()}-${Math.random()}`),
                command: 'open',
                comment: `Open new tab with URL ${meta}`,
                value: '',
                target: '',
                createdAt: new Date().toISOString(),
              }
            case 'close':
              return {
                id: String(cmd.id || `${Date.now()}-${Math.random()}`),
                command: 'close',
                comment: `Close tab with index ${meta}`,
                value: '',
                target: '',
                createdAt: new Date().toISOString(),
              }
            case 'switch':
              return {
                id: String(cmd.id || `${Date.now()}-${Math.random()}`),
                command: 'switch',
                comment: `Switch to tab with index ${meta}`,
                value: '',
                target: '',
                createdAt: new Date().toISOString(),
              }
          }
        }
        return {
          id: String(cmd.id || `${Date.now()}-${Math.random()}`),
          command: String(cmd.command || ''),
          comment: String(cmd.comment || buildComment(cmd, extractReadableName(cmd.targets)) || ''),
          value: String(cmd.value || ''),
          target: String(cmd.targets?.[0]?.[0] ?? ''),
          createdAt: new Date().toISOString(),
        }
      })
  )
})

app.on('open-file', async (_e, path) => {
  await session.projects.load(path)
})

app.on('ready', async () => {
  if (process.platform === 'win32') {
    app.setAppUserModelId('Testlum Recorder')
  }
  try {
    await session.system.startup()
  } catch (error) {
    console.error('Error during system startup:', error)
  }
})

ipcMain.on('set-is-auto-wait-enabled', (_event, value) => {
  process.env.IS_AUTO_WAIT_ENABLED = value
})

ipcMain.on('set-auto-wait-time', (_event, value) => {
  process.env.AUTO_WAIT_TIME = value
})

ipcMain.on('set-is-highlighting-mode-enabled', (_event, isEnabled: boolean, highlightCovered: boolean) => {
  setHighlightingMode(isEnabled, highlightCovered)
})

ipcMain.on('get-is-highlighting-mode-enabled', (event) => {
  const {
    isHighlightingModeEnabled,
    shouldCoveredElementsBeHighlighted
  } = getRecorderControlState()
  event.reply(
    'highlight-mode-status-updated',
    isHighlightingModeEnabled,
    shouldCoveredElementsBeHighlighted
  )
})

ipcMain.on('set-is-assertion-mode-enabled', (_event, value) => {
  setAssertionModeEnabled(value)
})

ipcMain.on('get-is-assertion-mode-enabled', (event) => {
  event.reply(
    'assertion-mode-status-updated',
    getRecorderControlState().isAssertionModeEnabled
  )
})

ipcMain.handle('read-selection-mode-state', () => {
  const {
    isAssertionModeEnabled,
    isCapturingElementScreenshotModeEnabled,
  } = getRecorderControlState()
  return { isAssertionModeEnabled, isCapturingElementScreenshotModeEnabled }
})

ipcMain.on('get-assert-flow-type', (event) => {
  const { step, selectedType } = getAssertFlowState()
  event.reply(
    'assert-flow-type-updated',
    step === 'awaiting-element' ? selectedType : null
  )
})

ipcMain.on('get-assert-flow-suppressed', (event) => {
  const { step } = getAssertFlowState()
  event.reply(
    'assert-flow-suppressed',
    step === 'select-type' || step === 'config'
  )
})

ipcMain.on('set-is-capturing-element-screenshot-mode-enabled', (_event, value) => {
  setCapturingElementScreenshotModeEnabled(value)
})

ipcMain.on('get-is-capturing-element-screenshot-mode-enabled', (event) => {
  event.reply(
    'capturing-element-screenshot-mode-status-updated',
    getRecorderControlState().isCapturingElementScreenshotModeEnabled
  )
})

ipcMain.on('get-select-element-command-name', (event) => {
  event.returnValue = getSelectElementCommandName()
});

let resourceFolderName: string | undefined

ipcMain.on('set-resource-folder-name', (_event, value) => {
  console.log(`set-resource-folder-name ${value}`)
  resourceFolderName = value
})

ipcMain.on('get-resource-folder-name', (event) => {
  const projectBasePath = resourceFolderName
  if (projectBasePath) {
    event.returnValue = projectBasePath
  } else {
    event.returnValue = ''
  }
});

ipcMain.on("update-project-url", (_event, value) => {
  const currentProjectBaseUrl = process.env.PROJECT_BASE_URL
  if (currentProjectBaseUrl) {
    session.windows.changePlaybackWindow()
  } else if (value !== currentProjectBaseUrl) {
    process.env.PROJECT_BASE_URL = value
    session.windows.openPlaybackWindow()
  }
})

ipcMain.on('set-is-auto-screenshot-enabled', (_event, value) => {
  process.env.IS_AUTO_SCREENSHOT_ENABLED = value
})

ipcMain.on('set-screenshot-match-percentage', (_event, value) => {
  process.env.SCREENSHOT_MATCH_PERCENTAGE = value
})

ipcMain.on('set-screenshot-width', (_event, value) => {
  process.env.SCREENSHOT_WIDTH = value
})

ipcMain.on('set-screenshot-height', (_event, value) => {
  process.env.SCREENSHOT_HEIGHT = value
})

ipcMain.handle('recorder-controls:navigate', async (_event, url: string) => {
  let window = session.windows.getPlaybackWindowForWebContents(_event.sender)
  if (!window) {
    window = session.windows.getLastPlaybackWindow()
  }
  if (!window) {
    window = await session.windows.openPlaybackWindow({ show: false })
  }
  await window.loadURL(url)
  window.show()
  window.focus()
  return true
})

ipcMain.handle('recorder-controls:new-tab', async (_event, url: string) => {
  const window = await session.windows.openPlaybackWindow({
    show: false,
    title: url
  })
  await window.loadURL(url)
  window.show()
  window.focus()
  await session.api.recorder.recordNewCommand({
    command: 'browserTab',
    target: 'new',
    value: '',
    tabMetaInfo: url,
  })
  return true
})

ipcMain.handle('recorder-controls:toggle-panel', async (_event) => {
  let window = session.windows.getPlaybackWindowForWebContents(_event.sender)
  if (!window) {
    window = session.windows.getLastPlaybackWindow()
  }
  if (!window) {
    return false
  }
  await session.windows.toggleRecorderControlsForPlaybackWindow(window)
  return true
})

ipcMain.handle('recorder-controls:get-current-url', () => {
  const url = session.windows.getLastPlaybackWindow()?.webContents.getURL()
  return url && !url.startsWith('data:') ? url : null
})

ipcMain.handle('recorder-controls:get-history', () => {
  return getRecordedActionHistory()
})

ipcMain.handle('recorder-controls:get-show-record-popup', () => {
  return isRecordPopupEnabled()
})

ipcMain.handle(
  'recorder-controls:set-show-record-popup',
  (_event, enabled: boolean) => {
    setRecordPopupEnabled(Boolean(enabled))
    return true
  }
)

const syncAssertSuppression = () => {
  const { step } = getAssertFlowState()
  const suppressed = step === 'select-type' || step === 'config'
  session.windows.broadcastToPlaybackWindows('assert-flow-suppressed', suppressed)
}

interface AssertCommitParts {
  attributes: { name: string; value: string }[]
  child: { command: 'content' | 'text'; value: string } | null
}

const buildAssertCommitParts = (
  type: AssertType,
  config: any,
  state: AssertFlowState
): AssertCommitParts => {
  switch (type) {
    case 'attribute':
      return {
        attributes: [{ name: 'name', value: String(config?.attributeName ?? '') }],
        child: {
          command: 'content',
          value: String(config?.attributeValue ?? ''),
        },
      }
    case 'title':
      return {
        attributes: [],
        child: {
          command: 'content',
          value: String(config?.title ?? state.pageTitle ?? ''),
        },
      }
    case 'alert':
      return {
        attributes: [],
        child: {
          command: 'text',
          value: String(config?.text ?? state.lastAlertText ?? ''),
        },
      }
    default:
      return { attributes: [], child: null }
  }
}

const cleanupAssertFlow = async () => {
  await session.windows.closeAssertConfigFlow()
}

ipcMain.handle('assert-config:open', async () => {
  const window = session.windows.getLastPlaybackWindow()
  if (!window) return false
  await session.windows.openAssertConfigFlow(window)
  syncAssertSuppression()
  return true
})

ipcMain.handle('assert-config:get-state', () => {
  const s = getAssertFlowState()
  return {
    step: s.step,
    selectedType: s.selectedType,
    alertAvailable: s.alertSeen,
    alertText: s.lastAlertText,
    pageTitle: s.pageTitle,
    element: s.element
      ? { attributes: s.element.attributes, textContent: s.element.textContent }
      : null,
  }
})

ipcMain.handle(
  'assert-config:select-type',
  async (_event, type: AssertType) => {
    setAssertSelectedType(type)
    if (isLocatorAssertType(type)) {
      setAssertStep('awaiting-element')
      session.windows.hideAssertConfig()
      setAssertionModeEnabled(true)
      await session.api.recorder.requestSelectElement(true, 'target')
    } else {
      if (type === 'title') {
        const window = session.windows.getLastPlaybackWindow()
        if (window) setAssertPageTitle(window.webContents.getTitle())
      }
      setAssertStep('config')
      session.windows.broadcastToAssertConfig('assert-config:state-updated')
    }
    syncAssertSuppression()
    return true
  }
)

ipcMain.handle('assert-config:save', async (_event, config: any) => {
  const s = getAssertFlowState()
  const type = s.selectedType
  if (!type) return false
  const window = session.windows.getLastPlaybackWindow()
  if (!window) return false
  const sessionData = await session.state.get()
  if (sessionData.state.status !== 'recording') {
    await cleanupAssertFlow()
    return false
  }
  const { attributes, child } = buildAssertCommitParts(type, config, s)
  const element = s.element
  window.webContents.send('assert:commit', {
    type,
    locators: element?.locators ?? '',
    locatorFile: element?.locatorFile,
    url: element?.url,
    frameLocation: element?.frameLocation,
    attributes,
    child,
  })
  pushRecordedActionEntries([
    {
      id: randomUUID(),
      command: `assert ${type}`,
      comment: buildAssertHistoryComment(type, config, s),
      value: String(child?.value ?? ''),
      target:
        element?.locators?.find(([name]) => name !== 'readableName')?.[0] ?? '',
      createdAt: new Date().toISOString(),
    },
  ])
  await cleanupAssertFlow()
  return true
})

ipcMain.handle('assert-config:cancel', async () => {
  await cleanupAssertFlow()
  return true
})

ipcMain.on('assert:element-selected', async (_event, payload: AssertElement) => {
  setAssertElement(payload)
  setAssertStep('config')
  setAssertionModeEnabled(false)
  await session.api.recorder.requestSelectElement(false, 'target')
  const window = session.windows.getLastPlaybackWindow()
  if (window) {
    await session.windows.showAssertConfig(window)
  }
  syncAssertSuppression()
})

ipcMain.on('assert:invalid-checked-element', () => {
  dialog.showMessageBox({
    type: 'warning',
    title: 'Invalid element for "checked" assertion',
    message:
      'This element cannot be used for a "checked" assertion. Please select a checkbox, radio button, or option element.',
    buttons: ['OK'],
  })
})

ipcMain.on('assert:alert-seen', (_event, text: string) => {
  setAssertAlertSeen(String(text ?? ''))
  session.windows.broadcastToAssertConfig('assert-config:state-updated')
})

ipcMain.on('update-browser-window-resolution', (_event, value) => {
  const [widthInput, heightInput] = String(value).split('-')
  const width = parseInt(widthInput, 10)
  const height = parseInt(heightInput, 10)
  if (Number.isNaN(width) || Number.isNaN(height)) {
    return
  }

  let window = session.windows.getPlaybackWindowForWebContents(_event.sender)
  if (!window) {
    window = session.windows.getLastPlaybackWindow()
  }
  if (!window) {
    window = BrowserWindow.getFocusedWindow() ?? BrowserWindow.getAllWindows()[0]
  }
  if (!window) {
    return
  }

  session.windows.resizePlaybackContentWindow(window, width, height)
})

ipcMain.on('new-tests-received', (_event) =>  {
  console.log(`new-tests-received`)
  process.env.IS_TESTS_UPDATED = 'true'
})

ipcMain.on('no-valid-locators-found', (_event) => {
  dialog.showMessageBox({
    type: 'warning',
    title: 'Locator Warning',
    message: 'No valid locators were found for the element you interacted with.',
    buttons: ['OK']
  })
})

ipcMain.on('no-valid-url-found', (_event) => {
  dialog.showMessageBox({
    type: 'warning',
    title: 'Website URL not specified',
    message: 'Please configure website url in ui.xml config file',
    buttons: ['OK'],
  })
})

ipcMain.on('shadow-root-closed-message', (_event) => {
  dialog.showMessageBox({
    type: 'warning',
    title: 'Shadow Root Warning',
    message: 'Cannot access content because the shadow root is closed.',
    buttons: ['OK']
  })
})

ipcMain.on('drag-by-coordinates-not-supported', (_event) => {
  dialog.showMessageBox({
    type: 'warning',
    title: 'Drag and Drop Warning',
    message:
      'This action was not recorded: drag and drop can only be recorded when the element is dropped onto another element or container, not when it is just moved to a new position within the same container.',
    buttons: ['OK'],
  })
})

// Respect the OSX convention of having the application in memory even
// after all windows have been closed
let allWindowsClosed = false
let isGracefulQuitInProgress = false
let isBeforeQuitInProgress = false

app.on('activate', async () => {
  if (allWindowsClosed) {
    allWindowsClosed = false
    await session.system.startup()
  }
})

app.on('before-quit', (e) => {
  if (isGracefulQuitInProgress) {
    return
  }
  e.preventDefault()
  if (isBeforeQuitInProgress) {
    return
  }
  isBeforeQuitInProgress = true
  setImmediate(async () => {
    try {
      const successfulExit = await session.system.beforeQuit()
      if (successfulExit) {
        isGracefulQuitInProgress = true
        app.quit()
      }
    } catch (error) {
      console.error('Error during graceful shutdown:', error)
    } finally {
      isBeforeQuitInProgress = false
    }
  })
})

app.on('window-all-closed', async () => {
  allWindowsClosed = true
  if (process.platform === 'darwin') {
    await session.system.shutdown()
  } else if (!isBeforeQuitInProgress) {
    await session.system.quit()
  }
})

app.on(
  'certificate-error',
  (event, _webContents, _url, _error, _certificate, callback) => {
    session.state.getUserPrefs().then((userPrefs) => {
      console.log(userPrefs)
      if (
        userPrefs.ignoreCertificateErrorsPref === 'Yes' &&
        _url.startsWith(session.projects.project.url)
      ) {
        event.preventDefault()
        callback(true)
      } else callback(false)
    })
  }
)
