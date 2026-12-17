import { singleton as locatorBuilders } from './locator-builders'
import type Recorder from './recorder'
import { randomUUID } from 'crypto'
import {
  getBaseUrlWithPath,
  getDeepEventTarget,
  urlToLocatorFileName,
} from './recorder-utils'

type Framework = 'ng-select' | 'mat-select' | 'mat-menu' | 'generic'
type Locators = [string, string][]
type OneValueType = 'select' | 'deselect'

interface DropdownTarget {
  element: HTMLElement
  framework: Framework
}

interface DropdownOption {
  element: HTMLElement
  framework: Framework
  label: string
}

export type DropdownClickResult = 'recorded' | 'suppress' | 'passthrough'

const nbsp = String.fromCharCode(160)
const RECENT_TRIGGER_WINDOW_MS = 3000
const PROXY_SELECT_WINDOW_MS = 8000

let recentTrigger: HTMLElement | null = null
let recentTriggerFramework: Framework | null = null
let recentTriggerAt = 0

let frozenDeselect: { trigger: HTMLElement; locators: Locators } | null = null

let frozenOption: { element: HTMLElement; wasSelected: boolean } | null = null

const lastRecordedSelectSignature = new WeakMap<HTMLSelectElement, string>()
let gestureStartSelectSignatures = new Map<HTMLSelectElement, string>()
let armedProxySelect: HTMLSelectElement | null = null
let armedProxySelectAt = 0

function formatLabel(raw: string): string {
  const label = (raw ?? '').replace(/^ *(.*?) *$/, '$1')
  if (label.match(new RegExp(nbsp))) {
    return (
      'label=mostly-equals:' +
      label
        .replace(/[(\)\[\]\\\^\$\*\+\?\.\|\{\}]/g, (str) => `\\${str}`)
        .replace(/\s/g, ' ')
        .trim()
    )
  }
  return label.trim()
}

function optionText(el: HTMLElement, framework: Framework): string {
  let labelEl: HTMLElement | null = null
  if (framework === 'ng-select') {
    labelEl = el.querySelector('.ng-option-label')
  } else if (framework === 'mat-select') {
    labelEl =
      el.querySelector('.mat-option-text') ||
      el.querySelector('.mdc-list-item__primary-text')
  } else if (framework === 'mat-menu') {
    labelEl =
      el.querySelector('.mat-menu-item-text') ||
      el.querySelector('.mdc-list-item__primary-text')
  }
  return formatLabel(labelEl?.textContent ?? el.textContent ?? '')
}

function ngChipLabel(chipEl: HTMLElement): string {
  const labelEl = chipEl.querySelector('.ng-value-label') as HTMLElement | null
  return formatLabel(labelEl?.textContent ?? chipEl.textContent ?? '')
}

function buildTriggerLocators(el: HTMLElement, framework: Framework): Locators {
  switch (framework) {
    case 'ng-select':
      return locatorBuilders.buildAllNgSelect(el)
    case 'mat-select':
      return locatorBuilders.buildAllMatSelect(el)
    default:
      return locatorBuilders.buildAll(el)
  }
}

function findDropdownTrigger(el: HTMLElement): DropdownTarget | null {
  const ngSelect = el.closest('ng-select') as HTMLElement | null
  if (ngSelect) {
    // Clear/remove controls are the deselect path, not a trigger.
    if (el.closest('.ng-clear-wrapper, .ng-value-icon, .ng-clear')) return null
    if (el.closest('.ng-select-container, .ng-arrow-wrapper, .ng-input')) {
      return { element: ngSelect, framework: 'ng-select' }
    }
  }

  const matSelect = el.closest('mat-select') as HTMLElement | null
  if (
    matSelect &&
    el.closest('.mat-select-trigger, .mat-mdc-select-trigger, [role="combobox"]')
  ) {
    return { element: matSelect, framework: 'mat-select' }
  }

  const matMenuTrigger = el.closest(
    '[mat-menu-trigger-for], [matmenutriggerfor]'
  ) as HTMLElement | null
  if (matMenuTrigger) return { element: matMenuTrigger, framework: 'mat-menu' }

  const combobox = el.closest('[role="combobox"]') as HTMLElement | null
  if (combobox) return { element: combobox, framework: 'generic' }

  const haspopup = el.closest(
    '[aria-haspopup="listbox"], [aria-haspopup="menu"], [aria-haspopup="true"]'
  ) as HTMLElement | null
  if (haspopup) return { element: haspopup, framework: 'generic' }

  const expandable = el.closest('[aria-expanded]') as HTMLElement | null
  if (expandable && !expandable.closest('[role="option"], [role="listbox"]')) {
    return { element: expandable, framework: 'generic' }
  }

  return null
}

