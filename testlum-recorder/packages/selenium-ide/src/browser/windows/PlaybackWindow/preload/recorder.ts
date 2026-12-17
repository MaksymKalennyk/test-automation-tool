// Licensed to the Software Freedom Conservancy (SFC) under one
// or more contributor license agreements.  See the NOTICE file
// distributed with this work for additional information
// regarding copyright ownership.  The SFC licenses this file
// to you under the Apache License, Version 2.0 (the
// "License"); you may not use this file except in compliance
// with the License.  You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.

import { handlers, observers, resetFrameEntry } from './record-handlers'
import * as recordShortcuts from './record-shortcuts'
import { attach, detach } from './prompt-injector'
import {
  EventHandler,
  ExpandedMessageEvent,
  ExpandedMutationObserver,
} from 'browser/types'
import initFindSelect from './find-select'
import {
  Attribute,
  PluginPreloadOutputShape,
  RecordNewCommandInput,
} from '@seleniumhq/side-api'
import LocatorBuilders from './locator-builders'
import { getAlertInjectionScript } from 'browser/windows/PlaybackWindow/preload/utils'
import { randomUUID } from 'crypto'
import { ipcRenderer } from 'electron'

interface AssertCommitPayload {
  type: 'alert' | 'attribute' | 'checked' | 'present' | 'title'
  locators: [string, string][] | ''
  locatorFile?: string
  url?: string
  frameLocation?: string
  attributes: { name: string; value: string }[]
  child?: { command: 'content' | 'text'; value: string } | null
}

export interface RecordingState {
  typeTarget: HTMLElement | null
  typeLock: number
  focusTarget: HTMLInputElement | null
  focusValue: string | null
  tempValue: string | null
  preventType: boolean
  preventClickTwice: boolean
  preventClick: boolean
  enterTarget: HTMLElement | null
  enterValue: string | null
  tabCheck: HTMLElement | null
  lastFiles: string | null
  pendingClickCancel?: (() => void) | null
}

export interface PendingAlert {
  type: 'alert'
  action: 'accept' | 'dismiss'
  message?: string | null
}

/**
 * @param {Window} window
 */
export default class Recorder {
  constructor(window: Window, plugins: PluginPreloadOutputShape[]) {
    this.window = window
    this.plugins = plugins
    this.eventListeners = {}
    this.attached = false
    this.frameLocation = ''
    this.inputTypes = Recorder.inputTypes

    this.getFrameLocation = this.getFrameLocation.bind(this)
    this.setWindowHandle = this.setWindowHandle.bind(this)
    // @ts-expect-error
    this.recordingState = {}
    this.addRecorderTracingAttribute()
    initFindSelect()
    // e.g., once on load
    this.getFrameLocation()

    this.window.sideAPI.recorder.getWinHandleId().then((id) => {
      this.winHandleId = id
    })
    handlers.forEach((handler) => {
      this.addEventHandler(...handler)
    })
    observers.forEach((observer) => {
      this.addMutationObserver(...observer)
    })
    this.setupDialogInterception();
    this.setupAssertCommitListener();
  }

  winHandleId: string = ''
  plugins: PluginPreloadOutputShape[]
  window: Window
  eventListeners: Record<string, EventListener[]>
  attached: boolean = false
  recordingState: RecordingState
  frameLocation: string
  inputTypes: any[]
  commandQueue: Promise<void> = Promise.resolve()
  private _pendingAlerts: Array<PendingAlert> = [];
  private _dialogInterceptionSetUp = false;
  private _assertCommitListenerSetUp = false;
  private _suppressHistoryForNextRecords = false;
  private _alertHeartbeatTimer: ReturnType<typeof setInterval> | null = null;
  pendingClickAt: number = 0;

  addRecorderTracingAttribute() {
    this.window.document.body?.setAttribute('data-side-attach-once-loaded', '')
  }

  record(
    event: Event | KeyboardEvent | MouseEvent | MutationRecord[] | undefined,
    command: string,
    target: string | [string, string][],
    value: string | [string, string][],
    insertBeforeLastCommand: boolean = false,
    actualFrameLocation?: string,
    parentId?: string,
    id?: string,
    attributes?: Attribute[],
    locatorFile?: string,
    elementScreenshotBase64?: string,
    url?: string
  ) {
    console.log(`recorder.ts record function called ${command}`)
    if (
      Array.isArray(target) &&
      !target.some(
        (entry) =>
          Array.isArray(entry) &&
          entry.length > 0 &&
          entry[0] &&
          entry[0] !== 'readableName'
      )
    ) {
      return
    }

    let newCommand: RecordNewCommandInput = {
      command,
      target,
      value,
      parentId,
      id,
      attributes: attributes || [],
      insertBeforeLastCommand,
      frameLocation: actualFrameLocation || this.frameLocation,
      winHandleId: this.winHandleId,
      locatorFile: locatorFile,
      elementScreenshotBase64: elementScreenshotBase64,
      url: url,
      ...(this._suppressHistoryForNextRecords ? { suppressHistory: true } : {}),
    }
    const plugins = this.plugins
    for (let i = 0, ii = plugins.length; i !== ii; i++) {
      const plugin = plugins[i]
      if (!plugin.hooks.onCommandRecorded) continue
      const result = plugin.hooks.onCommandRecorded(newCommand, event)
      if (!result) continue
      switch (result.action) {
        case 'drop':
          return
        case 'update':
          newCommand = result.command
      }
    }
    this.commandQueue = this.commandQueue
      .then(async () => {
        await window.sideAPI.recorder.recordNewCommand(newCommand)
      })
      .catch((error) => {
        console.error('Failed to record command', newCommand.command, error)
      })
  }

