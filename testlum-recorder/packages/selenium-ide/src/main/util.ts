import { ChildProcess, spawn } from 'child_process'
import { app, BrowserWindow } from 'electron'
import { debuglog, inspect } from 'util'
import { fetchRecorderConfig } from '@seleniumhq/side-api'
import { Session } from './types'

export const COLOR_BLACK = '\x1b[30m'
export const COLOR_RED = '\x1b[31m'
export const COLOR_GREEN = '\x1b[32m'
export const COLOR_YELLOW = '\x1b[33m'
export const COLOR_BLUE = '\x1b[34m'
export const COLOR_MAGENTA = '\x1b[35m'
export const COLOR_CYAN = '\x1b[36m'
export const COLOR_WHITE = '\x1b[37m'

export const isAutomated = process.argv.includes('--enable-automation')

export const vdebuglog = (namespace: string, color: string) => {
  const isBin = app.isPackaged
  const prefix = isBin ? `${namespace}: ` : color
  const log = isBin ? console.log : debuglog(namespace)
  const suffix = isBin ? '' : '\x1b[0m'
  return (...args: any[]) => {
    const str = args.map((v) => inspect(v)).join(' ')
    log(`${prefix}${str}${suffix}`)
  }
}

export const sleep = (duration: number) =>
  new Promise((resolve) => setTimeout(resolve, duration))

export const killProcessTree = (proc?: ChildProcess): Promise<void> =>
  new Promise((resolve) => {
    if (!proc || proc.pid === undefined || proc.killed || proc.exitCode !== null) {
      resolve()
      return
    }
    const pid = proc.pid
    if (process.platform === 'win32') {
      const killer = spawn('taskkill', ['/pid', String(pid), '/t', '/f'])
      killer.on('exit', () => resolve())
      killer.on('error', () => {
        try {
          proc.kill('SIGKILL')
        } catch (_e) {}
        resolve()
      })
    } else {
      proc.once('exit', () => resolve())
      try {
        proc.kill('SIGTERM')
      } catch (_e) {
        resolve()
        return
      }
      setTimeout(() => {
        try {
          if (!proc.killed && proc.exitCode === null) {
            proc.kill('SIGKILL')
          }
        } catch (_e) {}
        resolve()
      }, 2000)
    }
  })

export const initRecorderConfig = async (session?: Session) => {
  try {
    const config = await fetchRecorderConfig()
    if (!config) {
      BrowserWindow.getAllWindows().forEach((win) => win.close())
      console.error('Failed to fetch recorder config — closing windows')
      return
    }

    if (config.projectBasePath) {
      process.env.PROJECT_BASE_PATH = config.projectBasePath
    }
    if (config.scenarioPath) {
      process.env.SCENARIO_PATH = config.scenarioPath
    }

    const absoluteUrl = toAbsoluteUrl(config.baseUrl)
    if (absoluteUrl && session) {
      process.env.PROJECT_BASE_URL = absoluteUrl
      session.projects.project.url = absoluteUrl

      const playbackWindow = session.windows.getLastPlaybackWindow()
      const currentUrl = playbackWindow?.webContents.getURL()
      if (
        playbackWindow &&
        session.state.state.status !== 'recording' &&
        shouldNavigatePlaybackToProjectUrl(currentUrl)
      ) {
        playbackWindow.loadURL(absoluteUrl).catch((error) => {
          console.error('Failed to open project URL from IDE', error)
        })
      }
    }
  } catch (error) {
    console.error('Error initialising recorder config:', error)
  }
}

function toAbsoluteUrl(url?: string): string | undefined {
  if (!url) return undefined
  try {
    return new URL(url).toString()
  } catch (_e) {
    return undefined
  }
}

function shouldNavigatePlaybackToProjectUrl(currentUrl?: string): boolean {
  if (!currentUrl) return true
  if (currentUrl === 'about:blank') return true
  if (currentUrl.startsWith('data:text/html')) return true
  if (currentUrl.startsWith('chrome-error://')) return true
  return false
}