function isOptionSelected(el: HTMLElement): boolean {
  return (
    el.getAttribute('aria-selected') === 'true' ||
    el.getAttribute('aria-checked') === 'true' ||
    el.classList.contains('ng-option-selected') ||
    el.classList.contains('mat-selected') ||
    el.classList.contains('mdc-list-item--selected')
  )
}

function isMultiSelectContext(el: HTMLElement, framework: Framework): boolean {
  if (framework === 'ng-select') {
    return !!el.closest('ng-select')?.classList.contains('ng-select-multiple')
  }
  const role = el.getAttribute('role')
  if (role === 'menuitemcheckbox' || role === 'menuitemradio') return true
  return (
    el.closest('[role="listbox"]')?.getAttribute('aria-multiselectable') ===
    'true'
  )
}

function computeIsDeselect(
  el: HTMLElement,
  framework: Framework,
  wasSelected: boolean
): boolean {
  if (framework === 'mat-menu') return false
  if (el.getAttribute('role') === 'menuitem') return false
  return isMultiSelectContext(el, framework) && wasSelected
}

const OPTION_MATCHERS: [selector: string, framework: Framework][] = [
  ['.ng-option', 'ng-select'],
  ['mat-option', 'mat-select'],
  ['.mat-menu-item, [mat-menu-item], [matmenuitem]', 'mat-menu'],
  [
    '[role="option"], [role="menuitem"], [role="menuitemcheckbox"], [role="menuitemradio"]',
    'generic',
  ],
]

function findDropdownOption(el: HTMLElement): DropdownOption | null {
  for (const [selector, framework] of OPTION_MATCHERS) {
    const element = el.closest(selector) as HTMLElement | null
    if (element) {
      return {
        element,
        framework,
        label: optionText(element, framework),
      }
    }
  }
  return null
}

function resolveOpenWidget(
  optionEl: HTMLElement,
  optionFramework: Framework
): DropdownTarget | null {
  if (
    recentTrigger &&
    recentTrigger.isConnected &&
    Date.now() - recentTriggerAt < RECENT_TRIGGER_WINDOW_MS &&
    (recentTriggerFramework === optionFramework ||
      recentTriggerFramework === 'generic' ||
      optionFramework === 'generic')
  ) {
    return { element: recentTrigger, framework: recentTriggerFramework! }
  }

  const container = optionEl.closest(
    '[role="listbox"], [role="menu"]'
  ) as HTMLElement | null
  if (container?.id) {
    const owners = document.querySelectorAll('[aria-controls], [aria-owns]')
    for (const owner of Array.from(owners)) {
      if (
        owner.getAttribute('aria-controls') === container.id ||
        owner.getAttribute('aria-owns') === container.id
      ) {
        return (
          findDropdownTrigger(owner as HTMLElement) ?? {
            element: owner as HTMLElement,
            framework: 'generic',
          }
        )
      }
    }
  }

  if (optionFramework === 'ng-select') {
    const ng = findOpenedNgSelect()
    if (ng) return { element: ng, framework: 'ng-select' }
  }
  if (optionFramework === 'mat-select') {
    const mat = findOpenedMatSelect()
    if (mat) return { element: mat, framework: 'mat-select' }
  }
  return null
}

function findOpenedNgSelect(): HTMLElement | null {
  const openInput = document.querySelector(
    'ng-select .ng-input input[aria-expanded="true"]'
  ) as HTMLInputElement | null
  return (openInput?.closest('ng-select') as HTMLElement | null) ?? null
}

function findOpenedMatSelect(): HTMLElement | null {
  const host = document.querySelector(
    'mat-select[aria-expanded="true"]'
  ) as HTMLElement | null
  if (host) return host
  const openCombobox = document.querySelector(
    'mat-select [role="combobox"][aria-expanded="true"], mat-select .mat-mdc-select-trigger[aria-expanded="true"], mat-select .mat-select-trigger[aria-expanded="true"]'
  ) as HTMLElement | null
  return (openCombobox?.closest('mat-select') as HTMLElement | null) ?? null
}

function findDeselectInfo(
  el: HTMLElement
): { trigger: HTMLElement; framework: Framework; values: string[] } | null {
  const ngSelect = el.closest('ng-select') as HTMLElement | null
  if (!ngSelect) return null

  const valueIcon = el.closest('.ng-value-icon') as HTMLElement | null
  if (valueIcon) {
    const chip = valueIcon.closest('.ng-value') as HTMLElement | null
    const label = chip ? ngChipLabel(chip) : ''
    return { trigger: ngSelect, framework: 'ng-select', values: label ? [label] : [] }
  }

  const clear = el.closest('.ng-clear-wrapper, .ng-clear') as HTMLElement | null
  if (clear) {
    const chips = Array.from(ngSelect.querySelectorAll('.ng-value')) as HTMLElement[]
    const values = chips.map(ngChipLabel).filter((v) => v.length > 0)
    return { trigger: ngSelect, framework: 'ng-select', values }
  }

  return null
}

