/* eslint no-unused-vars: off, no-useless-escape: off */

import { dragHandlers, wasDragRecordedThisGesture } from './drag-recorder'
import {
  captureDeselectContext,
  currentSelectSnapshot,
  dropdownHandlers,
  handleDropdownClick,
  isProxySelectInteractionActive,
  tryArmProxySelect,
} from './dropdown-recorder'
import { isSelectingElement } from './find-select'
import { singleton as locatorBuilders } from './locator-builders'
import type Recorder from './recorder'
import {
  getBaseUrlWithPath,
  getDeepEventTarget,
  urlToLocatorFileName,
} from './recorder-utils'
import { isTest } from './utils'
import { randomUUID } from 'crypto'
import { ipcRenderer } from 'electron'
import { toPng } from 'html-to-image'

export const handlers: Parameters<Recorder['addEventHandler']>[] = []
export const observers: Parameters<Recorder['addMutationObserver']>[] = []
let hasRecordedFrameEntry = false

// Pressing Space with no input focused records a `hotKey -> space`, but the
// browser also scrolls the page (Space = page-down), which would otherwise be
// recorded as a separate `scroll` command. Arming this window when the space
// hotKey is recorded suppresses that one follow-up scroll. The window must
// outlast the scroll debounce (SCROLL_DEBOUNCE_TIME) plus the browser's scroll
// animation.
let suppressScrollUntil = 0
const SCROLL_SUPPRESS_WINDOW_MS = 2500

export function resetFrameEntry() {
  hasRecordedFrameEntry = false
}

const buildLocatorsSafely = (el: HTMLElement): [string, string][] => {
  try {
    return locatorBuilders.buildAll(el)
  } catch (e) {
    console.error('Failed to build locators for element', e)
    return []
  }
}

function eventIsTrusted(event: Event) {
  return isTest ? true : event.isTrusted
}

export function captureElementScreenshotAndGetBase64(
  element: HTMLElement,
): Promise<string> {
  const style = window.getComputedStyle(element);
  const rect = element.getBoundingClientRect();
  const elementWidth  = Math.round(rect.width);
  const elementHeight = Math.round(rect.height);

  const options: any = {
    pixelRatio: 1,
    width: elementWidth,
    height: elementHeight,
  };

  const bg = style.backgroundColor;
  options.backgroundColor =
    bg && bg !== 'rgba(0, 0, 0, 0)' && bg !== 'transparent'
      ? bg
      : '#ffffff';

  return toPng(element, options)
    .then((dataUrl) => dataUrl.replace(/^data:image\/png;base64,/, ''))
    .catch((error) => {
      console.error('Error converting HTML to image:', error);
      return '';
    });
}

function processAlertAfterClickIfNeeded(recorder: Recorder) {
  recorder.drainPendingAlerts()
}

handlers.push([
  'fileInputChange',
  'change',
  function(this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLInputElement>(event, {
      stopIfClosedShadow: true,
    });
    if (!target) return;
    if (target.tagName.toLowerCase() === 'input' && target.type === 'file') {
      const files = target.files
      if (!files || files.length === 0) return

      const fileNames = Array.from(files).map(f => f.name).join(', ')

      if (this.recordingState.lastFiles !== fileNames) {
        this.recordingState.lastFiles = fileNames
        this.record(
          event,
          'input',
          locatorBuilders.buildAll(target),
          `file:${fileNames}`,
          false,
          undefined,
          undefined,
          randomUUID(), undefined,
          urlToLocatorFileName(window.location.href),
          undefined,
          getBaseUrlWithPath(window.location.href)
        )
      }
    }
  },
  true
])

handlers.push([
  'fileInputInput',
  'input',
  function(this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLInputElement>(event, {
      stopIfClosedShadow: true,
    });
    if (!target) return;
    if (target.tagName.toLowerCase() === 'input' && target.type === 'file') {
      const files = target.files
      if (!files || files.length === 0) return

      const fileNames = Array.from(files).map(f => f.name).join(', ')

      if (this.recordingState.lastFiles !== fileNames) {
        this.recordingState.lastFiles = fileNames
        this.record(
          event,
          'input',
          locatorBuilders.buildAll(target),
          `file:${fileNames}`,
          false,
          undefined,
          undefined,
          randomUUID(),
          undefined,
          urlToLocatorFileName(window.location.href),
          undefined,
          getBaseUrlWithPath(window.location.href)
        )
      }
    }
  },
  true
])

handlers.push([
  'fileInputFocus',
  'focus',
  function(this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLInputElement>(event, {
      stopIfClosedShadow: true,
    });
    if (!target) return;
    if (target.tagName.toLowerCase() === 'input' && target.type === 'file') {
      this.recordingState.lastFiles = null
    }
  },
  true
])

