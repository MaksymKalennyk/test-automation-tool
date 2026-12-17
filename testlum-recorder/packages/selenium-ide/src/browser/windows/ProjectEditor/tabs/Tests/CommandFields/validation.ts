export type FieldValidationMode = 'onChange' | 'onSubmit'

type FieldValidator = (
  value: string,
  mode: FieldValidationMode,
  allValues?: Record<string, string>
) => string | undefined

const WAIT_UNITS = ['millis', 'seconds'] as const
const CLICK_HIGHLIGHT = ['true', 'false'] as const
const CLICK_METHODS = ['selenium', 'js'] as const

const SCROLL_TYPES = ['inner', 'page'] as const
const SCROLL_DIRECTIONS = ['down', 'up'] as const
const SCROLL_MEASURES = ['pixel', 'percent'] as const

const HOVER_MOVE_TO_EMPTY_SPACE = ['true', 'false'] as const

const NAVIGATE_COMMANDS = ['to', 'back', 'reload'] as const

const ONE_VALUE_TYPES = ['select', 'deselect'] as const
const ONE_VALUE_BY = ['text', 'index', 'value'] as const

const PRESENT_NEGATIVE = ['true', 'false'] as const

const LOCATOR_STRATEGIES = [
  'locatorId',
  'xpath',
  'id',
  'class',
  'cssSelector',
  'text',
] as const

function enumValidator(
  allowed: readonly string[],
  options: {
    requiredOnSubmit?: boolean
    requiredMessage?: string
    invalidMessage: string
  }
): FieldValidator {
  const {
    requiredOnSubmit = false,
    requiredMessage = 'This field is required',
    invalidMessage,
  } = options

  return (value, mode) => {
    const trimmed = value.trim()

    if (trimmed === '') {
      if (requiredOnSubmit && mode === 'onSubmit') {
        return requiredMessage
      }
      return undefined
    }

    if (!allowed.includes(trimmed)) {
      return invalidMessage
    }

    return undefined
  }
}

const validators: Record<string, Record<string, FieldValidator>> = {
  wait: {
    time: (value) => {
      const trimmed = value.trim()

      if (trimmed === '') {
        return undefined
      }

      const num = Number(trimmed)
      if (Number.isNaN(num)) {
        return 'Time must be a number'
      }
      if (num < 0) {
        return 'Time cannot be less than 0'
      }
      return undefined
    },

    unit: enumValidator(WAIT_UNITS, {
      requiredOnSubmit: true,
      requiredMessage: 'Unit is required',
      invalidMessage: "Unit must be 'millis' or 'seconds'",
    }),
  },

  click: {
    highlight: enumValidator(CLICK_HIGHLIGHT, {
      requiredOnSubmit: false,
      invalidMessage: "Highlight must be 'true' or 'false'",
    }),

    method: enumValidator(CLICK_METHODS, {
      requiredOnSubmit: false,
      invalidMessage: "Method must be 'selenium' or 'js'",
    }),
  },

  scroll: {
    type: enumValidator(SCROLL_TYPES, {
      requiredOnSubmit: true,
      requiredMessage: 'Type is required',
      invalidMessage: "Type must be 'inner' or 'page'",
    }),

    value: (value, mode) => {
      const trimmed = value.trim()

      if (trimmed === '') {
        if (mode === 'onSubmit') {
          return 'Value is required'
        }
        return undefined
      }

      const num = Number(trimmed)
      if (Number.isNaN(num)) {
        return 'Value must be a number'
      }
      if (!Number.isInteger(num) || trimmed.includes('.')) {
        return 'Value must be an integer without decimals'
      }

      return undefined
    },

    locatorId: (value, mode, allValues) => {
      if ((allValues?.['type'] ?? 'inner') !== 'inner') {
        return undefined
      }

      if (mode === 'onSubmit' && value.trim() === '') {
        return 'LocatorId is required when scroll type is inner'
      }

      return undefined
    },

    direction: enumValidator(SCROLL_DIRECTIONS, {
      requiredOnSubmit: false,
      invalidMessage: "Direction must be 'down' or 'up'",
    }),

    measure: enumValidator(SCROLL_MEASURES, {
      requiredOnSubmit: false,
      invalidMessage: "Measure must be 'pixel' or 'percent'",
    }),
  },

  hover: {
    moveToEmptySpace: enumValidator(HOVER_MOVE_TO_EMPTY_SPACE, {
      requiredOnSubmit: false,
      invalidMessage: "Move to empty space must be 'true' or 'false'",
    }),
  },

  navigate: {
    command: enumValidator(NAVIGATE_COMMANDS, {
      requiredOnSubmit: true,
      requiredMessage: 'Command is required',
      invalidMessage: "Command must be 'to', 'back' or 'reload'",
    }),

    path: (value, _mode, allValues) => {
      if (allValues?.['command'] !== 'to') {
        return undefined
      }

      const trimmed = value.trim()

      if (trimmed === '') {
        return 'Path is required'
      }

      const urlPattern = /^https?:\/\/.+/

      if (!urlPattern.test(trimmed)) {
        return 'Path must start with http:// or https://'
      }

      return undefined
    },
  },

  oneValue: {
    value: (value, mode) => {
      const trimmed = value.trim()

      if (trimmed === '') {
        if (mode === 'onSubmit') {
          return 'Value is required'
        }
        return undefined
      }

      return undefined
    },

    type: enumValidator(ONE_VALUE_TYPES, {
      requiredOnSubmit: true,
      requiredMessage: 'Type is required',
      invalidMessage: "Type must be 'select' or 'deselect'",
    }),

    by: enumValidator(ONE_VALUE_BY, {
      requiredOnSubmit: false,
      invalidMessage: "By must be 'text', 'index' or 'value'",
    }),
  },
  present: {
    negative: enumValidator(PRESENT_NEGATIVE, {
      requiredOnSubmit: false,
      invalidMessage: "Negative must be 'true' or 'false'",
    }),
  },
  part: {
    percentage: (value, mode) => {
      const trimmed = value.trim()

      if (trimmed === '') {
        if (mode === 'onSubmit') {
          return 'Percentage is required'
        }
        return undefined
      }

      const num = Number(trimmed)
      if (Number.isNaN(num)) {
        return 'Percentage must be a number'
      }
      if (num <= 0 || num > 100) {
        return 'Percentage must be in the range 1-100'
      }

      return undefined
    },
  },
}

const commonFieldValidators: Record<string, FieldValidator> = {
  locatorStrategy: enumValidator(LOCATOR_STRATEGIES, {
    requiredOnSubmit: false,
    invalidMessage:
      "Locator strategy must be 'locatorId', 'xpath', 'id', 'class', 'cssSelector' or 'text'",
  }),
}

export function validateCommandField(params: {
  commandName: string
  fieldName: string
  value: string
  mode?: FieldValidationMode
  allValues?: Record<string, string>
}): string | undefined {
  const { commandName, fieldName, value, mode = 'onChange', allValues } = params

  const byCommand = validators[commandName]
  const commandSpecificValidator = byCommand?.[fieldName]

  if (commandSpecificValidator) {
    return commandSpecificValidator(value, mode, allValues)
  }

  const commonValidator = commonFieldValidators[fieldName]
  if (commonValidator) {
    return commonValidator(value, mode, allValues)
  }

  return undefined
}
