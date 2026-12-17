export type AssertType =
  | 'alert'
  | 'attribute'
  | 'checked'
  | 'present'
  | 'title'

export type AssertStep = 'select-type' | 'awaiting-element' | 'config' | 'idle'

export interface AssertAttribute {
  name: string
  value: string
}

export interface AssertConfigState {
  step: AssertStep
  selectedType: AssertType | null
  alertAvailable: boolean
  alertText: string
  pageTitle: string
  element: { attributes: AssertAttribute[]; textContent: string } | null
}

export interface AssertTypeOption {
  type: AssertType
  label: string
  description: string
  needsAlert?: boolean
}

export const ASSERT_TYPE_OPTIONS: AssertTypeOption[] = [
  {
    type: 'present',
    label: 'Element present',
    description: 'Assert that an element is present on the page.',
  },
  {
    type: 'checked',
    label: 'Element checked',
    description: 'Assert that a checkbox or radio element is checked.',
  },
  {
    type: 'attribute',
    label: 'Element attribute',
    description: "Assert that an element's HTML attribute has a given value.",
  },
  {
    type: 'title',
    label: 'Page title',
    description: 'Assert that the page title matches the expected value.',
  },
  // {
  //   type: 'alert',
  //   label: 'Alert',
  //   description: 'Assert that an alert dialog is shown with the expected text.',
  //   needsAlert: true,
  // },
]