handlers.push([
  'type',
  'change',
  function(this: Recorder, event) {
    if (assertFlowSuppressed){
      return
    }
    const target = (getFieldFromEvent(event) as HTMLInputElement) || (event.target as HTMLInputElement)
    if (this.recordingState.preventType === undefined) {
      this.recordingState.preventType = false
    }
    if (this.recordingState.typeLock === undefined) {
      this.recordingState.typeLock = 0
    }

    const conditionResult = target.tagName && !this.recordingState.preventType && this.recordingState.typeLock == 0;
    if (conditionResult) {
      this.recordingState.typeLock = 1
      let tagName = target.tagName.toLowerCase()
      let type = target.type
      if ('input' == tagName && this.inputTypes.indexOf(type) >= 0) {
        if (target.value.length > 0) {
          if (target.type !== 'file') {
            this.record(
              event,
              'input',
              locatorBuilders.buildAll(target),
              target.value,
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
          }

          if (this.recordingState.enterTarget != null) {
            let tempTarget = target.parentElement as HTMLElement
            let formChk = tempTarget.tagName.toLowerCase()
            while (formChk != 'form' && formChk != 'body') {
              tempTarget = tempTarget.parentElement as HTMLElement
              formChk = tempTarget.tagName.toLowerCase()
            }
            this.recordingState.enterTarget = null
          }
        } else {
          if (target.type !== 'file' && this.recordingState.focusValue) {
            this.record(
              event,
              'clear',
              locatorBuilders.buildAll(target),
              '',
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
          }
        }
      } else if ('textarea' == tagName) {
        if (target.type !== 'file') {
          if (target.value.length > 0) {
            this.record(
              event,
              'input',
              locatorBuilders.buildAll(target),
              target.value,
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
          } else if (this.recordingState.focusValue) {
            this.record(
              event,
              'clear',
              locatorBuilders.buildAll(target),
              '',
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
          }
        }
      }
    }
    this.recordingState.typeLock = 0
    processAlertAfterClickIfNeeded(this)
  },
  true,
])

function getFieldFromEvent(event: Event): HTMLInputElement | HTMLTextAreaElement | null {
  const eventPath = (event as any).composedPath?.() as EventTarget[] | undefined;

  if (eventPath && eventPath.length) {
    for (const targetOrAncestor of eventPath) {
      if (targetOrAncestor instanceof HTMLInputElement || targetOrAncestor instanceof HTMLTextAreaElement) {
        return targetOrAncestor;
      }
      if (targetOrAncestor instanceof HTMLElement) {
        const nearestField = targetOrAncestor.closest('input,textarea');
        if (nearestField && (nearestField instanceof HTMLInputElement || nearestField instanceof HTMLTextAreaElement)) {
          return nearestField;
        }
      }
    }
  }

  const originalTarget = event.target as HTMLElement | null;
  const fallbackField = originalTarget?.closest?.('input,textarea') as HTMLInputElement | HTMLTextAreaElement | null;
  return fallbackField ?? null;
}

handlers.push([
  'type',
  'input',
  function (this: Recorder, event) {
    const field = getFieldFromEvent(event);
    this.recordingState.typeTarget = (field as unknown as HTMLElement) || null;
  },
  true,
])

handlers.push([
  'trackFocusValue',
  'focus',
  function (this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLInputElement>(event, {
      stopIfClosedShadow: true,
    });
    if (!target) {
      return;
    }
    const tag = target.tagName?.toLowerCase();
    const isField =
      (tag === 'input' && this.inputTypes.indexOf(target.type) >= 0) ||
      tag === 'textarea';
    if (!isField) {
      return
    }
    this.recordingState.focusTarget = target;
    this.recordingState.focusValue = target.value || '';
    this.recordingState.tempValue = this.recordingState.focusValue;
    this.recordingState.preventType = false;
  },
  true,
])

handlers.push([
  'trackFocusValue',
  'blur',
  function (this: Recorder) {
    this.recordingState.focusTarget = null;
    this.recordingState.focusValue = null;
    this.recordingState.tempValue = null;
  },
  true,
])

const isAssertionModeEnabled = () => {
  return new Promise((resolve) => {
    ipcRenderer.once('assertion-mode-status-updated', (_event, value) => {
      resolve(value)
    })
    ipcRenderer.send('get-is-assertion-mode-enabled')
  })
}

let assertFlowSuppressed = false
ipcRenderer.on('assert-flow-suppressed', (_event, value: boolean) => {
  assertFlowSuppressed = Boolean(value)
})
ipcRenderer.send('get-assert-flow-suppressed')

const getAssertFlowType = (): Promise<string | null> => {
  return new Promise((resolve) => {
    ipcRenderer.once(
      'assert-flow-type-updated',
      (_event, value: string | null) => {
        resolve(value || null)
      }
    )
    ipcRenderer.send('get-assert-flow-type')
  })
}

const isCheckableElement = (el: Element | null): boolean => {
  if (!el || el.nodeType !== 1) return false
  const tag = el.tagName.toLowerCase()
  if (tag === 'option') return true
  if (tag === 'input') {
    const type = (el.getAttribute('type') || '').toLowerCase()
    return type === 'checkbox' || type === 'radio'
  }
  return false
}

const DROPDOWN_OPTION_ROLES = ['option', 'menuitemcheckbox', 'menuitemradio']
const DROPDOWN_CONTAINER_SELECTOR =
  '[role="listbox"], [role="menu"], ng-select, mat-select, [role="combobox"]'

const isPlainToggleControl = (el: Element | null): boolean => {
  if (!el || el.nodeType !== 1) return false
  if (el.tagName.toLowerCase() !== 'input') return false
  const type = (el.getAttribute('type') || '').toLowerCase()
  if (type !== 'checkbox' && type !== 'radio') return false
  const role = el.getAttribute('role')
  if (role && DROPDOWN_OPTION_ROLES.includes(role)) return false
  if (el.closest(DROPDOWN_CONTAINER_SELECTOR)) return false
  return true
}

const isCapturingElementScreenshotModeEnabled = () => {
  return new Promise((resolve) => {
    ipcRenderer.once('capturing-element-screenshot-mode-status-updated', (_event, value) => {
      resolve(value)
    })
    ipcRenderer.send('get-is-capturing-element-screenshot-mode-enabled')
  })
}

let capturingElementScreenshotMode = false
ipcRenderer.on(
  'capturing-element-screenshot-mode-status-updated',
  (_event, value: boolean) => {
    capturingElementScreenshotMode = Boolean(value)
  }
)
ipcRenderer.send('get-is-capturing-element-screenshot-mode-enabled')

// © Jie-Lin You, SideeX Team
let lastClickTime = 0;
const clickDelay = 500;

handlers.push([
  'clickAt',
  'click',
  async function (this: Recorder, _event) {
    const event = _event as MouseEvent;
    const { target } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    });

    if (!target) return;

    if (assertFlowSuppressed) return;

    if (wasDragRecordedThisGesture()) return

    if (event.button === 0 && !this.recordingState.preventClick && eventIsTrusted(event)) {
      const currentTime = Date.now();

      if (currentTime - lastClickTime < clickDelay) {
        return;
      }

      const preClickSelectSignatures = currentSelectSnapshot()

      const plainToggleClick = isPlainToggleControl(target)

      captureDeselectContext(event.target as HTMLElement)

      if (
        !plainToggleClick &&
        !isSelectingElement() &&
        !capturingElementScreenshotMode &&
        tryArmProxySelect(event.target as HTMLElement, currentTime)
      ) {
        lastClickTime = currentTime
        return
      }

      const rawTarget = event.target as HTMLElement;
      const eventPath: EventTarget[] = (event as any).composedPath?.() ?? [];

      const actionable =
        (eventPath.find((node: any) =>
          node instanceof HTMLElement && node.matches?.('a,button,input,[role=button]')
        ) as HTMLElement) ||
        (rawTarget.closest('a,button,input,[role=button]') as HTMLElement) ||
        rawTarget;

      const clickedElement = (
        eventPath[0] instanceof Element ? eventPath[0] : rawTarget
      ) as HTMLElement
      const assertTarget = ((clickedElement as unknown as SVGElement)
        .ownerSVGElement ?? clickedElement) as HTMLElement

      const precomputedLocators = buildLocatorsSafely(actionable)

      let cancelled = false;
      this.recordingState.pendingClickCancel = () => { cancelled = true; };
      this.pendingClickAt = Date.now();

      const isAssertEnabled = await isAssertionModeEnabled();
      const isCapturingElementScreenshotEnabled = await isCapturingElementScreenshotModeEnabled()
      const assertFlowType = isAssertEnabled ? await getAssertFlowType() : null

      if (cancelled) {
        this.recordingState.pendingClickCancel = null;
        return;
      }

      const recordNow = () => {
        if (!cancelled && !this.recordingState.preventClickTwice) {
          if (isCapturingElementScreenshotEnabled) {
            ipcRenderer.send('set-is-capturing-element-screenshot-mode-enabled', false)
            const id = randomUUID()
            captureElementScreenshotAndGetBase64(actionable)
              .then((base64Data) => {
                this.record(
                  event,
                  'image',
                  precomputedLocators,
                  '',
                  false, undefined, undefined, id, undefined, undefined,
                  base64Data
                );
                this.record(
                  event,
                  'part',
                  precomputedLocators,
                  '',
                  false,
                  undefined,
                  id,
                  randomUUID(),
                  undefined,
                  urlToLocatorFileName(window.location.href),
                  undefined,
                  getBaseUrlWithPath(window.location.href)
                )
              })
          } else if (isAssertEnabled) {
            if (
              assertFlowType === 'checked' &&
              !isCheckableElement(assertTarget) &&
              !isCheckableElement(actionable) &&
              !isCheckableElement(rawTarget)
            ) {
              ipcRenderer.send('assert:invalid-checked-element')
              return
            }

            const assertLocators =
              assertTarget === actionable
                ? precomputedLocators
                : buildLocatorsSafely(assertTarget)

            if (!assertLocators.length) {
              ipcRenderer.send('no-valid-locators-found')
              return
            }

            ipcRenderer.send('set-is-assertion-mode-enabled', false);

            const elementAttributes: { name: string; value: string }[] = []
            const textContent = (
              assertTarget.innerText ??
              assertTarget.textContent ??
              ''
            ).trim()
            if (textContent) {
              elementAttributes.push({ name: 'innerText', value: textContent })
            }
            if (assertTarget.attributes) {
              for (let i = 0; i < assertTarget.attributes.length; i++) {
                const att = assertTarget.attributes[i]
                elementAttributes.push({ name: att.name, value: att.value })
              }
            }

            ipcRenderer.send('assert:element-selected', {
              locators: assertLocators,
              locatorFile: urlToLocatorFileName(window.location.href),
              url: getBaseUrlWithPath(window.location.href),
              frameLocation: this.frameLocation,
              attributes: elementAttributes,
              textContent,
            })
          } else {
            const targetEl = event.target as HTMLElement

            const dropdownResult = plainToggleClick
              ? 'passthrough'
              : handleDropdownClick.call(
                  this,
                  event,
                  targetEl,
                  preClickSelectSignatures
                )
            if (dropdownResult !== 'passthrough') {
              return
            }

            this.record(
              event,
              'click',
              precomputedLocators,
              '',
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
            this.pendingClickAt = 0;
            processAlertAfterClickIfNeeded(this)
          }
        }
      };
      const recordClickOnce = (() => {
        let hasRecorded = false;
        return () => {
          if (!hasRecorded) {
            hasRecorded = true;
            recordNow();
          }
        };
      })();

      const onBeforeUnloadHandler = () => recordClickOnce();
      const onPageHideHandler = () => recordClickOnce();

      window.addEventListener('beforeunload', onBeforeUnloadHandler, { once: true });
      window.addEventListener('pagehide', onPageHideHandler, { once: true });

      const timer = setTimeout(() => {
        this.recordingState.pendingClickCancel = null;
        recordClickOnce();
        window.removeEventListener('beforeunload', onBeforeUnloadHandler);
        window.removeEventListener('pagehide', onPageHideHandler);
      }, clickDelay);

      this.recordingState.pendingClickCancel = () => {
        cancelled = true;
        clearTimeout(timer);
        this.pendingClickAt = 0;
        window.removeEventListener('beforeunload', onBeforeUnloadHandler);
        window.removeEventListener('pagehide', onPageHideHandler);
      };

      lastClickTime = currentTime;
    }
  },
  true,
]);

handlers.push([
  'doubleClickAt',
  'dblclick',
  function (this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    });

    if (!target) return;

    if (this.recordingState.pendingClickCancel) {
      this.recordingState.pendingClickCancel();
      this.recordingState.pendingClickCancel = null;
    }
    window.sideAPI.recorder.cancelPendingClick();

    this.record(
      event,
      'doubleClick',
      locatorBuilders.buildAll(target),
      '',
      false,
      undefined,
      undefined,
      randomUUID(),
      undefined,
      urlToLocatorFileName(window.location.href),
      undefined,
      getBaseUrlWithPath(window.location.href)
    )

    this.recordingState.preventClickTwice = true;

    setTimeout(() => {
      this.recordingState.preventClickTwice = false;
    }, 700);
  },
  true,
]);

// END

handlers.push([
  'sendKeys',
  'keydown',
  function (this: Recorder, _event) {
    const event = _event as KeyboardEvent
    const { target } = getDeepEventTarget<HTMLInputElement>(event, {
      stopIfClosedShadow: true,
    });
    if (!target) return;

    const isModifierPressed = (event.ctrlKey || event.metaKey) && !event.shiftKey;
    const key = event.key === ' ' ? 'Space' : event.key;

    const recordHotKey = (hotKeyId: string) => {
      this.record(
        event,
        'hotKey',
        '',
        '',
        false,
        undefined,
        undefined,
        hotKeyId
      )
    }

    const recordSubTagOfHotKey = (command: string, hotKeyId: string) => {
      this.record(
        event,
        command,
        '',
        '',
        false,
        undefined,
        hotKeyId,
        randomUUID()
      )
    }

    if (
      ['Space', 'Backspace', 'Enter', 'Escape', 'Tab'].includes(key) ||
      (isModifierPressed && ['c', 'x', 'v', 'a'].includes(key.toLowerCase()))
    ) {
      const tagName = target?.tagName?.toLowerCase();
      console.log(`~~~~~~~ tag name: ${tagName}`);

      switch (key.toLowerCase()) {
        case 'space':
          if (
            tagName !== 'input' &&
            tagName !== 'textarea' &&
            !(target as HTMLElement).isContentEditable
          ) {
            console.log('record space')
            const hotKeyId = randomUUID()
            recordHotKey(hotKeyId)
            recordSubTagOfHotKey('space', hotKeyId)
            suppressScrollUntil = Date.now() + SCROLL_SUPPRESS_WINDOW_MS
          }
          break;
        case 'backspace':
          if (
            tagName !== 'input' &&
            tagName !== 'textarea' &&
            !(target as HTMLElement).isContentEditable
          ) {
            console.log('record backspace')
            const hotKeyId = randomUUID()
            recordHotKey(hotKeyId)
            recordSubTagOfHotKey('backSpace', hotKeyId)
          }
          break;
        case 'enter':
          if (
            tagName !== 'input' &&
            tagName !== 'textarea' &&
            !(target as HTMLElement).isContentEditable
          ) {
            console.log('record enter')
            const hotKeyId = randomUUID()
            recordHotKey(hotKeyId)
            recordSubTagOfHotKey('enter', hotKeyId)
          }
          break;
        case 'escape':
          console.log('record escape')
          const escapeHotKeyId = randomUUID()
          recordHotKey(escapeHotKeyId)
          recordSubTagOfHotKey('escape', escapeHotKeyId)
          break;
        case 'tab':
          console.log('record tab')
          const tabHotKeyId = randomUUID()
          recordHotKey(tabHotKeyId)
          recordSubTagOfHotKey('tab', tabHotKeyId)
          break;
        case 'c':
          if (isModifierPressed) {
            console.log('record copy')
            const copyHotKeyId = randomUUID()
            recordHotKey(copyHotKeyId)
            recordSubTagOfHotKey('copy', copyHotKeyId)
          }
          break;
        case 'x':
          if (isModifierPressed) {
            console.log('record cut')
            const cutTabHotKeyId = randomUUID()
            recordHotKey(cutTabHotKeyId)
            recordSubTagOfHotKey('cut', cutTabHotKeyId)
          }
          break;
        case 'v':
          if (isModifierPressed) {
            console.log('record paste')
            const pasteTabHotKeyId = randomUUID()
            recordHotKey(pasteTabHotKeyId)
            recordSubTagOfHotKey('paste', pasteTabHotKeyId)
          }
          break;
        case 'a':
          if (isModifierPressed) {
            console.log('record highlight')
            const highlightTabHotKeyId = randomUUID()
            recordHotKey(highlightTabHotKeyId)
            recordSubTagOfHotKey('highlight', highlightTabHotKeyId)
          }
          break;
      }
    }

    if (target.tagName) {
      let key = event.keyCode
      let tagName = target.tagName.toLowerCase()
      let type = target.type
      if (tagName == 'input' && this.inputTypes.indexOf(type) >= 0) {
        if (key == 13) {
          this.recordingState.enterTarget = target
          this.recordingState.enterValue = target.value
          let tempTarget = target.parentElement as HTMLElement
          let formChk = tempTarget.tagName.toLowerCase()
          if (
            this.recordingState.tempValue == target.value &&
            this.recordingState.tabCheck == this.recordingState.enterTarget
          ) {
            // this.record(
            //   event,
            //   'sendKeys',
            //   locatorBuilders.buildAll(this.recordingState.enterTarget),
            //   '${KEY_ENTER}'
            // )
            this.recordingState.enterTarget = null
            this.recordingState.preventType = true
          } else if (
            this.recordingState.focusValue == this.recordingState.enterValue
          ) {
            while (formChk != 'form' && formChk != 'body') {
              tempTarget = tempTarget.parentElement as HTMLElement
              formChk = tempTarget.tagName.toLowerCase()
            }
            // this.record(
            //   event,
            //   'sendKeys',
            //   locatorBuilders.buildAll(
            //     this.recordingState.enterTarget as HTMLElement
            //   ),
            //   '${KEY_ENTER}'
            // )
            this.recordingState.enterTarget = null
          }
          const typeTarget = this.recordingState.typeTarget as HTMLInputElement
          if (
            typeTarget &&
            typeTarget.tagName &&
            !this.recordingState.preventType &&
            (this.recordingState.typeLock = 1)
          ) {
            // END
            tagName = typeTarget.tagName.toLowerCase()
            type = typeTarget.type
            if ('input' == tagName && this.inputTypes.indexOf(type) >= 0) {
              if (typeTarget.value.length > 0) {
                if (target.type !== 'file') {
                  this.record(
                    event,
                    'input',
                    locatorBuilders.buildAll(typeTarget),
                    typeTarget.value,
                    false,
                    undefined,
                    undefined,
                    randomUUID(),
                    undefined,
                    urlToLocatorFileName(window.location.href),
                    undefined,
                    getBaseUrlWithPath(window.location.href)
                  )
                }

                // © Chen-Chieh Ping, SideeX Team
                if (this.recordingState.enterTarget != null) {
                  tempTarget = typeTarget.parentElement as HTMLElement
                  formChk = tempTarget.tagName.toLowerCase()
                  while (formChk != 'form' && formChk != 'body') {
                    tempTarget = tempTarget.parentElement as HTMLElement
                    formChk = tempTarget.tagName.toLowerCase()
                  }
                  // this.record(
                  //   event,
                  //   'sendKeys',
                  //   locatorBuilders.buildAll(
                  //     this.recordingState.enterTarget as HTMLElement
                  //   ),
                  //   '${KEY_ENTER}'
                  // )
                  this.recordingState.enterTarget = null
                }
                // END
              } else {
                if (target.type !== 'file' && this.recordingState.focusValue) {
                  this.record(
                    event,
                    'clear',
                    locatorBuilders.buildAll(typeTarget),
                    '',
                    false,
                    undefined,
                    undefined,
                    randomUUID(),
                    undefined,
                    urlToLocatorFileName(window.location.href),
                    undefined,
                    getBaseUrlWithPath(window.location.href)
                  )
                }
              }
            } else if ('textarea' == tagName) {
              if (target.type !== 'file') {
                if (typeTarget.value.length > 0) {
                  this.record(
                    event,
                    'input',
                    locatorBuilders.buildAll(typeTarget),
                    typeTarget.value,
                    false,
                    undefined,
                    undefined,
                    randomUUID(),
                    undefined,
                    urlToLocatorFileName(window.location.href),
                    undefined,
                    getBaseUrlWithPath(window.location.href)
                  )
                } else if (this.recordingState.focusValue) {
                  this.record(
                    event,
                    'clear',
                    locatorBuilders.buildAll(typeTarget),
                    '',
                    false,
                    undefined,
                    undefined,
                    randomUUID(),
                    undefined,
                    urlToLocatorFileName(window.location.href),
                    undefined,
                    getBaseUrlWithPath(window.location.href)
                  )
                }
              }
            }
          }
          this.recordingState.preventClick = true
          setTimeout(() => {
            this.recordingState.preventClick = false
          }, 500)
          setTimeout(() => {
            if (this.recordingState.enterValue != target.value)
              this.recordingState.enterTarget = null
          }, 50)
        }

        let tempbool = false
        if ((key == 38 || key == 40) && target.value != '') {
          if (
            this.recordingState.focusTarget != null &&
            this.recordingState.focusTarget.value !=
              this.recordingState.tempValue
          ) {
            tempbool = true
            this.recordingState.tempValue =
              this.recordingState.focusTarget.value
          }
          if (tempbool) {
            if (target.type !== 'file') {
              this.record(
                event,
                'input',
                locatorBuilders.buildAll(target),
                this.recordingState.tempValue as string,
                false,
                undefined,
                undefined,
                randomUUID(),
                undefined,
                urlToLocatorFileName(window.location.href),
                undefined,
                getBaseUrlWithPath(window.location.href)
              )
            }
          }

          setTimeout(() => {
            this.recordingState.tempValue = (
              this.recordingState.focusTarget as HTMLInputElement
            ).value
          }, 250)

          // if (key == 38)
          //   this.record(
          //     event,
          //     'sendKeys',
          //     locatorBuilders.buildAll(target),
          //     '${KEY_UP}'
          //   )
          // else
          //   this.record(
          //     event,
          //     'sendKeys',
          //     locatorBuilders.buildAll(target),
          //     '${KEY_DOWN}'
          //   )
          this.recordingState.tabCheck = target
        }
        if (key == 9) {
          if (this.recordingState.tabCheck == target) {
            // this.record(
            //   event,
            //   'sendKeys',
            //   locatorBuilders.buildAll(target),
            //   '${KEY_TAB}'
            // )
            this.recordingState.preventType = true
          }
        }
      }
    }
    processAlertAfterClickIfNeeded(this)
  },
  true,
])
// END

handlers.push(...dragHandlers)
handlers.push(...dropdownHandlers)

// Recording scroll action
let prevTimeOut: NodeJS.Timeout | null = null;
let scrollDetector: HTMLElement | undefined;
let previousScrollY = window.scrollY; // Starting scroll position
let scrollTimeout: NodeJS.Timeout | null = null;
const SCROLL_DEBOUNCE_TIME = 1050; // Adjust debounce time

handlers.push([
  'runScript',
  'scroll',
  function (this: Recorder, event) {
    if (pageLoaded === true) {
      clearTimeout(scrollTimeout as NodeJS.Timeout);

      const currentScrollY = window.scrollY; // Current scroll position

      scrollTimeout = setTimeout(() => {
        const scrollDifference = Math.round(Math.abs(currentScrollY - previousScrollY));
        const direction = currentScrollY > previousScrollY ? 'down' : 'up';

        const scrollSuppressed = Date.now() < suppressScrollUntil;
        if (
          scrollDifference === 0 ||
          isProxySelectInteractionActive() ||
          scrollSuppressed
        ) {
          previousScrollY = currentScrollY;
          scrollDetector = undefined;
          if (scrollSuppressed) {
            suppressScrollUntil = 0;
          }
          return;
        }

        this.record(
          event,
          'scroll',
          'window.scrollTo(0,' + currentScrollY + ')',
          '',
          false, undefined, undefined, randomUUID(),
          [
            { name: 'type', value: 'page' },
            { name: 'direction', value: direction },
            { name: 'measure', value: 'pixel' },
            { name: 'value', value: scrollDifference.toString() }
          ]
        );

        previousScrollY = currentScrollY;

        scrollDetector = undefined;
      }, SCROLL_DEBOUNCE_TIME);

      const { target } = getDeepEventTarget<HTMLElement>(event, {
        stopIfClosedShadow: true,
      });

      scrollDetector = target || undefined;

      clearTimeout(prevTimeOut as NodeJS.Timeout);
      prevTimeOut = setTimeout(() => {
        scrollDetector = undefined;
      }, SCROLL_DEBOUNCE_TIME);
    }
  },
  true,
]);

// END

// © Shuo-Heng Shih, SideeX Team
let nowNode = 0,
  nodeInsertedLocator: HTMLElement | undefined,
  nodeInsertedAttrChange: [string, string][] | undefined
let hoverTimeout: string | number | NodeJS.Timeout | undefined;
let hoverGeneration = 0;

function cancelPendingHover() {
  clearTimeout(hoverTimeout);
  hoverTimeout = undefined;
  hoverGeneration++;
}

handlers.push([
  'mouseOver',
  'mouseover',
  async function (this: Recorder, event) {
    clearTimeout(hoverTimeout);
    const myGeneration = ++hoverGeneration;

    if (window.document.documentElement) {
      nowNode = window.document.documentElement.getElementsByTagName('*').length;
    }

    const isAssertEnabled = await isAssertionModeEnabled();
    const isCapturingElementScreenshotEnabled = await isCapturingElementScreenshotModeEnabled()
    if (isAssertEnabled || isCapturingElementScreenshotEnabled) {
      return
    }

    if (myGeneration !== hoverGeneration) {
      return;
    }

    const { target } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    });

    if (!target) return;

    hoverTimeout = setTimeout(() => {
      if (myGeneration !== hoverGeneration) {
        return;
      }
      if (!window.document.hasFocus() || window.document.visibilityState !== 'visible') {
        return;
      }
      if (window.document.documentElement) {
        if (pageLoaded) {
          let clickable = findClickableElement(target as HTMLInputElement);
          if (clickable) {
            nodeInsertedLocator = clickable as HTMLElement;
            nodeInsertedAttrChange = locatorBuilders.buildAll(clickable as HTMLElement);
            this.record(
              event,
              'hover',
              nodeInsertedAttrChange as [string, string][],
              '',
              false,
              undefined,
              undefined,
              randomUUID(),
              undefined,
              urlToLocatorFileName(window.location.href),
              undefined,
              getBaseUrlWithPath(window.location.href)
            )
            nowNode = window.document.documentElement.getElementsByTagName('*').length;
            setTimeout(() => {
              nodeInsertedLocator = undefined;
              nodeInsertedAttrChange = undefined;
            }, 500);
          }
        }
      }
    }, 2000);
  },
  true,
]);

