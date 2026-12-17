import electron, {
  BrowserView,
  BrowserWindow,
  BrowserWindowConstructorOptions,
  ipcMain,
  Menu,
} from 'electron'
import Commands from '@seleniumhq/side-model/dist/Commands'
import * as windowConfigs from 'browser/windows/controller'
import { WindowConfig } from 'browser/types'
import { existsSync, readFileSync } from 'fs'
import kebabCase from 'lodash/fp/kebabCase'
import { Session } from 'main/types'
import storage from 'main/store'
import { join } from 'node:path'
import { platform } from 'node:os'
import BaseController from '../Base'
import { isAutomated } from 'main/util'
import {
  getAssertFlowState,
  resetAssertFlow,
  setAssertStep,
} from 'main/assertFlowState'
import { setAssertionModeEnabled } from 'main/recorderControlState'

const playbackWindowName = 'playback-window'
// Matches a trailing tab-index suffix like " [2]" appended to a window title
const tabIndexSuffixPattern = / \[\d+\]$/
const playbackCSS = readFileSync(join(__dirname, 'highlight.css'), 'utf-8')
const recorderControlsPanelWidth = 420
const assertConfigWidth = 480
const assertConfigHeight = 640
const playbackWindowOptions = {
  webPreferences: {
    devTools: !isAutomated,
    nodeIntegration: true,
    contextIsolation: true,
    enableRemoteModule: true,
    nodeIntegrationInSubFrames: true,
    backgroundThrottling: false,
    preload: join(__dirname, `playback-window-preload-bundle.js`),
  },
}

const isMac = platform() === 'darwin'

const getPlaybackLoadingHTML = (themePref: string) => {
  const useDark = themePref === 'Dark'
  const useSystem = themePref === 'System'
  const rootClass = useDark ? 'forced-dark' : useSystem ? 'system' : 'forced-light'
  return `<!DOCTYPE html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>Loading Scenario</title>
    <style>
      :root {
        --bg: #FFFFFF;
        --panel: #F8F9FB;
        --text: #1A1A1A;
        --muted: #6B7280;
        --accent: #3376CB;
      }
      @media (prefers-color-scheme: dark) {
        .system {
          --bg: #2B2D30;
          --panel: #1E1F22;
          --text: #F4F4F5;
          --muted: #A1A1AA;
          --accent: #FD8300;
        }
      }
      .forced-dark {
        --bg: #2B2D30;
        --panel: #1E1F22;
        --text: #F4F4F5;
        --muted: #A1A1AA;
        --accent: #FD8300;
      }
      .forced-light {
        --bg: #FFFFFF;
        --panel: #F8F9FB;
        --text: #1A1A1A;
        --muted: #6B7280;
        --accent: #3376CB;
      }
      * { box-sizing: border-box; }
      body {
        margin: 0;
        min-height: 100vh;
        display: grid;
        place-items: center;
        background: var(--bg);
        color: var(--text);
        font-family: "Inter", "Segoe UI", Roboto, sans-serif;
      }
      .card {
        width: min(320px, calc(100vw - 48px));
        border: 1px solid rgba(127, 127, 127, 0.28);
        background: var(--panel);
        border-radius: 14px;
        padding: 24px 22px;
        display: flex;
        align-items: center;
        gap: 16px;
        box-shadow: 0 10px 30px rgba(0,0,0,.08);
      }
      .spinner {
        width: 24px;
        height: 24px;
        border: 3px solid rgba(127, 127, 127, 0.25);
        border-top-color: var(--accent);
        border-radius: 50%;
        animation: spin .9s linear infinite;
        flex-shrink: 0;
      }
      .title {
        font-size: 15px;
        font-weight: 600;
        margin: 0;
      }
      .subtitle {
        font-size: 13px;
        color: var(--muted);
        margin: 3px 0 0;
      }
      @keyframes spin { to { transform: rotate(360deg); } }
    </style>
  </head>
  <body class="${rootClass}">
    <div class="card">
      <div class="spinner"></div>
      <div>
        <p class="title">Loading scenario from IDE...</p>
        <p class="subtitle">URL from ui.xml will be opened soon</p>
      </div>
    </div>
  </body>
</html>`
}

