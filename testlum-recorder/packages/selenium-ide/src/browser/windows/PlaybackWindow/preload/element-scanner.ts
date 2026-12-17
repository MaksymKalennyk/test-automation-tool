import { isCheckboxOrRadio, resolveVisualTarget } from './visual-proxy'

export type DocumentLike = Document | ShadowRoot

export type VisualTargetResolver = (el: HTMLElement) => HTMLElement | null

export interface ScanResult {
  elements: HTMLElement[]
  coverageAliases: Map<HTMLElement, HTMLElement>
  visualTargets: Map<HTMLElement, HTMLElement | null>
}

type ChangeCallback = () => void

const COINCIDENT_TOLERANCE_PX = 2
const MIN_PASS_INTERVAL_MS = 150

const NEVER_INTERACTIVE = new Set([
  'script', 'style', 'meta', 'link', 'head', 'html', 'body',
  'template', 'noscript', 'base', 'br', 'hr', 'wbr', 'col',
])

const NATIVE_INTERACTIVE = new Set([
  'a', 'button', 'input', 'select', 'textarea', 'img', 'svg',
  'label', 'blockquote',
])

const INLINE_FORMATTING = new Set([
  'b', 'i', 'strong', 'em', 'span', 'small', 'u', 'mark',
  'del', 'ins', 'sub', 'sup', 'abbr', 'cite', 'q', 'dfn',
  'time', 'var', 'samp', 'kbd', 'code',
])

const QUALIFIED_CHILD_SELECTOR = [
  'a, button, input, select, textarea, img, svg, label, blockquote',
  'p, h1, h2, h3, h4, h5, h6, li, td, th, dd, dt, figcaption',
  '[role], [tabindex]:not([tabindex="-1"]), [onclick]',
].join(', ')

const EVENT_ATTRIBUTES = [
  'onclick', 'onchange', 'onkeydown', 'onkeyup',
  'onmousedown', 'onmouseup', 'onfocus', 'oninput', 'onsubmit',
]

export class ElementScanner {
  private readonly observer: MutationObserver
  private readonly callbacks = new Set<ChangeCallback>()
  private suppressDepth = 0
  private pendingFrame: number | null = null
  private pendingTimer: ReturnType<typeof setTimeout> | null = null
  private lastPassEnd = 0
  private startObserving: (() => void) | null = null

  constructor() {
    this.observer = new MutationObserver(() => {
      if (this.suppressDepth > 0) return
      this.schedule()
    })

    this.startObserving = () => {
      if (!document.body) return
      this.observer.observe(document.body, {
        childList: true,
        subtree: true,
        attributes: true,
        attributeFilter: ['style', 'class', 'hidden'],
      })
      this.schedule()
    }

    if (document.body) {
      this.startObserving()
    } else {
      document.addEventListener('DOMContentLoaded', this.startObserving, {
        once: true,
      })
    }
  }

  onChange(cb: ChangeCallback): () => void {
    this.callbacks.add(cb)
    return () => this.callbacks.delete(cb)
  }

  suppress<T>(fn: () => T): T {
    this.suppressDepth++
    try {
      return fn()
    } finally {
      this.observer.takeRecords()
      this.suppressDepth--
    }
  }

  collectRoots(): DocumentLike[] {
    const roots: DocumentLike[] = []
    this.walk(document, (root) => {
      roots.push(root)
    })
    return roots
  }

  scanInteractiveElements(
    bannerContainerId: string,
    knownRoots?: DocumentLike[]
  ): ScanResult {
    const visualTargets = new Map<HTMLElement, HTMLElement | null>()
    const resolve: VisualTargetResolver = (el) => {
      let target = visualTargets.get(el)
      if (target === undefined) {
        target = resolveVisualTarget(el)
        visualTargets.set(el, target)
      }
      return target
    }

    const roots = knownRoots ?? this.collectRoots()
    const candidates: HTMLElement[] = []
    roots.forEach((root) => {
      const found = Array.from(root.querySelectorAll<HTMLElement>('*')).filter(
        (el) =>
          this.isInteractive(el, bannerContainerId) && this.isVisible(el, resolve)
      )
      candidates.push(...found)
    })

    const { elements, coverageAliases } = this.foldCoincident(
      candidates,
      resolve
    )
    return { elements, coverageAliases, visualTargets }
  }

  private foldCoincident(
    candidates: HTMLElement[],
    resolve: VisualTargetResolver
  ): Omit<ScanResult, 'visualTargets'> {
    const candidateSet = new Set(candidates)
    const rects = new Map<HTMLElement, DOMRect>()
    const visualRectOf = (el: HTMLElement): DOMRect => {
      let rect = rects.get(el)
      if (!rect) {
        rect = (resolve(el) ?? el).getBoundingClientRect()
        rects.set(el, rect)
      }
      return rect
    }

    const scale = (document.defaultView ?? window).devicePixelRatio || 1
    const elements: HTMLElement[] = []
    const coverageAliases = new Map<HTMLElement, HTMLElement>()

    candidates.forEach((el) => {
      const representative = this.outermostCoincidentAncestor(
        el,
        candidateSet,
        visualRectOf,
        scale
      )
      if (representative) {
        coverageAliases.set(el, representative)
      } else {
        elements.push(el)
      }
    })

    return { elements, coverageAliases }
  }