handlers.push([
  'cancelHoverOnLeave',
  'mouseleave',
  function (this: Recorder) {
    cancelPendingHover();
  },
  true,
]);

handlers.push([
  'cancelHoverOnHidden',
  'visibilitychange',
  function (this: Recorder) {
    if (window.document.visibilityState !== 'visible') {
      cancelPendingHover();
    }
  },
  true,
]);

// END

// © Shuo-Heng Shih, SideeX Team
handlers.push([
  'mouseOut',
  'mouseout',
  function (this: Recorder, event) {
    getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    })
  },
  true,
])
// END

observers.push([
  'FrameDeleted',
  function (this: Recorder, mutations) {
    const hasRemovedFrame = mutations.some((mutation) =>
      Array.from(mutation.removedNodes).some((node) => node.nodeName === 'IFRAME')
    )
    if (hasRemovedFrame) {
      window.sideAPI.recorder.onFrameDeleted.dispatchEvent()
    }
  },
  { childList: true },
])

observers.push([
  'DOMNodeInserted',
  function (this: Recorder, mutations) {
    if (
      pageLoaded === true &&
      window.document.documentElement.getElementsByTagName('*').length > nowNode
    ) {
      // Get list of inserted nodes from the mutations list to simulate 'DOMNodeInserted'.
      const insertedNodes = mutations.reduce((nodes, mutation) => {
        if (mutation.type === 'childList') {
          // @ts-expect-error
          nodes.push.apply(nodes, mutation.addedNodes)
        }
        return nodes
      }, [])
      // If no nodes inserted, just bail.
      if (!insertedNodes.length) {
        return
      }

      if (scrollDetector) {
        //TODO: fix target
        this.record(
          mutations,
          'scroll',
          'window.scrollTo(0,' + window.scrollY + ')',
          '',
            false, undefined, undefined, randomUUID(),
            [{name: 'type', value: 'page'},
              {name: 'direction', value: 'down'},
              {name: 'measure', value:'pixel'},
              {name: 'value', value: Math.round(window.scrollY).toString()}]
        )
        pageLoaded = false
        setTimeout(() => {
          pageLoaded = true
        }, 550)
        scrollDetector = undefined
        nodeInsertedLocator = undefined
      }
      if (nodeInsertedLocator) {
        this.record(
          mutations,
          'hover',
          nodeInsertedAttrChange as [string, string][],
          '',
          false,
          undefined,
          undefined,
          randomUUID(),
          undefined,
          urlToLocatorFileName(window.location.href),
          undefined,
          getBaseUrlWithPath(window.location.href)
        )
        nodeInsertedLocator = undefined
        nodeInsertedAttrChange = undefined
      }
    }
  },
  { childList: true, subtree: true },
])