export type WindowLoader = (
  opts?: BrowserWindowConstructorOptions
) => BrowserWindow

export interface WindowLoaderMap {
  [key: string]: WindowLoader
}

export type WindowLoaderFactory = (session: Session) => WindowLoader

export interface WindowLoaderFactoryMap {
  [key: string]: WindowLoaderFactory
}

const windowLoaderFactoryMap: WindowLoaderFactoryMap = Object.fromEntries(
  Object.entries(windowConfigs).map(
    ([key, { window }]: [string, WindowConfig]) => {
      const filename = kebabCase(key)
      const preloadPath = join(__dirname, `${filename}-preload-bundle.js`)
      const hasPreload = existsSync(preloadPath)
      const windowLoader: WindowLoaderFactory =
        (session: Session) =>
        (options: BrowserWindowConstructorOptions = {}) => {
          const windowConfig = window(session)
          const win = new BrowserWindow({
            ...windowConfig,
            webPreferences: {
              devTools: !isAutomated,
              ...(windowConfig?.webPreferences ?? {}),
              preload: hasPreload ? preloadPath : undefined,
              sandbox: hasPreload ? false : undefined,
            },
            ...options,
          })
          win.loadFile(join(__dirname, `${filename}.html`))
          return win
        }
      return [key, windowLoader]
    }
  )
)

const makeWindowLoaders = (session: Session): WindowLoaderMap =>
  Object.fromEntries(
    Object.entries(windowLoaderFactoryMap).map(([key, loader]) => [
      kebabCase(key),
      loader(session),
    ])
  )

export default class WindowsController extends BaseController {
  handlesToIDs: { [key: string]: number } = {}
  playbackWindows: BrowserWindow[] = []
  lastFocusedPlaybackWindow: BrowserWindow | null = null
  tabActivatingInProgress = false
  isShuttingDown = false
  recorderControlsByPlaybackWindowID: Map<number, BrowserView> = new Map()
  assertConfigView: BrowserView | null = null
  assertConfigParentWindowID: number | null = null
  windowLoaders: WindowLoaderMap = makeWindowLoaders(this.session)
  windows: { [key: string]: BrowserWindow } = {}

  constructor(session: Session) {
    super(session)
    ipcMain.handle('show-shortcut-menu', async (event) => {
      if (session.state.state.status != 'recording') {
        return null
      }
      return new Promise((resolve) => {
        let contextMenuParams: Electron.ContextMenuParams
        let handled = false
        const template = [
          'verifyText',
          'verifyChecked',
          'verifyElementPresent',
          'waitForElementVisible',
        ].map((cmd) => {
          return {
            label: Commands[cmd].name,
            click() {
              handled = true
              resolve({
                cmd,
                params: contextMenuParams,
              })
            },
          }
        })
        const menu = Menu.buildFromTemplate([
          {
            label: 'Testlum Recorder',
            submenu: template,
          },
        ])
        menu.once('menu-will-close', () => {
          // execute after menu click-function trigger
          setTimeout(() => {
            if (!handled) {
              resolve(null)
            }
          })
        })
        event.sender.once('context-menu', (_event, params) => {
          contextMenuParams = params
        })
        menu.popup()
      })
    })

    ipcMain.handle('tabs:create', async (_event, url: string) => {
      const window = await this.openPlaybackWindow({ show: false })
      await window.webContents
        .loadURL(url)
        .then(() => console.log('ok'))
        .catch(console.error)
      window.show()
      return { id: window.id, url }
    })

    ipcMain.handle('tabs:navigate', async (_event, id: number, url: string) => {
      const win = BrowserWindow.fromId(id)
      if (win) {
        await win.loadURL(url)
      }
    })

    ipcMain.handle('tabs:activate', async (_event, id: number) => {
      const win = BrowserWindow.fromId(id)
      if (win) {
        this.tabActivatingInProgress = true
        win.focus()
        setImmediate(() => { this.tabActivatingInProgress = false })
      }
    })

    ipcMain.handle('tabs:close', async (_event, id: number) => {
      const win = BrowserWindow.fromId(id)
      if (win) {
        await this.removePlaybackWindow(win)
        win.close()
      }
    })
  }

