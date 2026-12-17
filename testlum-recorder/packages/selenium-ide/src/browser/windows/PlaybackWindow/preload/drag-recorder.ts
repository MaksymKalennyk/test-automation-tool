import { singleton as locatorBuilders } from './locator-builders'
import type Recorder from './recorder'
import { randomUUID } from 'crypto'
import { ipcRenderer } from 'electron'
import {
  getBaseUrlWithPath,
  getDeepEventTarget,
  urlToLocatorFileName,
} from './recorder-utils'

const DRAG_MIN_DISTANCE_PX = 10

type DragMode = 'idle' | 'pending' | 'pointer' | 'native'
type Locators = [string, string][]

interface Candidate {
  element: HTMLElement
  locators: Locators
}

interface Gesture {
  mode: DragMode
  pointerId: number
  startX: number
  startY: number
  source: HTMLElement | null
  sourceParent: Element | null
  sourceLocators: Locators | null
  sourcePos: { left: number; top: number } | null
  candidate: Candidate | null
}

function idleGesture(): Gesture {
  return {
    mode: 'idle',
    pointerId: -1,
    startX: 0,
    startY: 0,
    source: null,
    sourceParent: null,
    sourceLocators: null,
    sourcePos: null,
    candidate: null,
  }
}

let gesture: Gesture = idleGesture()
let dragRecordedThisGesture = false

function resetGesture() {
  gesture = idleGesture()
}

export function wasDragRecordedThisGesture(): boolean {
  return dragRecordedThisGesture
}

function getDocumentPosition(el: HTMLElement): { left: number; top: number } {
  const rect = el.getBoundingClientRect()
  return { left: rect.left + window.scrollX, top: rect.top + window.scrollY }
}

function isPointerTransparent(el: HTMLElement): boolean {
  return window.getComputedStyle(el).pointerEvents === 'none'
}

const DRAG_HELPER_SELECTOR = [
  '.ui-draggable-dragging',
  '.ui-sortable-helper',
  '.sortable-drag',
  '.sortable-fallback',
  '.gu-mirror',
  '.cdk-drag-preview',
].join(',')

function isDragHelper(el: HTMLElement, source: HTMLElement): boolean {
  if (el.closest?.(DRAG_HELPER_SELECTOR)) return true
  const sourceText = (source.textContent ?? '').trim()
  if (!sourceText) return false
  let node: HTMLElement | null = el
  for (let depth = 0; node && depth < 4; depth++) {
    const position = window.getComputedStyle(node).position
    if (
      (position === 'absolute' || position === 'fixed' || position === 'sticky') &&
      node.textContent?.trim() === sourceText
    ) {
      return true
    }
    node = node.parentElement
  }
  return false
}

function isInteractable(el: HTMLElement): boolean {
  const rect = el.getBoundingClientRect()
  if (rect.width === 0 && rect.height === 0) return false
  let node: HTMLElement | null = el
  while (node && node !== document.documentElement) {
    const style = window.getComputedStyle(node)
    if (
      style.display === 'none' ||
      style.visibility === 'hidden' ||
      parseFloat(style.opacity) < 0.01
    ) {
      return false
    }
    node = node.parentElement
  }
  return true
}

function isScrollbarDrag(x: number, y: number): boolean {
  return (
    x >= window.document.documentElement.clientWidth ||
    y >= window.document.documentElement.clientHeight
  )
}

function isNonPrimaryLeftDown(e: PointerEvent): boolean {
  return !e.isPrimary || e.button !== 0
}

function movedBeyondThreshold(x: number, y: number, g: Gesture): boolean {
  return Math.abs(x - g.startX) + Math.abs(y - g.startY) > DRAG_MIN_DISTANCE_PX
}

