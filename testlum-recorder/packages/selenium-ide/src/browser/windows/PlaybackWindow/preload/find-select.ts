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

import { EventListenerParams, LocatorFields } from '@seleniumhq/side-api'
import scrollIntoViewIfNeeded from 'scroll-into-view-if-needed'
import { singleton as locatorBuilders } from './locator-builders'
import TargetSelector from './target-selector'
import HighlightProcessor from 'browser/windows/PlaybackWindow/preload/highlight-processor'
import { ipcRenderer } from 'electron'

const init = () => {
  window.addEventListener('message', processMessage)
  window.addEventListener('message', processFrameSwitchRequest)
  window.addEventListener('message', processHighlightControlMessage)
  window.sideAPI.recorder.onRequestSelectElement.addListener(
    processSelectionCommand
  )
  window.sideAPI.recorder.onHighlightElement.addListener(
    processHighlightCommand
  )
  window.sideAPI.recorder.onRequestElementAt.addListener(
    processElementAtCommand
  )
  window.sideAPI.recorder.onRequestHighlightMode.addListener(
    processHighlightMode
  )
  checkAndRestoreHighlightMode()
  checkAndRestoreSelectionMode()

  window.addEventListener('beforeunload', () => {
    try {
      window.sideAPI.recorder.onRequestSelectElement.removeListener(
        processSelectionCommand
      )
      window.sideAPI.recorder.onHighlightElement.removeListener(
        processHighlightCommand
      )
      window.sideAPI.recorder.onRequestElementAt.removeListener(
        processElementAtCommand
      )
      window.sideAPI.recorder.onRequestHighlightMode.removeListener(
        processHighlightMode
      )
      window.removeEventListener('message', processFrameSwitchRequest)
      window.removeEventListener('message', processHighlightControlMessage)
      ipcRenderer.removeListener(
        'highlight-mode-status-updated',
        processHighlightModeStatus
      )
      stopHighlightMode()
    } catch (e) {
      // ignore
    }
  })
}

type RequestSelectElementHandlerParams = EventListenerParams<
  typeof window.sideAPI.recorder.onRequestSelectElement
>

type RequestEnableHighlightModeHandlerParams = EventListenerParams<
  typeof window.sideAPI.recorder.onRequestHighlightMode
>

function processHighlightMode(
  selecting: RequestEnableHighlightModeHandlerParams[0],
  forCovered: RequestEnableHighlightModeHandlerParams[1],
): void {
  applyHighlightMode(selecting, forCovered)
  if (window.top === window.self) {
    ipcRenderer.send(
      'set-is-highlighting-mode-enabled',
      selecting,
      selecting ? forCovered : false
    )
  }
  broadcastHighlightControl(selecting, forCovered)
}

function processSelectionCommand(
  selecting: RequestSelectElementHandlerParams[0],
  field: RequestSelectElementHandlerParams[1]
): void {
  if (selecting) {
    startSelection(field)
  } else {
    cleanSelection()
  }
}

function processElementAtCommand(
  x: number,
  y: number
): [string, string][] | void {
  const element = document.elementFromPoint(x, y)
  if (element) {
    const target = locatorBuilders.buildAll(element as HTMLElement)
    return target
  }
}

let targetSelector: TargetSelector | null = null

export function isSelectingElement(): boolean {
  return targetSelector !== null
}

function startSelection(field: LocatorFields) {
  targetSelector = new TargetSelector(function (element, win) {
    if (element && win) {
      const target = locatorBuilders.buildAll(element)
      if (target != null && Array.isArray(target)) {
        window.sideAPI.recorder.selectElement(field, target)
      }
    }
    targetSelector = null
  })
}

function cleanSelection() {
  if (targetSelector) {
    targetSelector.cleanup()
    targetSelector = null
  }
}

let highlightProcessor: HighlightProcessor | null = null
let highlightMode: boolean | null = null

const HIGHLIGHT_CONTROL_MESSAGE = '__recorder:highlight-control'

function applyHighlightMode(enabled: boolean, forCovered: boolean) {
  if (!enabled) {
    stopHighlightMode()
    return
  }
  if (highlightProcessor && highlightMode === forCovered) {
    return
  }
  startHighlightMode(forCovered)
}

function startHighlightMode(forCovered: boolean) {
  if (highlightProcessor) {
    highlightProcessor.cleanup()
  }
  highlightMode = forCovered
  highlightProcessor = new HighlightProcessor(forCovered)
}

function stopHighlightMode() {
  highlightMode = null
  if (highlightProcessor) {
    highlightProcessor.cleanup()
    highlightProcessor = null
  }
}