  async broadcast(path: string, ...args: any) {
    Object.values(this.windows).forEach((window) => {
      window.webContents.send(path, ...args)
    })
  }

  broadcastToPlaybackWindows(path: string, ...args: any) {
    this.playbackWindows.forEach((window) => {
      if (!window.isDestroyed()) {
        window.webContents.send(path, ...args)
      }
    })
  }

  broadcastToRecorderControls(path: string, ...args: any) {
    this.recorderControlsByPlaybackWindowID.forEach((view) => {
      if (!view.webContents.isDestroyed()) {
        view.webContents.send(path, ...args)
      }
    })
  }

  broadcastToAssertConfig(path: string, ...args: any) {
    const view = this.assertConfigView
    if (view && !view.webContents.isDestroyed()) {
      view.webContents.send(path, ...args)
    }
  }

  async close(name: string): Promise<boolean> {
    const window = this.windows[name]
    if (!window) {
      return false
    }
    delete this.windows[name]
    if (!window.isDestroyed()) {
      window.close()
    }
    return true
  }

  async closeAll(): Promise<void> {
    await this.close('project-editor')
    // await this.close('logger')
    await this.closeAllPlaybackWindows()
  }

  async closeAllPlaybackWindows(): Promise<void> {
    this.isShuttingDown = true

    this.hideAssertConfig()
    resetAssertFlow()
    this.recorderControlsByPlaybackWindowID.forEach((view, windowID) => {
      const window = BrowserWindow.fromId(windowID)
      if (window && !window.isDestroyed()) {
        window.removeBrowserView(view)
      }
      if (view.webContents && !view.webContents.isDestroyed()) {
        view.webContents.close()
      }
    })
    this.recorderControlsByPlaybackWindowID.clear()

    const playbackWindows = [...this.playbackWindows]
    this.playbackWindows = []
    this.lastFocusedPlaybackWindow = null
    playbackWindows.forEach((window) => {
      if (window.isDestroyed()) {
        return
      }
      window.removeAllListeners('resize')
      window.removeAllListeners('moved')
      window.removeAllListeners('focus')
      window.removeAllListeners('close')
      window.close()
    })
  }

  async get(name: string): Promise<BrowserWindow> {
    return this.windows[name]
  }

  getLastPlaybackWindow(): BrowserWindow {
    return this.lastFocusedPlaybackWindow ?? this.playbackWindows[this.playbackWindows.length - 1]
  }

  async open(
    name: string,
    opts: BrowserWindowConstructorOptions = {}
  ): Promise<boolean> {
    if (!this.windowLoaders[name]) {
      throw new Error(`Invalid window name supplied '${name}'!`)
    }
    if (this.windows[name]) {
      return false
    }
    const window = this.windowLoaders[name](opts)
    this.windows[name] = window
    window.on('closed', () => {
      delete this.windows[name]
    })
    return true
  }

  async openCustom(
    name: string,
    filepath: string,
    opts: BrowserWindowConstructorOptions = {}
  ) {
    const window = new BrowserWindow({
      ...opts,
      webPreferences: {
        // This should be the default preload, which just adds the sideAPI to the window
        preload: join(__dirname, `project-editor-preload-bundle.js`),
        ...(opts?.webPreferences ?? {}),
      },
      show: false,
    })
    this.windows[name] = window
    await window.loadURL(`file://${filepath}`)
    await this.useWindowState(
      window,
      'windowSize' + name,
      'windowPosition' + name
    )
    window.show()
    return true
  }