// © Shuo-Heng Shih, SideeX Team
let readyTimeOut: NodeJS.Timeout | number | null = null
let pageLoaded = true
handlers.push([
  'checkPageLoaded',
  'readystatechange',
  function (this: Recorder) {
    if (window.document.readyState === 'loading') {
      pageLoaded = false
    } else {
      pageLoaded = false
      clearTimeout(readyTimeOut as number)
      readyTimeOut = setTimeout(() => {
        pageLoaded = true
      }, 1500) //setReady after complete 1.5s
    }
  },
  true,
])
// END

// © Yun-Wen Lin, SideeX Team
let getEle: HTMLElement
let checkFocus = 0
let contentTest: string
handlers.push([
  'editContent',
  'focus',
  function (this: Recorder, event) {
    let editable = (event.target as HTMLElement).contentEditable
    if (editable == 'true') {
      getEle = event.target as HTMLElement
      contentTest = getEle.innerHTML
      checkFocus = 1
    }
  },
  true,
])
// END

// © Yun-Wen Lin, SideeX Team
handlers.push([
  'editContent',
  'blur',
  function (this: Recorder, event) {
    if (checkFocus == 1) {
      const { target } = getDeepEventTarget<HTMLElement>(event, {
        stopIfClosedShadow: true,
      });
      if (!target || !getEle) {
        checkFocus = 0;
        return;
      }

      if (target === getEle) {
        if (getEle.innerHTML != contentTest) {
          this.record(
            event,
            'input',
            locatorBuilders.buildAll(target),
            getEle.innerHTML,
            false,
            undefined,
            undefined,
            randomUUID(),
            undefined,
            urlToLocatorFileName(window.location.href),
            undefined,
            getBaseUrlWithPath(window.location.href)
          )
        }
        checkFocus = 0
      }
    }
  },
  true,
])
// END

