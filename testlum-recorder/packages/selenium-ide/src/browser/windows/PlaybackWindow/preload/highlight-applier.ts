import { isCheckboxOrRadio, resolveVisualTarget } from './visual-proxy'

interface OutlineRecord {
  type: 'outline'
  outline: string
  outlineOffset: string
}

interface TintRecord {
  type: 'tint'
  outline: string
  outlineOffset: string
  boxShadow: string
  borderRadius: string
}

type StyleRecord = (OutlineRecord | TintRecord) & { target: HTMLElement }

export type VisualTargetMap = Map<HTMLElement, HTMLElement | null>

export class HighlightApplier {
  private readonly forCovered: boolean
  private readonly trackedElements = new Set<HTMLElement>()
  private readonly styleMap = new WeakMap<HTMLElement, StyleRecord>()

  constructor(forCovered: boolean) {
    this.forCovered = forCovered
  }

  updateHighlights(
    elements: HTMLElement[],
    covered: Set<HTMLElement>,
    visualTargets?: VisualTargetMap
  ): void {
    this.evictStale()

    const currentSet = new Set(elements)
    this.trackedElements.forEach((el) => {
      if (!currentSet.has(el)) this.removeHighlight(el)
    })

    const wanted = elements.filter((el) => this.forCovered === covered.has(el))
    const targets = this.claimTargets(wanted, visualTargets)

    this.trackedElements.forEach((el) => {
      const record = this.styleMap.get(el)
      if (record && record.target !== targets.get(el)) this.removeHighlight(el)
    })

    targets.forEach((target, el) => {
      if (!this.trackedElements.has(el)) this.applyHighlight(el, target)
    })
  }

  cleanup(): void {
    this.trackedElements.forEach((el) => this.removeHighlight(el))
    this.trackedElements.clear()
  }

  private claimTargets(
    wanted: HTMLElement[],
    visualTargets?: VisualTargetMap
  ): Map<HTMLElement, HTMLElement> {
    const targets = new Map<HTMLElement, HTMLElement>()
    const claimed = new Set<HTMLElement>()
    const borrowers: Array<[HTMLElement, HTMLElement]> = []

    wanted.forEach((el) => {
      const cached = visualTargets?.get(el)
      const target = cached === undefined ? resolveVisualTarget(el) : cached
      if (!target) return
      if (target === el) {
        targets.set(el, el)
        claimed.add(el)
      } else {
        borrowers.push([el, target])
      }
    })

    borrowers.forEach(([el, target]) => {
      if (claimed.has(target)) return
      claimed.add(target)
      targets.set(el, target)
    })

    return targets
  }

  private evictStale(): void {
    this.trackedElements.forEach((el) => {
      const record = this.styleMap.get(el)
      if (!el.isConnected || !record?.target.isConnected) {
        this.removeHighlight(el)
      }
    })
  }

  private applyHighlight(el: HTMLElement, target: HTMLElement): void {
    if (isCheckboxOrRadio(el)) {
      this.track(el, { type: 'outline', target, ...this.readOutline(target) })
      Object.assign(target.style, this.outlineStyles())
      return
    }

    const view = target.ownerDocument.defaultView ?? window
    const computed = view.getComputedStyle(target)
    const hasVisibleBorder =
      computed.borderStyle !== 'none' &&
      computed.borderStyle !== 'hidden' &&
      parseFloat(computed.borderWidth) > 0
    const hasVisibleRadius = parseFloat(computed.borderRadius) > 0

    if (hasVisibleBorder || hasVisibleRadius) {
      this.track(el, { type: 'outline', target, ...this.readOutline(target) })
      Object.assign(target.style, this.outlineStyles())
    } else {
      this.track(el, {
        type: 'tint',
        target,
        outline: target.style.outline,
        outlineOffset: target.style.outlineOffset,
        boxShadow: target.style.boxShadow,
        borderRadius: target.style.borderRadius,
      })
      Object.assign(target.style, this.tintStyles(computed.boxShadow))
    }
  }

  private readOutline(target: HTMLElement) {
    return {
      outline: target.style.outline,
      outlineOffset: target.style.outlineOffset,
    }
  }

  private track(el: HTMLElement, record: StyleRecord): void {
    this.styleMap.set(el, record)
    this.trackedElements.add(el)
  }

  private removeHighlight(el: HTMLElement): void {
    const record = this.styleMap.get(el)
    if (record) {
      const { target, type, ...styles } = record
      this.restore(target, styles as Record<string, string>)
      this.styleMap.delete(el)
    }
    this.trackedElements.delete(el)
  }

  private restore(target: HTMLElement, styles: Record<string, string>): void {
    Object.entries(styles).forEach(([property, value]) => {
      const name = property.replace(/[A-Z]/g, (char) => `-${char.toLowerCase()}`)
      if (value === '') {
        target.style.removeProperty(name)
      } else {
        target.style.setProperty(name, value)
      }
    })
  }

  private accentColor(): string {
    return this.forCovered ? '#0F8529' : '#FF6B92'
  }

  private tintColor(): string {
    return this.forCovered ? '#6FE38814' : '#FF7B9F14'
  }

  private outlineStyles() {
    return {
      outline: `2px dashed ${this.accentColor()}`,
      outlineOffset: '2px',
    }
  }

  private tintStyles(existingBoxShadow: string) {
    const tint = `inset 0 0 0 9999px ${this.tintColor()}`
    const keepExisting =
      existingBoxShadow && existingBoxShadow !== 'none' ? existingBoxShadow : ''
    return {
      outline: `2px dashed ${this.accentColor()}`,
      outlineOffset: '-2px',
      boxShadow: keepExisting ? `${tint}, ${keepExisting}` : tint,
      borderRadius: '5px',
    }
  }
}