  private outermostCoincidentAncestor(
    el: HTMLElement,
    candidateSet: Set<HTMLElement>,
    visualRectOf: (el: HTMLElement) => DOMRect,
    scale: number
  ): HTMLElement | null {
    const rect = visualRectOf(el)
    let found: HTMLElement | null = null
    let parent = el.parentElement
    while (parent) {
      if (
        candidateSet.has(parent) &&
        this.isSameBox(visualRectOf(parent), rect, scale)
      ) {
        found = parent
      }
      parent = parent.parentElement
    }
    return found
  }

  private isSameBox(a: DOMRect, b: DOMRect, scale: number): boolean {
    const t = Math.round(COINCIDENT_TOLERANCE_PX * scale)
    const snap = (value: number) => Math.round(value * scale)
    return (
      Math.abs(snap(a.left) - snap(b.left)) <= t &&
      Math.abs(snap(a.top) - snap(b.top)) <= t &&
      Math.abs(snap(a.right) - snap(b.right)) <= t &&
      Math.abs(snap(a.bottom) - snap(b.bottom)) <= t
    )
  }

  walk(root: DocumentLike, callback: (root: DocumentLike) => void): void {
    callback(root)
    root.querySelectorAll('*').forEach((el) => {
      if (el.shadowRoot) this.walk(el.shadowRoot, callback)
    })
  }

  cleanup(): void {
    this.observer.disconnect()
    this.callbacks.clear()
    if (this.startObserving) {
      document.removeEventListener('DOMContentLoaded', this.startObserving)
      this.startObserving = null
    }
    this.cancelScheduledPass()
  }

  private schedule(): void {
    if (this.pendingTimer !== null || this.pendingFrame !== null) return

    const view = document.defaultView ?? window
    const elapsed = Date.now() - this.lastPassEnd
    const delay = Math.max(0, MIN_PASS_INTERVAL_MS - elapsed)

    this.pendingTimer = setTimeout(() => {
      this.pendingTimer = null
      this.pendingFrame = view.requestAnimationFrame(() => {
        this.pendingFrame = null
        this.callbacks.forEach((cb) => cb())
        this.lastPassEnd = Date.now()
      })
    }, delay)
  }

  private cancelScheduledPass(): void {
    if (this.pendingTimer !== null) {
      clearTimeout(this.pendingTimer)
      this.pendingTimer = null
    }
    if (this.pendingFrame !== null) {
      const view = document.defaultView ?? window
      view.cancelAnimationFrame(this.pendingFrame)
      this.pendingFrame = null
    }
  }

  private isInteractive(el: HTMLElement, bannerContainerId: string): boolean {
    if (el.closest(`#${bannerContainerId}`) || this.isInsideBannerShadowRoot(el, bannerContainerId)) {
      return false
    }

    const tagName = el.tagName.toLowerCase()

    if (NEVER_INTERACTIVE.has(tagName)) {
      return false
    }

    const ownText = Array.from(el.childNodes)
      .filter((n) => n.nodeType === Node.TEXT_NODE)
      .map((n) => n.textContent?.trim())
      .join('')
    if (ownText.length > 0) {
      return true
    }

    if (NATIVE_INTERACTIVE.has(tagName)) {
      return true
    }

    if (el.hasAttribute('role')) {
      return true
    }
    if (el.tabIndex >= 0) {
      return true
    }
    if (EVENT_ATTRIBUTES.some((attr) => el.hasAttribute(attr))) {
      return true
    }

    const textContent = el.textContent?.trim() || ''
    if (textContent.length === 0) {
      return false
    }

    if (el.querySelector(QUALIFIED_CHILD_SELECTOR)) {
      return false
    }

    const children = Array.from(el.children)
    if (children.length === 0) {
      return true
    }
    return children.every((child) =>
      INLINE_FORMATTING.has(child.tagName.toLowerCase())
    )
  }

  private isInsideBannerShadowRoot(el: HTMLElement, bannerContainerId: string): boolean {
    let root = el.getRootNode()
    while (root instanceof ShadowRoot) {
      const host = root.host as HTMLElement
      if (host.id === bannerContainerId || host.closest(`#${bannerContainerId}`)) {
        return true
      }
      root = host.getRootNode()
    }
    return false
  }

  private isVisible(el: HTMLElement, resolve: VisualTargetResolver): boolean {
    if (!el.isConnected) return false
    const view = el.ownerDocument.defaultView ?? window
    const style = view.getComputedStyle(el)
    if (style.display === 'none') return false
    if (style.visibility === 'hidden') return false
    if (isCheckboxOrRadio(el)) return true
    if (style.opacity === '0') return false
    const rect = el.getBoundingClientRect()
    if (rect.width > 0 || rect.height > 0) return true
    return resolve(el) !== null
  }
}
