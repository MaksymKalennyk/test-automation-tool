import {
  Attribute,
  CommandShape,
  RecordedCommandPayload,
  RecordedLocator,
} from '@seleniumhq/side-model'
import { camelCase } from 'lodash'

let sendQueue: Promise<void> = Promise.resolve()

export const sendAction = (command: CommandShape): void => {
  const payload = commandToPayload(command, process.env.PROJECT_BASE_URL ?? '')
  sendQueue = sendQueue
    .then(() => postAction(payload))
    .catch((err) => console.error('Failed to send action', err))
}

const postAction = async (payload: RecordedCommandPayload): Promise<void> => {
  const response = await fetch('http://localhost:50000/web/command', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  })
  if (!response.ok) {
    throw new Error(`Error sending action: ${response.statusText}`)
  }
}

export function extractReadableName(
  targets: [string, string][] | undefined
): string | undefined {
  return targets?.find(([v]) => v === 'readableName')?.[1]
}

function deriveLocatorId(command: CommandShape): string {
  if (command.locatorId) return command.locatorId
  const readableName = extractReadableName(command.targets)
  if (!readableName) return ''
  const camelCased = camelCase(readableName.toString().replace(' ', ''))
  return camelCased.replace(
    /([A-Z])([A-Z])/g,
    (_, first, second) => first.toLowerCase() + second
  )
}

function locatorFilePrefix(locatorFile: string): string {
  return locatorFile.replace(/\.xml$/i, '.')
}

// Commands that get a 'locator' attribute injected
const commandsNeedingLocatorAttr = new Set([
  'click',
  'doubleClick',
  'input',
  'dropDown',
  'hover',
  'clear',
  'present',
  'checked',
  'attribute',
  'scroll',
  'part',
])

const valueAsBodyCommands = new Set(['content', 'text'])

function buildLocatorAttrValue(
  locatorId: string,
  locatorFile: string | undefined
): string | undefined {
  if (!locatorFile || !locatorId) return undefined
  const prefix = locatorFilePrefix(locatorFile)
  return locatorId.includes('.') ? locatorId : `${prefix}${locatorId}`
}

export function buildComment(
  command: CommandShape,
  readableName: string | undefined
): string | undefined {
  const nameLabel = readableName
    ? ` ${readableName}`
    : command.locatorId
    ? ` ${command.locatorId}`
    : ''

  switch (command.command) {
    case 'click':
      return `Click${nameLabel}`
    case 'doubleClick':
      return `Double-click${nameLabel}`
    case 'hover':
      return `Hover over${nameLabel}`
    case 'input':
      return `Type text into${nameLabel}`
    case 'clear':
      return `Clear input${nameLabel}`
    case 'dropDown':
      return `Open dropdown${nameLabel}`
    case 'present':
      return `Verify${nameLabel} is present`
    case 'dragAndDrop':
      return 'Drag and drop'
    case 'switchToFrame': {
      if (readableName || command.locatorId) {
        return `Switch to frame${nameLabel}`
      }
      const indexAttr = command.attributes?.find(
        (a) => a.name === 'index'
      )?.value
      return indexAttr
        ? `Switch to frame (index ${indexAttr})`
        : 'Switch to frame'
    }
    case 'fromLocator':
      return undefined
    case 'wait': {
      const timeAttr = command.attributes?.find((a) => a.name === 'time')
      return timeAttr?.value
        ? `Wait ${timeAttr.value} seconds`
        : 'Wait for stability'
    }
    case 'webAlert': {
      const actionAttr = command.attributes?.find((a) => a.name === 'action')
      return actionAttr?.value
        ? `Handle browser alert (${actionAttr.value})`
        : 'Handle browser alert'
    }
    case 'scroll': {
      const direction = command.attributes?.find(
        (a) => a.name === 'direction'
      )?.value
      const value = command.attributes?.find((a) => a.name === 'value')?.value
      return direction && value
        ? `Scroll ${direction} by ${value} pixels`
        : `Scroll${nameLabel}`
    }
    case 'image':
      return `Compare image of ${
        readableName ?? command.locatorId ?? 'element'
      } element`
    case 'assert': {
      switch (command.tags?.[0]?.command) {
        case 'checked':
          return 'Verify element is checked'
        case 'attribute':
          return "Verify element's attribute value"
        case 'title':
          return 'Verify page title'
        case 'alert':
          return 'Verify text of the alert'
        case 'present':
        default:
          return 'Verify element is present'
      }
    }
    case 'checked':
      return `Verify${nameLabel} is checked`
    case 'attribute': {
      const attrName = command.attributes?.find((a) => a.name === 'name')?.value
      const namePart = readableName ?? command.locatorId ?? 'element'
      return attrName
        ? `Verify attribute ${attrName} of ${namePart}`
        : `Verify attribute of ${namePart}`
    }
    case 'title':
      return 'Verify page title'
    case 'alert':
      return 'Verify alert text'
    case 'hotKey':
      return 'Use keyboard shortcut'
    case 'oneValue':
    case 'fullScreen':
    case 'webFullScreen':
    case 'part':
    case 'byArea':
    case 'byLocator':
      return undefined
    default:
      if (hotKeyCommands.has(command.command)) {
        return `Use keyboard action: ${command.command}`
      }
      return `Run ${command.command}${nameLabel}`
  }
}