  async getPlaybackWindowByHandle(handle: string) {
    const id = this.handlesToIDs[handle]
    return this.playbackWindows.find((bw) => bw.id === id)
  }

  async getPlaybackWindowHandleByID(id: number) {
    const handle = Object.entries(this.handlesToIDs).find(
      ([_, value]) => value === id
    )?.[0]
    return handle
  }

  async openPlaybackWindow(opts: BrowserWindowConstructorOptions = {}) {
    if (!opts.title && this.playbackWindows.length > 0) {
      return this.playbackWindows[0]
    }

    const browserWindow = this.windowLoaders[playbackWindowName](opts)
    this.handlePlaybackWindow(browserWindow)
    this.arrangeWindow(
      browserWindow,
      'windowSizePlayback',
      'windowPositionPlayback'
    )

    if (!opts.title) {
      const targetUrl =
        process.env.PROJECT_BASE_URL ?? this.session.projects.project.url
      if (targetUrl) {
        try {
          await browserWindow.loadURL(targetUrl)
        } catch (e) {
          console.error('Failed to open playback URL', e)
        }
      } else {
        try {
          const userPrefs = await this.session.state.getUserPrefs()
          const loadingHTML = getPlaybackLoadingHTML(
            userPrefs.themePref || 'System'
          )
          await browserWindow.loadURL(
            `data:text/html;charset=UTF-8,${encodeURIComponent(loadingHTML)}`
          )
        } catch (e) {
          console.error('Failed to open playback waiting screen', e)
        }
      }
    } else {
      browserWindow.webContents.executeJavaScript(
        `document.title = "${opts.title}";`
      )
    }

    return browserWindow
  }

  async changePlaybackWindow(opts: BrowserWindowConstructorOptions = {}) {
    if (this.playbackWindows[0]) {
      return this.playbackWindows[0]
    }
    const playbackWindowsLength = this.playbackWindows.length
    const lastPlaybackWindow = this.getLastPlaybackWindow()
    const browserWindow = this.windowLoaders[playbackWindowName](opts)
    this.handlePlaybackWindow(browserWindow)
    this.arrangeWindow(
      browserWindow,
      'windowSizePlayback',
      'windowPositionPlayback'
    )
    if (opts.title) {
      browserWindow.webContents.executeJavaScript(
        `document.title = "${opts.title}";`
      )
    }
    if (lastPlaybackWindow !== browserWindow) {
      if (playbackWindowsLength !== 0) {
        lastPlaybackWindow.addTabbedWindow(browserWindow)
      }
    }
    return browserWindow
  }

  async registerPlaybackWindowHandle(handle: string, id: number) {
    this.handlesToIDs[handle] = id
  }