function broadcastHighlightControl(enabled: boolean, forCovered: boolean) {
  const frames = window.frames
  for (let i = 0; i < frames.length; i++) {
    try {
      frames[i].postMessage(
        { type: HIGHLIGHT_CONTROL_MESSAGE, enabled, forCovered },
        '*'
      )
    } catch {
      // ignore frames we cannot post to
    }
  }
}

function processHighlightControlMessage(event: MessageEvent) {
  const data = event.data
  if (!data || data.type !== HIGHLIGHT_CONTROL_MESSAGE) {
    return
  }
  applyHighlightMode(data.enabled, data.forCovered)
  broadcastHighlightControl(data.enabled, data.forCovered)
}

async function checkAndRestoreSelectionMode() {
  let state: {
    isAssertionModeEnabled: boolean
    isCapturingElementScreenshotModeEnabled: boolean
  }
  try {
    state = await ipcRenderer.invoke('read-selection-mode-state')
  } catch {
    return
  }

  if (
    (state?.isAssertionModeEnabled ||
      state?.isCapturingElementScreenshotModeEnabled) &&
    targetSelector === null
  ) {
    startSelection('target')
  }
}

function processHighlightModeStatus(
  _event: unknown,
  isHighlightingModeEnabled: boolean,
  shouldCoveredElementsBeHighlighted: boolean
) {
  applyHighlightMode(
    Boolean(isHighlightingModeEnabled),
    Boolean(shouldCoveredElementsBeHighlighted)
  )
}

function checkAndRestoreHighlightMode() {
  ipcRenderer.on('highlight-mode-status-updated', processHighlightModeStatus)
  ipcRenderer.send('get-is-highlighting-mode-enabled')
}

function processMessage(event: MessageEvent<any>) {
  if (
    event.data?.direction === 'from-page-script' &&
    event.data.action === 'find'
  ) {
    const element = window.document.querySelector(event.data.query)
    highlight(element).then(() => {
      ;(event.source as Window).postMessage(
        {
          id: event.data.id,
          direction: 'from-content-script',
        },
        {
          targetOrigin: '*',
        }
      )
    })
  }
}

async function processFrameSwitchRequest(messageEvent: MessageEvent) {
  const messageData = messageEvent.data;

  if (!messageData || messageData.type !== '__recorder:need-frame-locators') {
    return;
  }

  const targetFrameElement = findTargetFrameElement(messageEvent);
  if (!targetFrameElement) {
    return;
  }

  let locatorTargets: [string, string][];
  try {
    locatorTargets = locatorBuilders.buildAllForFrame(targetFrameElement as any);
  } catch (error) {
    return;
  }

  if (!locatorTargets || !locatorTargets.length) {
    return;
  }


  const frameLocationPath = calculateFrameLocationPath(targetFrameElement);
  const locatorFileName = generateLocatorFileNameFromUrl(targetFrameElement);
  await sendSwitchFrameCommand(messageData, locatorTargets, frameLocationPath, locatorFileName);
}

function findTargetFrameElement(messageEvent: MessageEvent): HTMLIFrameElement | HTMLFrameElement | undefined {
  const messageData = messageEvent.data;
  const allFrameElements = Array.from(
    document.querySelectorAll('iframe,frame')
  ) as (HTMLIFrameElement | HTMLFrameElement)[];

  let foundFrame = allFrameElements.find(frameElement => {
    try {
      return (frameElement as any).contentWindow === messageEvent.source;
    } catch {
      return false;
    }
  });

  if (foundFrame) return foundFrame;

  if (typeof messageData.href === 'string') {
    const hintPathDetails = getSameOriginPathDetails(messageData.href);

    if (hintPathDetails) {
      const exactMatches = allFrameElements.filter(frameElement => {
        const srcAttribute = frameElement.getAttribute('src') || '';
        const srcPathDetails = getSameOriginPathDetails(srcAttribute);
        return (
          srcPathDetails &&
          srcPathDetails.origin === hintPathDetails.origin &&
          srcPathDetails.path === hintPathDetails.path
        );
      });

      if (exactMatches.length === 1) {
        foundFrame = exactMatches[0];
      } else if (exactMatches.length > 1) {
        foundFrame = exactMatches.find(frameElement => {
            try {
              return (frameElement as any).contentWindow === messageEvent.source
            } catch {
              return false
            }
          }) ?? exactMatches[0];
      }

      if (!foundFrame) {
        const containsMatches = allFrameElements.filter(frameElement =>
          (frameElement.getAttribute('src') || '').includes(hintPathDetails.path)
        );
        if (containsMatches.length === 1) {
          foundFrame = containsMatches[0];
        } else if (containsMatches.length > 1) {
          foundFrame = containsMatches.find(frameElement => {
              try {
                return (frameElement as any).contentWindow === messageEvent.source
              } catch {
                return false
              }
            }) ?? containsMatches[0];
        }
      }
    }
  }

  if (foundFrame) return foundFrame;

  if (messageData.name) {
    foundFrame = allFrameElements.find(
      frameElement => frameElement.getAttribute('name') === messageData.name
    );
  }

  if (foundFrame) return foundFrame;

  if (document.activeElement instanceof HTMLIFrameElement || (document.activeElement as any) instanceof HTMLFrameElement) {
    return document.activeElement as any;
  }

  return undefined;
}