function getSelectValueSignature(select: HTMLSelectElement): string {
  return `${select.selectedIndex}::${select.value}`
}

function snapshotSelectSignatures(): Map<HTMLSelectElement, string> {
  const map = new Map<HTMLSelectElement, string>()
  document.querySelectorAll('select').forEach((el) => {
    const select = el as HTMLSelectElement
    if (!select.multiple) {
      map.set(select, getSelectValueSignature(select))
    }
  })
  return map
}

function findChangedSelectSince(
  preSignatures: Map<HTMLSelectElement, string>
): HTMLSelectElement | null {
  for (const [select, preSig] of preSignatures) {
    if (!select.isConnected || select.multiple) continue
    const nowSig = getSelectValueSignature(select)
    if (nowSig !== preSig && lastRecordedSelectSignature.get(select) !== nowSig) {
      return select
    }
  }
  return null
}

function isSelectProxied(select: HTMLSelectElement): boolean {
  const style = window.getComputedStyle(select)
  if (style.display === 'none' || style.visibility === 'hidden') return true
  if (parseFloat(style.opacity || '1') === 0) return true
  const rect = select.getBoundingClientRect()
  return rect.width === 0 || rect.height === 0
}

function findProxyNativeSelect(target: HTMLElement | null): HTMLSelectElement | null {
  if (!target || target.closest('select')) return null
  let node: HTMLElement | null = target
  let depth = 0
  while (node && depth < 5) {
    const selects = node.querySelectorAll('select')
    for (let i = 0; i < selects.length; i++) {
      const select = selects[i] as HTMLSelectElement
      if (!select.multiple && !select.contains(target) && isSelectProxied(select)) {
        return select
      }
    }
    node = node.parentElement
    depth++
  }
  return null
}

export function isProxySelectInteractionActive(): boolean {
  return (
    armedProxySelect !== null &&
    Date.now() - armedProxySelectAt < PROXY_SELECT_WINDOW_MS
  )
}

function recordNativeSelectChange(
  this: Recorder,
  event: Event,
  select: HTMLSelectElement
): void {
  const option = select.options[select.selectedIndex]
  if (!option) return
  recordDropDown.call(this, event, locatorBuilders.buildAll(select), [
    { type: 'select', value: formatLabel(option.text) },
  ])
  lastRecordedSelectSignature.set(select, getSelectValueSignature(select))
  if (armedProxySelect === select) {
    armedProxySelect = null
  }
}

function recordDropDown(
  this: Recorder,
  event: Event,
  triggerLocators: Locators,
  values: { type: OneValueType; value: string }[]
) {
  const id = randomUUID()
  const locatorFileName = urlToLocatorFileName(window.location.href)
  const baseUrl = getBaseUrlWithPath(window.location.href)

  this.record(
    event,
    'dropDown',
    triggerLocators,
    '',
    false,
    undefined,
    undefined,
    id,
    undefined,
    locatorFileName,
    undefined,
    baseUrl
  )

  for (const { type, value } of values) {
    this.record(
      event,
      'oneValue',
      '',
      '',
      false,
      undefined,
      id,
      randomUUID(),
      [
        { name: 'type', value: type },
        { name: 'by', value: 'text' },
        { name: 'value', value },
      ]
    )
  }
}

export function currentSelectSnapshot(): Map<HTMLSelectElement, string> {
  return gestureStartSelectSignatures
}

export function captureDeselectContext(targetEl: HTMLElement): void {
  const ngSelect = targetEl.closest('ng-select') as HTMLElement | null
  const isDeselectControl = !!targetEl.closest(
    '.ng-value-icon, .ng-clear-wrapper, .ng-clear'
  )
  if (ngSelect && isDeselectControl) {
    const locators = buildTriggerLocators(ngSelect, 'ng-select')
    frozenDeselect = { trigger: ngSelect, locators }
  } else {
    frozenDeselect = null
  }

  // Freeze the clicked option's pre-click selected state — the widget toggles
  // it before the deferred recording runs.
  const optionEl = targetEl.closest(
    '.ng-option, mat-option, [role="option"], [role="menuitemcheckbox"], [role="menuitemradio"]'
  ) as HTMLElement | null
  if (optionEl) {
    frozenOption = { element: optionEl, wasSelected: isOptionSelected(optionEl) }
    console.log(
      '[DD-DEBUG] captureDeselectContext option wasSelected=',
      frozenOption.wasSelected,
      'class=',
      optionEl.className
    )
  } else {
    frozenOption = null
  }
}