function hasTextSelection(): boolean {
  let text = ''
  const activeEl = window.document.activeElement as HTMLInputElement
  const activeElTagName = activeEl ? activeEl.tagName.toLowerCase() : null
  if (activeElTagName === 'textarea' || activeElTagName === 'input') {
    text = activeEl.value.slice(
      activeEl.selectionStart || 0,
      activeEl.selectionEnd || undefined
    )
  } else if (window.getSelection) {
    text = (window.getSelection() as Selection).toString()
  }
  return text.trim() !== ''
}

function resolveSource(rawTarget: HTMLElement, x: number, y: number): HTMLElement {
  if (isInteractable(rawTarget)) return rawTarget
  const underPointer = document
    .elementsFromPoint(x, y)
    .find((el) => isInteractable(el as HTMLElement)) as HTMLElement | undefined
  return underPointer ?? rawTarget
}

function isValidDropTarget(el: HTMLElement, source: HTMLElement): boolean {
  return (
    el !== source &&
    !el.contains(source) &&
    !source.contains(el) &&
    !isPointerTransparent(el) &&
    !isDragHelper(el, source) &&
    isInteractable(el)
  )
}

function sampleCandidate(g: Gesture, x: number, y: number) {
  if (!g.source) return
  const hits = document.elementsFromPoint(x, y) as HTMLElement[]
  const next = hits.find((el) => isValidDropTarget(el, g.source!))
  if (next && next !== g.candidate?.element) {
    g.candidate = { element: next, locators: locatorBuilders.buildAll(next) }
  }
}

function findNearestSibling(
  parent: Element,
  x: number,
  y: number,
  exclude: HTMLElement,
  excludeText: string
): HTMLElement | null {
  let nearest: HTMLElement | null = null
  let minDist = Infinity
  for (const child of Array.from(parent.children)) {
    const el = child as HTMLElement
    if (el === exclude) continue
    if (excludeText && el.textContent?.trim() === excludeText) continue
    if (!isInteractable(el)) continue
    const rect = el.getBoundingClientRect()
    if (x >= rect.left && x <= rect.right && y >= rect.top && y <= rect.bottom) {
      continue
    }
    const dist =
      Math.abs(x - (rect.left + rect.width / 2)) +
      Math.abs(y - (rect.top + rect.height / 2))
    if (dist < minDist) {
      minDist = dist
      nearest = el
    }
  }
  return nearest
}

function resolveDropAtRelease(g: Gesture, x: number, y: number): Locators | null {
  if (g.candidate) return g.candidate.locators
  if (g.sourceParent && g.source) {
    const sibling = findNearestSibling(
      g.sourceParent,
      x,
      y,
      g.source,
      (g.source.textContent ?? '').trim()
    )
    if (sibling) return locatorBuilders.buildAll(sibling)
  }
  return null
}

function detectCoordinateDrag(g: Gesture): boolean {
  if (!g.sourcePos || !g.source || !g.source.isConnected) return false
  const pos = getDocumentPosition(g.source)
  return (
    Math.abs(pos.left - g.sourcePos.left) > 1 ||
    Math.abs(pos.top - g.sourcePos.top) > 1
  )
}

function emitDragAndDrop(
  recorder: Recorder,
  event: Event,
  sourceLocators: Locators,
  targetLocators: Locators
) {
  dragRecordedThisGesture = true
  const id = randomUUID()
  const locatorFileName = urlToLocatorFileName(window.location.href)
  const baseUrl = getBaseUrlWithPath(window.location.href)

  recorder.record(
    event,
    'dragAndDrop',
    sourceLocators,
    targetLocators,
    false,
    undefined,
    undefined,
    id,
    [{ name: 'toLocator', value: '' }],
    locatorFileName,
    undefined,
    baseUrl
  )

  recorder.record(
    event,
    'fromLocator',
    sourceLocators,
    '',
    false,
    undefined,
    id,
    randomUUID(),
    undefined,
    locatorFileName,
    undefined,
    baseUrl
  )
}


export const dragHandlers: Parameters<Recorder['addEventHandler']>[] = []

