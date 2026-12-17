import { useState, useEffect } from 'react'
import { ipcRenderer } from 'electron'
import { HistoryEntry } from '../types'

const deduplicateClickBeforeInput = (
  entries: HistoryEntry[]
): HistoryEntry[] => {
  const toRemove = new Set<string>()
  for (let i = 0; i < entries.length - 1; i++) {
    const current = entries[i]
    const next = entries[i + 1]
    if (
      current.command === 'input' &&
      next.command === 'click' &&
      current.target === next.target
    ) {
      toRemove.add(next.id)
    }
  }
  return toRemove.size ? entries.filter((e) => !toRemove.has(e.id)) : entries
}

export const useRecordingState = () => {
  const [isRecording, setIsRecording] = useState(false)
  const [urlValue, setUrlValue] = useState('')
  const [history, setHistory] = useState<HistoryEntry[]>([])
  const [showRecordPopup, setShowRecordPopup] = useState<boolean>(true)

  useEffect(() => {
    Promise.all([
      window.sideAPI?.state.get(),
      ipcRenderer.invoke('recorder-controls:get-current-url'),
    ])
      .then(([sessionData, currentUrl]) => {
        setIsRecording(sessionData.state.status === 'recording')
        setUrlValue(
          currentUrl ||
            (window as any).env?.PROJECT_BASE_URL ||
            sessionData.project.url ||
            ''
        )
      })
      .catch(console.error)

    ipcRenderer
      .invoke('recorder-controls:get-history')
      .then((entries: HistoryEntry[]) => {
        setHistory(
          Array.isArray(entries) ? deduplicateClickBeforeInput(entries) : []
        )
      })
      .catch(console.error)

    ipcRenderer
      .invoke('recorder-controls:get-show-record-popup')
      .then((enabled: boolean) => setShowRecordPopup(Boolean(enabled)))
      .catch(console.error)

    const onHistoryUpdate = (
      _event: unknown,
      entries: HistoryEntry[],
      removedIds: string[] = []
    ) => {
      if (!Array.isArray(entries) || (!entries.length && !removedIds.length)) {
        return
      }
      setHistory((prev) => {
        const afterRemoval = removedIds.length
          ? prev.filter((e) => !removedIds.includes(e.id))
          : prev
        if (!entries.length) {
          return afterRemoval
        }
        return [...entries.reverse(), ...afterRemoval].slice(0, 200)
      })
    }

    const onMutate = (path: string) => {
      if (path === 'recorder.start') setIsRecording(true)
      if (path === 'recorder.stop') setIsRecording(false)
    }

    const onUrlChanged = (_event: unknown, url: string) => {
      setUrlValue(url)
    }

    ipcRenderer.on('recorder-action-recorded', onHistoryUpdate)
    ipcRenderer.on('recorder-controls:url-changed', onUrlChanged)
    window.sideAPI?.state.onMutate.addListener(onMutate)
    return () => {
      ipcRenderer.removeListener('recorder-action-recorded', onHistoryUpdate)
      ipcRenderer.removeListener('recorder-controls:url-changed', onUrlChanged)
      window.sideAPI?.state.onMutate.removeListener(onMutate)
    }
  }, [])

  const handleToggleShowRecordPopup = async (enabled: boolean) => {
    setShowRecordPopup(enabled)
    await ipcRenderer.invoke('recorder-controls:set-show-record-popup', enabled)
  }

  return {
    isRecording,
    urlValue,
    setUrlValue,
    history,
    showRecordPopup,
    handleToggleShowRecordPopup,
  }
}
