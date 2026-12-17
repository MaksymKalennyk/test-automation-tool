import { ipcMain, WebContents } from 'electron'
import {
  BaseListener,
  EventMutator,
  ListenerFn,
  VariadicArgs,
} from '@seleniumhq/side-api'
import { Session } from 'main/types'
import getCore from '../helpers/getCore'
import { COLOR_CYAN, vdebuglog } from 'main/util'

const apiDebugLog = vdebuglog('api', COLOR_CYAN)

export type MainListener<
  ARGS extends VariadicArgs,
  RESULT extends any
> = BaseListener<ARGS> & {
  dispatchEventAsync: (...args: ARGS) => Promise<RESULT[][]>
}

const baseListener = <ARGS extends VariadicArgs, RESULT extends any>(
  path: string,
  session: Session,
  mutator?: EventMutator<ARGS>
): MainListener<ARGS, RESULT> => {
  const listeners: any[] = []
  return {
    addListener(listener) {
      apiDebugLog('Listener added', path)
      listeners.push(listener)
    },
    dispatchEvent(...args) {
      apiDebugLog('Dispatch event', path, args)
      if (mutator) {
        session.api.state.onMutate.dispatchEvent(path, args)
        const newState = mutator(getCore(session), args)
        session.projects.project = newState.project
        session.state.state = newState.state
      }
      return [...listeners].map((fn) => fn(...args))
    },
    async dispatchEventAsync(...args) {
      apiDebugLog('Dispatch event async', path, args)
      if (mutator) {
        session.api.state.onMutate.dispatchEvent(path, args)
        const newState = mutator(getCore(session), args)
        session.projects.project = newState.project
        session.state.state = newState.state
      }
      const results: RESULT[][] = await Promise.all(
        [...listeners].map((fn) => fn(...args))
      )
      return results;
    },
    hasListener(listener) {
      return listeners.includes(listener)
    },
    listeners,
    removeListener(listener) {
      const index = listeners.indexOf(listener)
      if (index === -1) {
        throw new Error(`Unable to remove listener for ${path} ${listener}`)
      }
      apiDebugLog('Listener removed', path)
      listeners.splice(index, 1)
    },
  }
}

const wrappedListener = <ARGS extends VariadicArgs>(
  path: string,
  session: Session,
  mutator?: EventMutator<ARGS>
) => {
  const api = baseListener<ARGS, any>(path, session, mutator)
  const senders: WebContents[] = []
  const senderCounts: number[] = []
  const senderFns: ListenerFn<ARGS>[] = []

  const pendingResponses = new Map<
    string,
    { resolve: (results: any) => void; sender: WebContents }
  >()
  let nextRequestId = 0

  const purgeSender = (sender: WebContents) => {
    pendingResponses.forEach((pending, requestId) => {
      if (pending.sender === sender) {
        pendingResponses.delete(requestId)
        pending.resolve([])
      }
    })
    const index = senders.indexOf(sender)
    if (index !== -1) {
      senders.splice(index, 1)
      senderCounts.splice(index, 1)
      const [senderFn] = senderFns.splice(index, 1)
      api.removeListener(senderFn)
    }
  }

  const removeListener = ({ sender }: Electron.IpcMainEvent) => {
    const index = senders.indexOf(sender)
    if (index !== -1) {
      senderCounts[index] -= 1
      if (senderCounts[index] === 0) {
        purgeSender(sender)
      }
    }
  }
  ipcMain.on(`${path}.removeListener`, removeListener)

  ipcMain.on(`${path}.response`, (_event, requestId: string, results: any) => {
    const pending = pendingResponses.get(requestId)
    if (pending) {
      pendingResponses.delete(requestId)
      pending.resolve(results)
    }
  })

  const addListener = (event: Electron.IpcMainEvent) => {
    const { sender } = event
    const index = senders.indexOf(sender)
    if (index !== -1) {
      senderCounts[index] += 1
      return
    }
    const senderFn = (...args: ARGS) =>
      new Promise((resolve) => {
        if (sender.isDestroyed()) {
          purgeSender(sender)
          resolve([])
          return
        }
        const requestId = `${path}#${nextRequestId++}`
        pendingResponses.set(requestId, { resolve, sender })
        try {
          sender.send(path, requestId, ...args)
        } catch (e) {
          pendingResponses.delete(requestId)
          resolve([])
        }
      })
    api.addListener(senderFn)
    senders.push(sender)
    senderCounts.push(1)
    senderFns.push(senderFn)
    sender.once('destroyed', () => purgeSender(sender))
  }
  ipcMain.on(`${path}.addListener`, addListener)

  ipcMain.on(path, (_event, ...args) => {
    api.dispatchEvent(...(args as ARGS))
  })
  return api
}

interface EventListenerConfig {}

const EventListener =
  <ARGS extends VariadicArgs>(_config?: EventListenerConfig) =>
  (path: string, session: Session, mutator?: EventMutator<ARGS>) =>
    wrappedListener<ARGS>(path, session, mutator)

export default EventListener