const CLICKABLE_ARIA_ROLES = new Set([
  'button', 'link', 'menuitem', 'menuitemcheckbox', 'menuitemradio',
  'option', 'tab', 'treeitem', 'gridcell', 'row', 'columnheader', 'rowheader',
])

const INLINE_TAGS = new Set([
  'span', 'em', 'strong', 'b', 'i', 's', 'u', 'small', 'code', 'label',
  'abbr', 'cite', 'q', 'sub', 'sup', 'time', 'mark', 'img',
])

function findClickableElement(e: HTMLInputElement): HTMLInputElement | null {
  if (!e.tagName) return null
  let tagName = e.tagName.toLowerCase()
  let type = e.type
  const role = e.getAttribute('role')
  if (
    e.hasAttribute('onclick') ||
    e.hasAttribute('href') ||
    tagName == 'button' ||
    tagName == 'a' ||
    (tagName == 'input' &&
      (type == 'submit' ||
        type == 'button' ||
        type == 'image' ||
        type == 'radio' ||
        type == 'checkbox' ||
        type == 'reset')) ||
    (role !== null && CLICKABLE_ARIA_ROLES.has(role)) ||
    (e.hasAttribute('tabindex') && parseInt(e.getAttribute('tabindex')!, 10) >= 0) ||
    (!INLINE_TAGS.has(tagName) && window.getComputedStyle(e).cursor === 'pointer')
  ) {
    return e
  } else {
    if (e.parentNode != null) {
      return findClickableElement(e.parentNode as HTMLInputElement)
    } else {
      return null
    }
  }
}

function ensureFrameContextOnce(this: Recorder, event: Event) {
  if (hasRecordedFrameEntry || window.top === window) {
    return;
  }
  hasRecordedFrameEntry = true;

  const payload = {
    type: '__recorder:need-frame-locators',
    reason: event.type,
    correlationId: randomUUID(),
    href: location.href,
    name: window.name || null,
  };

  try {
    window.parent.postMessage(payload, '*');
  } catch (err) {
    console.error('PostMessage ERROR', err);
  }
}

const PRE_EVENTS = ['click','input','change','keydown','mousedown','dblclick','scroll'];

for (const ev of PRE_EVENTS) {
  handlers.unshift([
    `__ensureFrameContext:${ev}`,
    ev,
    function (this: Recorder, e: Event) {
      ensureFrameContextOnce.call(this, e);
    },
    true
  ]);
}