  setWindowHandle(event: ExpandedMessageEvent) {
    if (
      event.data &&
      event.data.direction === 'from-page-script' &&
      event.data.action === 'set-handle'
    ) {
      window.sideAPI.recorder
        .setWindowHandle(event.data.args.sessionId, event.data.args.handle)
        .then(() => {
          const source = event.source as Window
          source.postMessage(
            {
              id: event.data.id,
              direction: 'from-content-script',
            },
            '*'
          )
        })
    }
  }

  /**
   * @param {string} eventKey
   */
  parseEventKey(eventKey: string) {
    if (eventKey.match(/^C_/)) {
      return { eventName: eventKey.substring(2), capture: true }
    } else {
      return { eventName: eventKey, capture: false }
    }
  }

  attach() {
    if (!this.attached) {
      // @ts-expect-error
      this.window.addEventListener('message', this.setWindowHandle)
      this.window.sideAPI.recorder.onFrameRecalculate.addListener(
        this.getFrameLocation
      )
      this.window.sideAPI.recorder.onRecordingStarted.addListener(resetFrameEntry)
      this.window.sideAPI.recorder.onLocatorOrderChanged.addListener(
        LocatorBuilders.setPreferredOrder
      )
      if (this.window !== this.window.top) {
        this.window.addEventListener('blur', resetFrameEntry)
      }
      for (let eventKey in this.eventHandlers) {
        const eventInfo = this.parseEventKey(eventKey)
        const eventName = eventInfo.eventName
        const capture = eventInfo.capture

        this.eventListeners[eventKey] = []
        const handlers = this.eventHandlers[eventKey]
        for (let i = 0; i < handlers.length; i++) {
          this.window.document.addEventListener(
            eventName,
            handlers[i].bind(this),
            capture
          )
          this.eventListeners[eventKey].push(handlers[i])
        }
      }
      for (let observerName in this.mutationObservers) {
        const observer = this.mutationObservers[observerName]
        observer.observe(window.document.body, observer.config)
      }
      this.attached = true
      this.recordingState = {
        typeTarget: null,
        typeLock: 0,
        focusTarget: null,
        focusValue: null,
        tempValue: null,
        preventType: false,
        preventClickTwice: false,
        preventClick: false,
        enterTarget: null,
        enterValue: null,
        tabCheck: null,
        lastFiles: null,
      }
      attach(this.record.bind(this))
      recordShortcuts.attach(this)
    }
  }

  detach() {
    // @ts-expect-error
    this.window.removeEventListener('message', this.setWindowHandle)
    this.window.sideAPI.recorder.onFrameRecalculate.removeListener(
      this.getFrameLocation
    )
    this.window.sideAPI.recorder.onRecordingStarted.removeListener(resetFrameEntry)
    this.window.sideAPI.recorder.onLocatorOrderChanged.removeListener(
      LocatorBuilders.setPreferredOrder
    )
    if (this.window !== this.window.top) {
      this.window.removeEventListener('blur', resetFrameEntry)
    }
    for (let eventKey in this.eventListeners) {
      const eventInfo = this.parseEventKey(eventKey)
      const eventName = eventInfo.eventName
      const capture = eventInfo.capture
      for (let i = 0; i < this.eventListeners[eventKey].length; i++) {
        this.window.document.removeEventListener(
          eventName,
          this.eventListeners[eventKey][i],
          capture
        )
      }
    }
    for (let observerName in this.mutationObservers) {
      const observer = this.mutationObservers[observerName]
      observer.disconnect()
    }
    this.eventListeners = {}
    this.attached = false
    detach()
    recordShortcuts.detach()
  }

  // set frame id
  async getFrameLocation() {
    this.frameLocation = await window.sideAPI.recorder.getFrameLocation()
  }

  eventHandlers: Record<string, EventHandler[]> = {}
  mutationObservers: Record<string, ExpandedMutationObserver> = {}
  addEventHandler(
    handlerName: string,
    eventName: string,
    handler: EventHandler,
    capture = false
  ) {
    handler.handlerName = handlerName
    let key = capture ? 'C_' + eventName : eventName
    if (!this.eventHandlers[key]) {
      this.eventHandlers[key] = []
    }
    this.eventHandlers[key].push(handler)
  }