export function commandToPayload(
  command: CommandShape,
  baseUrl: string
): RecordedCommandPayload {
  const tagName = getTagCommandName(command)

  const effectiveTargets =
    command.command === 'dragAndDrop' && command.values?.length
      ? command.values
      : command.targets

  const readableName = extractReadableName(effectiveTargets)
  const locatorId = deriveLocatorId({
    ...command,
    targets: effectiveTargets,
    locatorId:
      command.command === 'dragAndDrop' ? undefined : command.locatorId,
  })
  const locatorFile = resolveLocatorFile(command)

  const hasLocatorData =
    shouldUseLocator(command) &&
    !!locatorFile &&
    !!(
      effectiveTargets?.length ||
      locatorId ||
      command.attributes?.some((a) => a.name === 'locator')
    )

  const locators: RecordedLocator[] | undefined = hasLocatorData
    ? [
        {
          fileName: locatorFile!,
          id: locatorId,
          values: (effectiveTargets ?? [])
            .filter(([v]) => v !== 'readableName')
            .map(([v]) => v),
          url: command.url ?? baseUrl,
        },
      ]
    : undefined

  const isValueBodyCommand = valueAsBodyCommands.has(command.command)

  const commentAttr = command.attributes?.find((a) => a.name === 'comment')
  const filteredAttributes: Attribute[] = (command.attributes ?? []).filter(
    (a) => a.name !== 'comment' && !(isValueBodyCommand && a.name === 'value')
  )

  if (command.command === 'navigate') {
    if (!filteredAttributes.some((a) => a.name === 'command')) {
      filteredAttributes.push({ name: 'command', value: 'to' })
    }
    if (!filteredAttributes.some((a) => a.name === 'path')) {
      const pathValue = (command as any).tabMetaInfo ?? ''
      filteredAttributes.push({ name: 'path', value: pathValue })
    }
  }

  if (command.command === 'browserTab') {
    const action = typeof command.target === 'string' ? command.target : ''
    const tabMeta = (command as any).tabMetaInfo ?? ''
    let subTagName: string
    let subTagAttr: Attribute

    if (action === 'new') {
      subTagName = 'open'
      subTagAttr = { name: 'url', value: tabMeta }
    } else if (action === 'close') {
      subTagName = 'close'
      subTagAttr = { name: 'index', value: tabMeta }
    } else if (action === 'switch') {
      subTagName = 'switch'
      subTagAttr = { name: 'index', value: tabMeta }
    } else {
      return { tagName: 'tab' }
    }

    const tabComment =
      action === 'new'
        ? `Open new tab with URL ${tabMeta}`
        : action === 'close'
        ? `Close tab with index ${tabMeta}`
        : `Switch to tab with index ${tabMeta}`

    return {
      tagName: 'tab',
      comment: command.comment ?? tabComment,
      subTags: [{ tagName: subTagName, attributes: [subTagAttr] }],
    }
  }

  if (
    command.command === 'input' &&
    command.value != null &&
    command.value !== ''
  ) {
    if (!filteredAttributes.some((a) => a.name === 'value')) {
      filteredAttributes.push({ name: 'value', value: String(command.value) })
    }
  }

  if (
    commandsNeedingLocatorAttr.has(command.command) &&
    !filteredAttributes.some((a) => a.name === 'locator')
  ) {
    const scrollType =
      command.attributes?.find((a) => a.name === 'type')?.value ?? 'inner'
    const needsLocator = command.command !== 'scroll' || scrollType === 'inner'

    if (needsLocator) {
      const locatorValue = buildLocatorAttrValue(locatorId, locatorFile)
      if (locatorValue) {
        filteredAttributes.push({ name: 'locator', value: locatorValue })
      }
    }
  }

  if (command.command === 'dragAndDrop') {
    const toLocatorAttrIndex = filteredAttributes.findIndex(
      (a) => a.name === 'toLocator'
    )
    if (toLocatorAttrIndex !== -1) {
      const resolved = buildLocatorAttrValue(locatorId, locatorFile)
      if (resolved) {
        filteredAttributes[toLocatorAttrIndex] = {
          name: 'toLocator',
          value: resolved,
        }
      }
    }
  }

  let payloadValue: string | undefined
  if (command.command === 'fromLocator') {
    payloadValue = buildLocatorAttrValue(locatorId, locatorFile) ?? undefined
  } else if (isValueBodyCommand) {
    const valueAttr = command.attributes?.find((a) => a.name === 'value')
    payloadValue =
      valueAttr?.value ??
      (command.value != null ? String(command.value) : undefined)
  }

  const comment = isValueBodyCommand
    ? undefined
    : command.comment ??
      commentAttr?.value ??
      buildComment(command, readableName)

  const subTags = command.tags?.length
    ? command.tags.map((t) => commandToPayload(t, baseUrl))
    : undefined

  return {
    tagName,
    ...(comment != null ? { comment } : {}),
    ...(payloadValue != null ? { value: payloadValue } : {}),
    ...(filteredAttributes.length ? { attributes: filteredAttributes } : {}),
    ...(locators ? { locators } : {}),
    ...(subTags ? { subTags } : {}),
  }
}