  handlePlaybackWindow(window: BrowserWindow) {
    this.isShuttingDown = false
    this.playbackWindows.push(window)
    window.webContents.insertCSS(playbackCSS)
    window.webContents.setWindowOpenHandler((details) => {
      this.session.recorder.handleNewWindow(details)
      return {
        action: 'allow',
        overrideBrowserWindowOptions: playbackWindowOptions,
      }
    })

    window.webContents.on('did-create-window', (win) =>
      this.handlePlaybackWindow(win)
    )
    window.webContents.on('page-title-updated', (event, title) => {
      if (this.isShuttingDown || window.isDestroyed()) return
      const baseTitle = title.replace(tabIndexSuffixPattern, '')
      const nextTitle = this.buildPlaybackWindowTitle(window, baseTitle)
      if (title !== nextTitle) {
        event.preventDefault()
        window.setTitle(nextTitle)
      }
    })
    // This block listens for frames to be created
    // Upon being so, we check if our API is available
    // If not, we reload and check again until it is.
    // This is to overcome a quirk in Electron where
    // the preload scripts will sometimes just fail to register or something
    window.webContents.on('frame-created', async (_event, details) => {
      const frame = details.frame
      await frame.once('dom-ready', async () => {
        const hasAPI = await frame.executeJavaScript('window.sideAPI')
        if (!hasAPI) {
          frame.reload()
        }
        await this.session.api.recorder.onFrameRecalculate.dispatchEvent()
      })
    })
    window.on('focus', () => {
      if (this.isShuttingDown || window.isDestroyed()) {
        return
      }
      if (!this.tabActivatingInProgress) {
        const windowIndex = this.playbackWindows.indexOf(window)
        if (
          this.session.state.state.status === 'recording' &&
          this.playbackWindows.length > 1 &&
          window !== this.lastFocusedPlaybackWindow
        ) {
          this.session.api.recorder.recordNewCommand({
            command: 'browserTab',
            target: 'switch',
            value: '',
            tabMetaInfo: String(windowIndex + 1),
          }).catch(console.error)
        }
      }
      this.lastFocusedPlaybackWindow = window
    })
    window.on('close', () => {
      if (this.isShuttingDown) {
        return
      }
      if (
        this.session.state.state.status === 'recording' &&
        this.playbackWindows.length > 1
      ) {
        const windowIndex = this.playbackWindows.indexOf(window) + 1
        this.session.api.recorder.recordNewCommand({
          command: 'browserTab',
          target: 'close',
          value: '',
          tabMetaInfo: String(windowIndex),
        }).catch(console.error)
      }
    })
    window.webContents.on('did-navigate', (_event, url) => {
      if (url.startsWith('data:')) return
      const view = this.recorderControlsByPlaybackWindowID.get(window.id)
      if (view && !view.webContents.isDestroyed()) {
        view.webContents.send('recorder-controls:url-changed', url)
      }
    })

    window.webContents.on('did-navigate-in-page', (_event, url) => {
      if (url.startsWith('data:')) return
      const view = this.recorderControlsByPlaybackWindowID.get(window.id)
      if (view && !view.webContents.isDestroyed()) {
        view.webContents.send('recorder-controls:url-changed', url)
      }
    })

    window.on('resize', () => this.layoutRecorderControls(window))
    window.on('moved', () => this.layoutRecorderControls(window))
    window.on('closed', () => this.removePlaybackWindow(window))
  }

  async removePlaybackWindow(window: Electron.BrowserWindow) {
    if (this.isShuttingDown) {
      return
    }
    this.hideRecorderControls(window)

    const windowIndex = this.playbackWindows.indexOf(window)
    if (windowIndex === -1) {
      return
    }
    this.playbackWindows.splice(windowIndex, 1)
    if (this.lastFocusedPlaybackWindow === window) {
      this.lastFocusedPlaybackWindow = null
    }
    this.refreshPlaybackWindowTitles()

    const isRecording = this.session.state.state.status === 'recording'

    if (this.playbackWindows.length === 0) {
      if (isRecording) {
        await this.session.api.recorder.stop()
      }
      return
    }

    if (isRecording) {
      const nextWindow = this.playbackWindows[this.playbackWindows.length - 1]
      this.session.recorder.resetFrameContext()
      if (!nextWindow.isDestroyed()) {
        this.lastFocusedPlaybackWindow = nextWindow
        nextWindow.focus()
      }
    }
  }

  buildPlaybackWindowTitle(window: Electron.BrowserWindow, baseTitle: string) {
    const tabIndex = this.playbackWindows.indexOf(window) + 1
    return `${baseTitle} [${tabIndex}]`
  }

  refreshPlaybackWindowTitles() {
    this.playbackWindows.forEach((window) => {
      if (window.isDestroyed()) return
      const baseTitle = window.getTitle().replace(tabIndexSuffixPattern, '')
      window.setTitle(this.buildPlaybackWindowTitle(window, baseTitle))
    })
  }

  async initializePlaybackWindow() {
    this.playbackWindows.forEach((bw) => {
      this.removePlaybackWindow(bw)
      bw.close()
    })
    const window = await this.openPlaybackWindow({ show: false })
    if (isMac) {
      window.setWindowButtonVisibility(true)
    }
    await this.useWindowState(
      window,
      'windowSizePlayback',
      'windowPositionPlayback'
    )
    window.show()
  }

