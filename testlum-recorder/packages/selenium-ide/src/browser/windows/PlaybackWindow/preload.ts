import { PluginPreloadOutputShape } from '@seleniumhq/side-api'
import api from 'browser/api'
import apiMutators from 'browser/api/mutator'
import preload from 'browser/helpers/preload'
import { contextBridge, ipcRenderer, webFrame } from 'electron'
import Recorder from './preload/recorder'

;(async () => {
  console.log('Preloading?')
  const plugins = await preload({
    recorder: api.recorder,
    mutators: { recorder: apiMutators.recorder },
  })
  console.log('Preloading!')
  console.log('Executing webframe script?')
  webFrame.executeJavaScript(`
      Object.defineProperty(navigator, 'webdriver', {
        get () {
          return true
        } 
      })
    `)
  console.log('Executed webframe script?')
  console.log('Initializing the recorder')
  if (!window.document.URL.startsWith('file://')) {
    const recorder = new Recorder(
      window,
      plugins.filter(Boolean) as PluginPreloadOutputShape[]
    )
    recorder.attach()
  }
  console.log('Recorder initialized')

  contextBridge.exposeInMainWorld('electronTabs', {
    create: (url: string) => ipcRenderer.invoke('tabs:create', url),
    navigate: (id: number, url: string) =>
      ipcRenderer.invoke('tabs:navigate', id, url),
    activate: (id: number) => ipcRenderer.invoke('tabs:activate', id),
    close: (id: number) => ipcRenderer.invoke('tabs:close', id),
  })

  contextBridge.exposeInMainWorld('env', {
    PROJECT_BASE_URL: process.env.PROJECT_BASE_URL,
  })

  contextBridge.exposeInMainWorld('globalRecordingConfiguration', {
    isAutoWaitEnabled: (isEnabled: boolean) => {
      ipcRenderer.send('set-is-auto-wait-enabled', isEnabled)
    },
    autoWaitTime: (timeToWait: string)=> {
      ipcRenderer.send('set-auto-wait-time', timeToWait)
    },
    isAutoScreenshotEnabled: (isEnabled: boolean) => {
      ipcRenderer.send('set-is-auto-screenshot-enabled', isEnabled)
    },
    screenshotMatchPercentage: (percentage: string) => {
      ipcRenderer.send('set-screenshot-match-percentage', percentage)
    },
    screenshotWidth: (width: string) => {
      ipcRenderer.send('set-screenshot-width', width)
    },
    screenshotHeight: (height: string) => {
      ipcRenderer.send('set-screenshot-height', height)
    },
    browserWindowResolution: (resolution: string) => {
      ipcRenderer.send('update-browser-window-resolution', resolution)
    }

  })
})()
