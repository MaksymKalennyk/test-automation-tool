import {
  CommandShape,
  CoreSessionData,
  ScenarioShape,
  TagsShape,
  TestShape,
} from '../types'
import { hasID } from './hasID'

let sendQueue: Promise<void> = Promise.resolve()

export const sendTest = (
  session: CoreSessionData,
  testId: string
): CoreSessionData => {
  const testIndex = resolveTestIndex(session, testId)
  if (testIndex < 0) {
    return session
  }

  const test = { ...session.project.tests[testIndex] }
  const url = session.project.url
  sendQueue = sendQueue
    .then(() => send(test, url))
    .catch((error) => {
      console.error('Failed to send recorded scenario update', error)
    })
  return session
}

function resolveTestIndex(session: CoreSessionData, testId: string): number {
  const byId = session.project.tests.findIndex(hasID(testId))
  if (byId >= 0) return byId
  if (!session.project.tests.length) return -1
  return 0
}

const send = async (test: TestShape, url: string) => {
  test.commands = test.commands
    .slice()
    .filter(
      (command: CommandShape) =>
        command?.parentId === undefined || command?.parentId === null
    )
  const scenario = mapTestToScenario(test, url)
  const body = JSON.stringify({
    body: { scenarios: [scenario], deletedScenarios: [] },
  })
  const response = await fetch('http://localhost:50000/scenario', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      // Authorization: 'Bearer ' + jwt,
    },
    body: body,
  })

  if (!response.ok) {
    throw new Error(`Error sending newInputCommand: ${response.statusText}`)
  }
}

export function mapTestToScenario(test: TestShape, url: string): ScenarioShape {
  return {
    id: test.scenarioId ? test.scenarioId : 0,
    active: true,
    description: test.description == '' ? undefined : test.description,
    filePath: test.filePath,
    jira: test.jira == '' ? undefined : test.jira,
    developer: test.developer == '' ? undefined : test.developer,
    link: test.link == '' ? undefined : test.link,
    variations: test.variations == '' ? undefined : test.variations,
    name: test.name,
    onlyThis: test.onlyThis,
    scenarioTags: test.scenarioTags == '' ? undefined : test.scenarioTags,
    sender: 'RECORDER',
    tags: test.commands ? mapCommandsToTags(test.commands, url) : [],
    timestamp: getFormattedTime(),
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
  'enter',
  'copy',
  'cut',
  'paste',
  'highlight',
  'tab',
  'webAlert',
  'byArea',
])

const shouldUseLocator = (command: CommandShape): boolean => {
  if (command.command === 'scroll') {
    const scrollType =
      command.attributes?.find((a) => a.name === 'type')?.value ?? 'inner'
    return scrollType === 'inner'
  }

  return !commandsWithoutLocator.has(command.command)
}

const deriveLocatorFileFromAttributes = (
  command: CommandShape
): string | undefined => {
  const locatorAttr = command?.attributes?.find((a) => a.name === 'locator')
  const value = locatorAttr?.value
  if (typeof value !== 'string' || value.length === 0) return undefined
  const dotIndex = value.indexOf('.')
  if (dotIndex <= 0) return undefined
  const baseName = value.slice(0, dotIndex)
  if (!baseName) return undefined
  return `${baseName}.xml`
}

function mapCommandsToTags(commands: CommandShape[], url: string): TagsShape[] {
  return commands.map((command: CommandShape) => {
    const hasLocatorFile =
      typeof command.locatorFile === 'string' && command.locatorFile.length > 0
    const resolvedLocatorFile = hasLocatorFile
      ? command.locatorFile
      : deriveLocatorFileFromAttributes(command)

    const commentAttr = command.attributes?.find((a) => a.name === 'comment')

    const valueAsTagContent = command.command === 'content'
    const valueAttr = valueAsTagContent
      ? command.attributes?.find((a) => a.name === 'value')
      : undefined
    const filteredAttributes = (command.attributes || []).filter((a) => {
      if (a.name === 'comment') return false
      if (a.name === 'value' && valueAsTagContent) return false
      return true
    })

    return {
      locator:
        (command?.attributes?.find((a) => a.name == 'locator') ||
          (command.targets && command.targets.length > 0) ||
          command.locatorId) &&
        shouldUseLocator(command) &&
        resolvedLocatorFile
          ? {
              locatorId: command.locatorId ? command.locatorId : '',
              locatorFile: resolvedLocatorFile,
              values: command.targets
                ? command.targets.map((value) => value[0])
                : [],
              url: command.url ? command.url : url,
            }
          : null,
      id: command.tagId ? command.tagId : '',
      index: command.id,
      parentIndex: command.parentId,
      comment: command.comment ?? commentAttr?.value,
      command: getTagCommandName(command),
      value: valueAttr?.value ?? command.value,
      tags: command.tags ? mapCommandsToTags(command.tags, url) : [],
      attributes: filteredAttributes,
    }
  })
}

function getFormattedTime(): string {
  const date = new Date()
  const year = date.getFullYear().toString().padStart(4, '0')
  const month = (date.getMonth() + 1).toString().padStart(2, '0') // Months are zero-indexed
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  const seconds = date.getSeconds().toString().padStart(2, '0')
  const milliseconds = date.getMilliseconds().toString().padStart(3, '0')
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}.${milliseconds}Z`
}

function getTagCommandName(command: CommandShape): string {
  if (command.command == 's3File') {
    return 'file'
  }

  if (command.command === 'browserTab') {
    return 'tab'
  }

  if (command.command === 'swipeElement') {
    return 'element'
  }
  if (command.command === 'swipePage') {
    return 'page'
  }

  if (command.command === 'webAlert') {
    return 'alert'
  }

  return command.command
}