function getSameOriginPathDetails(urlString: string): { origin: string; path: string } | null {
  try {
    const urlObject = new URL(urlString, window.location.href);
    return { origin: urlObject.origin, path: urlObject.pathname };
  } catch {
    return null;
  }
}

function calculateFrameLocationPath(frameElement: HTMLIFrameElement | HTMLFrameElement): string {
  try {
    const ownParts: number[] = [];
    let current: Window = window;
    while (current !== window.top) {
      const parentFrames = Array.from((current.parent as Window).frames);
      const idx = parentFrames.findIndex(f => {
        try {
          return f === current
        } catch {
          return false
        }
      });
      if (idx < 0) {
        break;
      }
      ownParts.unshift(idx);
      current = current.parent as Window;
    }

    const childIndex = Array.from(window.frames).findIndex(windowFrame => {
      try {
        return windowFrame === (frameElement as any).contentWindow;
      } catch {
        return false;
      }
    });
    if (childIndex < 0)  {
      return 'root';
    }
    return ['root', ...ownParts, childIndex].join('/');
  } catch {
    return 'root';
  }
}

function generateLocatorFileNameFromUrl(frameElement: HTMLIFrameElement | HTMLFrameElement): string {
  try {
    const rawSrc = frameElement.getAttribute('src') ?? '';
    const resolvedUrl = rawSrc ? new URL(rawSrc, window.location.href).href : window.location.href;
    const currentUrl = new URL(resolvedUrl);
    const urlPathParts = currentUrl.pathname
      .replace(/^\/|\/$/g, '')
      .split('/')
      .filter(Boolean);

    const componentName = (urlPathParts.pop() || 'home')
      .replace(/\.[^/.]+$/, '') // remove extension
      .split(/[-_ ]+/)
      .map((part, index) =>
        index ? part[0].toUpperCase() + part.slice(1) : part[0].toLowerCase() + part.slice(1)
      )
      .join('');

    return `${componentName || 'homePage'}.xml`;
  } catch {
    return 'default.xml';
  }
}

async function sendSwitchFrameCommand(
  messageData: any,
  locatorTargets: [string, string][],
  frameLocationPath: string,
  locatorFileName: string
) {
  const recorderApi = (window as any).sideAPI?.recorder;
  if (!recorderApi?.recordNewCommand) return;

  const correlationId =
    (typeof messageData.correlationId === 'string' && messageData.correlationId) ||
    (crypto?.randomUUID?.() ?? String(Date.now()));

  const commandPayload = {
    command: 'switchToFrame',
    id: correlationId,
    target: locatorTargets,
    value: '',
    frameLocation: frameLocationPath,
    locatorFile: locatorFileName,
  };

  try {
    await recorderApi.recordNewCommand(commandPayload);
  } catch (error) { }
}

async function processHighlightCommand(locator: string): Promise<void> {
  const element = await locatorBuilders.findElement(locator)
  await highlight(element)
}

function highlight(element: HTMLElement): Promise<void> {
  return new Promise((res) => {
    const highlightElement = document.createElement('div')
    highlightElement.id = 'selenium-highlight'
    document.body.appendChild(highlightElement)
    const bodyRects = document.documentElement.getBoundingClientRect()
    const elementRects = element.getBoundingClientRect()
    highlightElement.style.left = `${elementRects.left - bodyRects.left}px`
    highlightElement.style.top = `${elementRects.top - bodyRects.top}px`
    highlightElement.style.width = `${elementRects.width}px`
    highlightElement.style.height = `${elementRects.height}px`
    highlightElement.style.position = 'absolute'
    highlightElement.style.zIndex = '100'
    highlightElement.style.display = 'block'
    highlightElement.style.pointerEvents = 'none'
    highlightElement.style.outline = '2px solid #a7f'
    highlightElement.style.opacity = '1'
    highlightElement.style.transition = 'opacity 3s'
    scrollIntoViewIfNeeded(highlightElement, { block: 'center' })
    setTimeout(() => {
      highlightElement.style.opacity = '0'
    }, 500)
    setTimeout(() => {
      document.body.removeChild(highlightElement)
      res()
    }, 3500)
  })
}

export default init