const commandsWithoutLocator = new Set([
  'oneValue',
  'assert',
  'browserTab',
  'navigate',
  'swipeElement',
  'switch',
  'open',
  'close',
  'image',
  'fullScreen',
  'hotKey',
  'space',
  'backSpace',
  'enter',
  'escape',
  'copy',
  'cut',
  'paste',
  'highlight',
  'tab',
  'webAlert',
  'byArea',
  'wait',
])

const hotKeyCommands = new Set([
  'space',
  'backSpace',
  'enter',
  'escape',
  'copy',
  'cut',
  'paste',
  'highlight',
  'tab',
])

function shouldUseLocator(command: CommandShape): boolean {
  if (command.command === 'scroll') {
    const scrollType =
      command.attributes?.find((a) => a.name === 'type')?.value ?? 'inner'
    return scrollType === 'inner'
  }
  return !commandsWithoutLocator.has(command.command)
}

function resolveLocatorFile(command: CommandShape): string | undefined {
  if (command.locatorFile) return command.locatorFile
  const locatorAttr = command.attributes?.find((a) => a.name === 'locator')
  const value = locatorAttr?.value
  if (typeof value !== 'string' || !value) return undefined
  const dotIndex = value.indexOf('.')
  if (dotIndex <= 0) return undefined
  return `${value.slice(0, dotIndex)}.xml`
}

function getTagCommandName(command: CommandShape): string {
  if (command.command === 's3File') return 'file'
  if (command.command === 'browserTab') return 'tab'
  if (command.command === 'swipeElement') return 'element'
  if (command.command === 'swipePage') return 'page'
  if (command.command === 'webAlert') return 'alert'
  return command.command
}
