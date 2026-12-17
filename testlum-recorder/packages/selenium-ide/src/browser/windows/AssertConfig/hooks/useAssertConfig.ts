import { useEffect, useState } from 'react'
import { ipcRenderer } from 'electron'
import { AssertConfigState, AssertType } from '../types'

const EMPTY_STATE: AssertConfigState = {
  step: 'idle',
  selectedType: null,
  alertAvailable: false,
  alertText: '',
  pageTitle: '',
  element: null,
}

export const useAssertConfig = () => {
  const [state, setState] = useState<AssertConfigState>(EMPTY_STATE)

  const refresh = () => {
    ipcRenderer
      .invoke('assert-config:get-state')
      .then((next: AssertConfigState) => setState(next || EMPTY_STATE))
      .catch(console.error)
  }

  useEffect(() => {
    refresh()
    const onUpdate = () => refresh()
    ipcRenderer.on('assert-config:state-updated', onUpdate)
    return () => {
      ipcRenderer.removeListener('assert-config:state-updated', onUpdate)
    }
  }, [])

  const selectType = (type: AssertType) => {
    ipcRenderer.invoke('assert-config:select-type', type).catch(console.error)
  }

  const save = (config: Record<string, unknown>) => {
    ipcRenderer.invoke('assert-config:save', config).catch(console.error)
  }

  const cancel = () => {
    ipcRenderer.invoke('assert-config:cancel').catch(console.error)
  }

  return { state, selectType, save, cancel }
}