dragHandlers.push([
  'dragAndDrop',
  'pointerdown',
  function (_event) {
    const event = _event as PointerEvent
    if (gesture.mode !== 'idle')  {
      resetGesture()
    }
    dragRecordedThisGesture = false

    if (isNonPrimaryLeftDown(event) || isScrollbarDrag(event.clientX, event.clientY)) {
      return
    }

    const { target: rawTarget } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    })
    if (!rawTarget) {
      return
    }

    const source = resolveSource(rawTarget, event.clientX, event.clientY)

    gesture.mode = 'pending'
    gesture.pointerId = event.pointerId
    gesture.startX = event.clientX
    gesture.startY = event.clientY
    gesture.source = source
    gesture.sourceParent = source.parentElement
    gesture.sourceLocators = locatorBuilders.buildAll(source)
    gesture.sourcePos = getDocumentPosition(source)
    gesture.candidate = null
  },
  true,
])

dragHandlers.push([
  'dragAndDrop',
  'pointermove',
  function (_event) {
    const event = _event as PointerEvent
    if (
      (gesture.mode !== 'pending' && gesture.mode !== 'pointer') ||
      event.pointerId !== gesture.pointerId
    ) {
      return
    }
    if (gesture.mode === 'pending') {
      if (!movedBeyondThreshold(event.clientX, event.clientY, gesture)) return
      gesture.mode = 'pointer'
    }
    sampleCandidate(gesture, event.clientX, event.clientY)
  },
  true,
])

dragHandlers.push([
  'dragAndDrop',
  'pointerup',
  function (this: Recorder, _event) {
    const event = _event as PointerEvent
    if (
      (gesture.mode !== 'pending' && gesture.mode !== 'pointer') ||
      event.pointerId !== gesture.pointerId
    ) {
      return
    }
    const g = gesture
    resetGesture()

    if (g.mode !== 'pointer' || !g.source || !g.sourceLocators) {
      return
    }
    if (
      !movedBeyondThreshold(event.clientX, event.clientY, g) ||
      event.button !== 0 ||
      isScrollbarDrag(event.clientX, event.clientY) ||
      hasTextSelection()
    ) {
      return
    }

    const targetLocators = resolveDropAtRelease(g, event.clientX, event.clientY)
    if (targetLocators) {
      emitDragAndDrop(this, event, g.sourceLocators, targetLocators)
    } else if (detectCoordinateDrag(g)) {
      dragRecordedThisGesture = true
      ipcRenderer.send('drag-by-coordinates-not-supported')
    }
  },
  true,
])

dragHandlers.push([
  'dragAndDrop',
  'pointercancel',
  function (_event) {
    const event = _event as PointerEvent
    if (gesture.mode === 'native') {
      return
    }
    if (event.pointerId !== gesture.pointerId) {
      return
    }
    resetGesture()
  },
  true,
])

dragHandlers.push([
  'dragAndDropToObject',
  'dragstart',
  function (event) {
    const { target } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    })
    resetGesture()
    if (!target) {
      return
    }
    gesture.mode = 'native'
    gesture.source = target
    gesture.sourceLocators = locatorBuilders.buildAll(target)
  },
  true,
])

dragHandlers.push([
  'dragAndDropToObject',
  'drop',
  function (this: Recorder, _event) {
    const event = _event as MouseEvent
    if (gesture.mode !== 'native' || !gesture.source || !gesture.sourceLocators) {
      return
    }
    const { target: dropTarget } = getDeepEventTarget<HTMLElement>(event, {
      stopIfClosedShadow: true,
    })
    if (
      event.button === 0 &&
      dropTarget &&
      isValidDropTarget(dropTarget, gesture.source) &&
      isInteractable(gesture.source) &&
      !dragRecordedThisGesture
    ) {
      emitDragAndDrop(
        this,
        event,
        gesture.sourceLocators,
        locatorBuilders.buildAll(dropTarget)
      )
    }
  },
  true,
])

// Native path: end.
dragHandlers.push([
  'dragAndDropToObject',
  'dragend',
  function () {
    resetGesture()
    dragRecordedThisGesture = false
  },
  true,
])