  addMutationObserver(
    observerName: string,
    callback: MutationCallback,
    config: any
  ) {
    const observer = new MutationObserver(
      callback.bind(this)
    ) as ExpandedMutationObserver
    observer.observerName = observerName
    observer.config = config
    this.mutationObservers[observerName] = observer
  }

  setupDialogInterception() {
    if (this._dialogInterceptionSetUp) {
      return;
    }
    this._dialogInterceptionSetUp = true;
    this.injectAlertScript()
    this.addAlertActionListener()
    this.addConfirmActionListener()
  }

  private injectAlertScript() {
    const injectionCode = getAlertInjectionScript();
    const script = document.createElement('script');
    script.textContent = injectionCode;
    (document.head || document.documentElement).appendChild(script);
    script.remove();
  }

  private _scheduleAlertDrain() {
    if (this.pendingClickAt === 0) {
      setTimeout(() => this.drainPendingAlerts(), 0);
    } else {
      if (this._alertHeartbeatTimer === null) {
        this._alertHeartbeatTimer = setInterval(() => {
          if (this._pendingAlerts.length === 0) {
            clearInterval(this._alertHeartbeatTimer!);
            this._alertHeartbeatTimer = null;
            return;
          }
          if (this.pendingClickAt === 0) {
            clearInterval(this._alertHeartbeatTimer!);
            this._alertHeartbeatTimer = null;
            this.drainPendingAlerts();
          }
        }, 100);
      }
    }
  }

  private addAlertActionListener() {
    window.addEventListener('RECORD_ALERT_EVENT', ((e: CustomEvent) => {
      const { message } = e.detail;
      this._pendingAlerts.push({ type: 'alert', message, action: 'accept' });
      // Let the assert flow know an alert is available to assert on.
      ipcRenderer.send('assert:alert-seen', message ?? '');
      this._scheduleAlertDrain();
    }) as EventListener);
  }

  private addConfirmActionListener() {
    window.addEventListener('RECORD_CONFIRM_EVENT', ((e: CustomEvent) => {
      const { message, result } = e.detail;
      this._pendingAlerts.push({
        type: 'alert',
        message,
        action: result ? 'accept' : 'dismiss',
      });
      ipcRenderer.send('assert:alert-seen', message ?? '');
      this._scheduleAlertDrain();
    }) as EventListener);
  }

  drainPendingAlerts() {
    while (this._pendingAlerts.length > 0) {
      const alert = this._pendingAlerts.shift()!;
      this.record(
        undefined,
        'webAlert',
        '',
        alert.message ?? '',
        false,
        undefined,
        undefined,
        randomUUID(),
        [
          { name: 'type', value: alert.type },
          { name: 'action', value: alert.action },
        ]
      );
    }
  }

  public get pendingAlerts(): Array<PendingAlert> {
    return this._pendingAlerts
  }

  // Registered once, in the top frame only, so a saved assert is committed
  // exactly once regardless of how many frames/recording cycles exist.
  private setupAssertCommitListener() {
    if (this.window !== this.window.top) return
    if (this._assertCommitListenerSetUp) return
    this._assertCommitListenerSetUp = true
    ipcRenderer.on('assert:commit', (_event, payload: AssertCommitPayload) => {
      this.commitAssert(payload)
    })
  }

  // Records the parent `assert` command, the matching subtype command, and (for
  // attribute/title/alert) a nested `content`/`text` grandchild that carries the
  // asserted value. Mirrors the original assert→present flow (see record-handlers.ts).
  commitAssert(payload: AssertCommitPayload) {
    this._suppressHistoryForNextRecords = true
    try {
      const id = randomUUID()
      this.record(undefined, 'assert', '', '', false, payload.frameLocation, undefined, id)

      const childId = randomUUID()
      const isLocatorType =
        payload.type === 'present' ||
        payload.type === 'checked' ||
        payload.type === 'attribute'

      if (isLocatorType) {
        this.record(
          undefined,
          payload.type,
          payload.locators,
          '',
          false,
          payload.frameLocation,
          id,
          childId,
          payload.attributes,
          payload.locatorFile,
          undefined,
          payload.url
        )
      } else {
        this.record(
          undefined,
          payload.type,
          '',
          '',
          false,
          payload.frameLocation,
          id,
          childId,
          payload.attributes
        )
      }

      // Nested <content>/<text> element holding the asserted value.
      if (payload.child) {
        this.record(
          undefined,
          payload.child.command,
          '',
          payload.child.value,
          false,
          payload.frameLocation,
          childId,
          randomUUID()
        )
      }
    } finally {
      this._suppressHistoryForNextRecords = false
    }
  }

  static inputTypes: string[] = [
    'text',
    'password',
    'file',
    'datetime',
    'datetime-local',
    'date',
    'month',
    'time',
    'week',
    'number',
    'range',
    'email',
    'url',
    'search',
    'tel',
    'color',
  ]
}