import React, { useState, useEffect } from 'react'
import { ipcRenderer } from 'electron'
import { STORAGE_KEYS } from '../constants'

export const useRecordingConfig = () => {
  const [isAutoWaitEnabled, setIsAutoWaitEnabled] = useState<boolean>(
    localStorage.getItem(STORAGE_KEYS.autoWaitEnabled) === 'true'
  )
  const [autoWaitTime, setAutoWaitTime] = useState<string>(
    localStorage.getItem(STORAGE_KEYS.autoWaitTime) || '2'
  )
  const [isAutoScreenshotEnabled, setIsAutoScreenshotEnabled] =
    useState<boolean>(
      localStorage.getItem(STORAGE_KEYS.autoScreenshotEnabled) === 'true'
    )
  const [screenshotWidth, setScreenshotWidth] = useState<string>(
    localStorage.getItem(STORAGE_KEYS.screenshotWidth) ||
      localStorage.getItem('screenshotWidth') ||
      '1728'
  )
  const [screenshotHeight, setScreenshotHeight] = useState<string>(
    localStorage.getItem(STORAGE_KEYS.screenshotHeight) ||
      localStorage.getItem('screenshotHeight') ||
      '992'
  )

  useEffect(() => {
    ipcRenderer.send('set-is-auto-wait-enabled', isAutoWaitEnabled)
    ipcRenderer.send('set-auto-wait-time', autoWaitTime)
    ipcRenderer.send('set-is-auto-screenshot-enabled', isAutoScreenshotEnabled)
    ipcRenderer.send('set-screenshot-width', screenshotWidth)
    ipcRenderer.send('set-screenshot-height', screenshotHeight)
  }, [
    isAutoWaitEnabled,
    autoWaitTime,
    isAutoScreenshotEnabled,
    screenshotWidth,
    screenshotHeight,
  ])

  const onToggleAutoWait = (value: boolean) => {
    setIsAutoWaitEnabled(value)
    localStorage.setItem(STORAGE_KEYS.autoWaitEnabled, `${value}`)
  }

  const handleAutoWaitTimeChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const cleaned = e.target.value.replace(/[^0-9]/g, '')
    setAutoWaitTime(cleaned)
    localStorage.setItem(STORAGE_KEYS.autoWaitTime, cleaned)
  }

  const onToggleAutoScreenshot = (value: boolean) => {
    setIsAutoScreenshotEnabled(value)
    localStorage.setItem(STORAGE_KEYS.autoScreenshotEnabled, `${value}`)
  }

  const handleScreenshotWidthChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const cleaned = e.target.value.replace(/[^0-9]/g, '')
    setScreenshotWidth(cleaned)
    localStorage.setItem(STORAGE_KEYS.screenshotWidth, cleaned)
  }

  const handleScreenshotHeightChange = (
    e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
  ) => {
    const cleaned = e.target.value.replace(/[^0-9]/g, '')
    setScreenshotHeight(cleaned)
    localStorage.setItem(STORAGE_KEYS.screenshotHeight, cleaned)
  }

  const applyBrowserWindowResolution = () => {
    if (!screenshotWidth || !screenshotHeight) return
    ipcRenderer.send(
      'update-browser-window-resolution',
      `${screenshotWidth}-${screenshotHeight}`
    )
  }

  return {
    autoWait: {
      isAutoWaitEnabled,
      onToggleAutoWait,
      autoWaitTime,
      handleAutoWaitTimeChange,
    },
    autoScreenshot: {
      isAutoScreenshotEnabled,
      onToggleAutoScreenshot,
      screenshotWidth,
      handleScreenshotWidthChange,
      screenshotHeight,
      handleScreenshotHeightChange,
      applyBrowserWindowResolution,
    },
  }
}
