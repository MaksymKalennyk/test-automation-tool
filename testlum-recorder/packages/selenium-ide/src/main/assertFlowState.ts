import { extractReadableName } from '@seleniumhq/side-api'

export type AssertType =
  | 'alert'
  | 'attribute'
  | 'checked'
  | 'present'
  | 'title'

export const ASSERT_LOCATOR_TYPES: AssertType[] = [
  'attribute',
  'checked',
  'present',
]

export const isLocatorAssertType = (type: AssertType | null): boolean =>
  type !== null && ASSERT_LOCATOR_TYPES.includes(type)

export type AssertStep = 'idle' | 'select-type' | 'awaiting-element' | 'config'

export interface AssertElement {
  locators: [string, string][]
  locatorFile: string
  url: string
  frameLocation: string
  attributes: { name: string; value: string }[]
  textContent: string
}

export interface AssertFlowState {
  step: AssertStep
  selectedType: AssertType | null
  alertSeen: boolean
  lastAlertText: string
  pageTitle: string
  element: AssertElement | null
}

const state: AssertFlowState = {
  step: 'idle',
  selectedType: null,
  alertSeen: false,
  lastAlertText: '',
  pageTitle: '',
  element: null,
}

export const getAssertFlowState = (): AssertFlowState => ({ ...state })

export const setAssertStep = (step: AssertStep) => {
  state.step = step
}

export const setAssertSelectedType = (type: AssertType | null) => {
  state.selectedType = type
}

export const setAssertElement = (element: AssertElement | null) => {
  state.element = element
}

export const setAssertPageTitle = (title: string) => {
  state.pageTitle = title
}

export const setAssertAlertSeen = (text: string) => {
  state.alertSeen = true
  state.lastAlertText = text
}

export const resetAssertFlow = () => {
  state.step = 'idle'
  state.selectedType = null
  state.pageTitle = ''
  state.element = null
}

const maxAssertValueLength = 60

const truncateAssertValue = (value: string): string => {
  const singleLine = value.replace(/\s+/g, ' ').trim()
  return singleLine.length > maxAssertValueLength
    ? `${singleLine.slice(0, maxAssertValueLength)}…`
    : singleLine
}

export const buildAssertHistoryComment = (
  type: AssertType,
  config: any,
  flowState: AssertFlowState
): string => {
  const elementName =
    extractReadableName(flowState.element?.locators) ?? 'element'

  switch (type) {
    case 'title':
      return `Verify page title is “${truncateAssertValue(
        String(config?.title ?? flowState.pageTitle ?? '')
      )}”`
    case 'attribute':
      return `Verify attribute “${String(
        config?.attributeName ?? ''
      )}” of ${elementName} is “${truncateAssertValue(
        String(config?.attributeValue ?? '')
      )}”`
    case 'alert':
      return `Verify alert text is “${truncateAssertValue(
        String(config?.text ?? flowState.lastAlertText ?? '')
      )}”`
    case 'checked':
      return `Verify ${elementName} is checked`
    case 'present':
    default:
      return `Verify ${elementName} is present`
  }
}

export const clearAssertAlert = () => {
  state.alertSeen = false
  state.lastAlertText = ''
}
