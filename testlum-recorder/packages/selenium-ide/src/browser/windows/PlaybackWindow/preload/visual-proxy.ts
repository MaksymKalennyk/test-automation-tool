const CONTROL_SELECTOR = 'input, select, textarea, button, a'

export function isCheckboxOrRadio(el: HTMLElement): boolean {
  if (el.tagName.toLowerCase() !== 'input') return false
  const type = (el as HTMLInputElement).type
  return type === 'checkbox' || type === 'radio'
}

export function isPaintable(el: HTMLElement): boolean {
  if (!el.isConnected) return false
  const view = el.ownerDocument.defaultView ?? window
  const style = view.getComputedStyle(el)
  if (style.display === 'none') return false
  if (style.visibility === 'hidden') return false
  if (style.opacity === '0') return false
  const rect = el.getBoundingClientRect()
  return rect.width > 0 && rect.height > 0
}

export function resolveVisualTarget(el: HTMLElement): HTMLElement | null {
  if (isPaintable(el)) return el

  if (isCheckboxOrRadio(el)) {
    const candidates: Array<Node | null | undefined> = [
      el.nextElementSibling,
      el.previousElementSibling,
      (el as HTMLInputElement).labels?.[0],
      el.parentElement,
    ]

    for (const candidate of candidates) {
      if (!candidate || candidate.nodeType !== Node.ELEMENT_NODE) continue
      if (isPlausibleProxy(candidate as HTMLElement, el)) {
        return candidate as HTMLElement
      }
    }

    return null
  }

  return nearestPaintableAncestor(el)
}

function nearestPaintableAncestor(el: HTMLElement): HTMLElement | null {
  let parent = el.parentElement
  while (parent) {
    if (isPaintable(parent)) return parent
    parent = parent.parentElement
  }
  return null
}

function isPlausibleProxy(candidate: HTMLElement, input: HTMLElement): boolean {
  if (!isPaintable(candidate)) return false
  if (candidate.matches(CONTROL_SELECTOR)) return false
  const limit = candidate.contains(input) ? 1 : 0
  return candidate.querySelectorAll(CONTROL_SELECTOR).length <= limit
}