export function tryArmProxySelect(
  targetEl: HTMLElement,
  currentTime: number
): boolean {
  const proxySelect = findProxyNativeSelect(targetEl)
  if (proxySelect) {
    armedProxySelect = proxySelect
    armedProxySelectAt = currentTime
    return true
  }
  return false
}

export function handleDropdownClick(
  this: Recorder,
  event: Event,
  targetEl: HTMLElement,
  frozenSelectSignatures: Map<HTMLSelectElement, string>
): DropdownClickResult {
  const changedSelect = findChangedSelectSince(frozenSelectSignatures)
  if (changedSelect) {
    recordNativeSelectChange.call(this, event, changedSelect)
    return 'recorded'
  }

  if (targetEl?.closest?.('select')) {
    return 'suppress'
  }

  const deselect = findDeselectInfo(targetEl)
  if (deselect && deselect.values.length > 0) {
    const usedFrozen =
      !!frozenDeselect && frozenDeselect.trigger === deselect.trigger
    const triggerLocators = usedFrozen
      ? frozenDeselect!.locators
      : buildTriggerLocators(deselect.trigger, deselect.framework)
    frozenDeselect = null
    recordDropDown.call(
      this,
      event,
      triggerLocators,
      deselect.values.map((value) => ({ type: 'deselect' as const, value }))
    )
    return 'recorded'
  }

  const option = findDropdownOption(targetEl)
  if (option) {
    const wasSelected =
      frozenOption && frozenOption.element === option.element
        ? frozenOption.wasSelected
        : isOptionSelected(option.element)
    frozenOption = null
    const isDeselect = computeIsDeselect(
      option.element,
      option.framework,
      wasSelected
    )
    const widget = resolveOpenWidget(option.element, option.framework)
    if (widget) {
      recordDropDown.call(
        this,
        event,
        buildTriggerLocators(widget.element, widget.framework),
        [{ type: isDeselect ? 'deselect' : 'select', value: option.label }]
      )
      recentTrigger = null
      recentTriggerFramework = null
      return 'recorded'
    }
  }

  const trigger = findDropdownTrigger(targetEl)
  if (trigger) {
    recentTrigger = trigger.element
    recentTriggerFramework = trigger.framework
    recentTriggerAt = Date.now()
    return 'suppress'
  }

  return 'passthrough'
}

export const dropdownHandlers: Parameters<Recorder['addEventHandler']>[] = []

dropdownHandlers.push([
  'selectSnapshot',
  'mousedown',
  function (this: Recorder, event) {
    gestureStartSelectSignatures = snapshotSelectSignatures()

    const { target } = getDeepEventTarget<HTMLElement>(event)
    if (target?.nodeName?.toLowerCase() === 'option') {
      const parent = target.parentNode as HTMLSelectElement
      if (parent.multiple) {
        const options = parent.options
        for (let i = 0; i < options.length; i++) {
          // @ts-expect-error
          options[i]._wasSelected = options[i].selected
        }
      }
    }
  },
  true,
])

dropdownHandlers.push([
  'select',
  'focus',
  function (this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLSelectElement>(event, {
      stopIfClosedShadow: true,
    })
    if (!target) return
    if (target.nodeName) {
      const tagName = target.nodeName.toLowerCase()
      if ('select' == tagName && target.multiple) {
        const options = target.options
        for (let i = 0; i < options.length; i++) {
          // @ts-expect-error
          if (options[i]._wasSelected == null) {
            // @ts-expect-error
            options[i]._wasSelected = options[i].selected
          }
        }
      }
    }
  },
  true,
])

dropdownHandlers.push([
  'select',
  'change',
  function (this: Recorder, event) {
    const { target } = getDeepEventTarget<HTMLSelectElement>(event, {
      stopIfClosedShadow: true,
    })
    if (!target) return
    if (!target.tagName || target.tagName.toLowerCase() !== 'select') return

    if (!target.multiple) {
      const option = target.options[target.selectedIndex]
      recordDropDown.call(this, event, locatorBuilders.buildAll(target), [
        { type: 'select', value: formatLabel(option.text) },
      ])
      lastRecordedSelectSignature.set(target, getSelectValueSignature(target))
    } else {
      const options = target.options
      const changedOptions: HTMLOptionElement[] = []
      for (let i = 0; i < options.length; i++) {
        // @ts-expect-error
        if (options[i]._wasSelected != options[i].selected) {
          changedOptions.push(options[i])
        }
      }
      if (changedOptions.length > 0) {
        recordDropDown.call(
          this,
          event,
          locatorBuilders.buildAll(target),
          changedOptions.map((option) => ({
            type: option.selected ? ('select' as const) : ('deselect' as const),
            value: formatLabel(option.text),
          }))
        )
        for (const option of changedOptions) {
          // @ts-expect-error
          option._wasSelected = option.selected
        }
      }
    }
  },
])