  async getPlaybackWindow() {
    return this.playbackWindows.slice(-1)[0]
  }

  arrangeWindow(
    window: Electron.BrowserWindow,
    sizeKey: string,
    positionKey: string
  ) {
    const size = storage.get(sizeKey) as number[]
    const position = storage.get(positionKey) as number[]
    if (size?.length) window.setSize(size[0], size[1], true)

    const screenElectron = electron.screen.getPrimaryDisplay()

    const sWidth = screenElectron.bounds.width
    const sHeight = screenElectron.bounds.height

    if (position?.length) {
      const adjustedX = position[0] < 0 ? 50 : position[0]
      const adjustedY = position[1] < 0 ? 50 : position[1]
      window.setPosition(adjustedX, adjustedY)

      if (size.length) {
        const adjustedW =
          adjustedX + size[0] > sWidth ? sWidth - adjustedX - 50 : size[0]
        const adjustedH =
          adjustedY + size[1] > sHeight ? sHeight - adjustedY - 50 : size[1]
        window.setSize(adjustedW, adjustedH)
      }
    }
  }

  useWindowState(
    window: Electron.BrowserWindow,
    sizeKey: string,
    positionKey: string
  ) {
    this.arrangeWindow(window, sizeKey, positionKey)
    window.on('moved', () => {
      if (this.isShuttingDown || window.isDestroyed()) return
      const position = window.getPosition() as [number, number]
      storage.set(positionKey as any, position)
    })
    window.on('resize', () => {
      if (this.isShuttingDown || window.isDestroyed()) return
      const size = window.getSize() as [number, number]
      storage.set(sizeKey as any, size)
    })
  }

  async onProjectLoaded() {
    await this.close('splash')
    await this.initializePlaybackWindow()
  }

  async onProjectUnloaded() {
    await this.closeAllPlaybackWindows()
  }

  getPlaybackWindowForWebContents(contents: Electron.WebContents) {
    const window = BrowserWindow.fromWebContents(contents)
    if (!window) return undefined
    if (
      !this.playbackWindows.some(
        (playbackWindow) => playbackWindow.id === window.id
      )
    ) {
      return undefined
    }
    return window
  }

  async toggleRecorderControlsForFocusedPlayback() {
    let targetWindow = BrowserWindow.getFocusedWindow()
    if (
      !targetWindow ||
      !this.playbackWindows.some(
        (playbackWindow) => playbackWindow.id === targetWindow!.id
      )
    ) {
      targetWindow = this.getLastPlaybackWindow()
    }
    if (!targetWindow) return

    await this.toggleRecorderControlsForPlaybackWindow(targetWindow)
  }

  hasRecorderControls(window: BrowserWindow): boolean {
    return this.recorderControlsByPlaybackWindowID.has(window.id)
  }

  async showRecorderControls(window: BrowserWindow) {
    if (this.recorderControlsByPlaybackWindowID.has(window.id)) {
      this.layoutRecorderControls(window)
      return
    }

    const preloadPath = join(__dirname, 'recorder-controls-preload-bundle.js')
    const view = new BrowserView({
      webPreferences: {
        nodeIntegration: true,
        contextIsolation: false,
        preload: existsSync(preloadPath) ? preloadPath : undefined,
        sandbox: existsSync(preloadPath) ? false : undefined,
      },
    })

    this.recorderControlsByPlaybackWindowID.set(window.id, view)
    window.addBrowserView(view)
    this.layoutRecorderControls(window)
    await view.webContents.loadFile(join(__dirname, 'recorder-controls.html'))
  }

  async toggleRecorderControlsForPlaybackWindow(window: BrowserWindow) {
    if (this.hasRecorderControls(window)) {
      this.hideRecorderControls(window)
      return
    }
    await this.showRecorderControls(window)
  }

  hideRecorderControls(window: BrowserWindow) {
    const view = this.recorderControlsByPlaybackWindowID.get(window.id)
    if (!view) return
    if (!window.isDestroyed()) {
      window.removeBrowserView(view)
    }
    this.recorderControlsByPlaybackWindowID.delete(window.id)
    if (view.webContents && !view.webContents.isDestroyed()) {
      view.webContents.close()
    }
  }

  layoutRecorderControls(window: BrowserWindow) {
    if (this.isShuttingDown || window.isDestroyed()) return
    const view = this.recorderControlsByPlaybackWindowID.get(window.id)
    if (!view || view.webContents.isDestroyed()) return

    const [windowWidth, windowHeight] = window.getContentSize()
    view.setBounds({
      x: Math.max(windowWidth - recorderControlsPanelWidth, 0),
      y: 0,
      width: Math.min(recorderControlsPanelWidth, windowWidth),
      height: windowHeight,
    })
    view.setAutoResize({
      width: false,
      height: true,
      horizontal: false,
      vertical: true,
    })
  }

  async openAssertConfigFlow(window: BrowserWindow) {
    resetAssertFlow()
    setAssertStep('select-type')
    this.broadcastToPlaybackWindows('assert-flow-suppressed', true)
    await this.showAssertConfig(window)
  }

  isAssertConfigFlowActive(): boolean {
    return getAssertFlowState().step !== 'idle'
  }

  async closeAssertConfigFlow() {
    resetAssertFlow()
    setAssertionModeEnabled(false)
    await this.session.api.recorder.requestSelectElement(false, 'target')
    this.hideAssertConfig()
    this.broadcastToPlaybackWindows('assert-flow-suppressed', false)
  }

  async showAssertConfig(window: BrowserWindow) {
    this.hideAssertConfig()

    const preloadPath = join(__dirname, 'assert-config-preload-bundle.js')
    const view = new BrowserView({
      webPreferences: {
        nodeIntegration: true,
        contextIsolation: false,
        preload: existsSync(preloadPath) ? preloadPath : undefined,
        sandbox: existsSync(preloadPath) ? false : undefined,
      },
    })

    // Transparent so only the floating card is visible over the page.
    view.setBackgroundColor('#00000000')

    this.assertConfigView = view
    this.assertConfigParentWindowID = window.id
    window.addBrowserView(view)
    this.layoutAssertConfig(window)
    await view.webContents.loadFile(join(__dirname, 'assert-config.html'))
    view.webContents.focus()
  }

  hideAssertConfig() {
    const view = this.assertConfigView
    if (!view) return
    if (this.assertConfigParentWindowID !== null) {
      const window = BrowserWindow.fromId(this.assertConfigParentWindowID)
      if (window && !window.isDestroyed()) {
        window.removeBrowserView(view)
      }
    }
    if (!view.webContents.isDestroyed()) {
      view.webContents.close()
    }
    this.assertConfigView = null
    this.assertConfigParentWindowID = null
  }

  layoutAssertConfig(window: BrowserWindow) {
    const view = this.assertConfigView
    if (!view) return

    const [windowWidth, windowHeight] = window.getContentSize()
    const width = Math.min(assertConfigWidth, windowWidth)
    const height = Math.min(assertConfigHeight, windowHeight)
    view.setBounds({
      x: Math.max(Math.round((windowWidth - width) / 2), 0),
      y: Math.max(Math.round((windowHeight - height) / 2), 0),
      width,
      height,
    })
  }

  resizePlaybackContentWindow(
    targetWindow: BrowserWindow,
    viewportWidth: number,
    viewportHeight: number
  ) {
    const minViewportWidth = Math.max(viewportWidth, 320)
    const minViewportHeight = Math.max(viewportHeight, 240)
    const extraPanelWidth = this.recorderControlsByPlaybackWindowID.has(
      targetWindow.id
    )
      ? recorderControlsPanelWidth
      : 0

    targetWindow.setContentSize(
      minViewportWidth + extraPanelWidth,
      minViewportHeight,
      true
    )
    this.layoutRecorderControls(targetWindow)
  }
}
