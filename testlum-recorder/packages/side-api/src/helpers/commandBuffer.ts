import { CommandShape } from '@seleniumhq/side-model'
import { randomUUID } from 'crypto'
import { sendAction } from './sendAction'

const containerCommands = new Set([
  'assert',
  'image',
  'dropDown',
  'switchToFrame',
  'hotKey',
  'dragAndDrop',
])

let pendingRoot: CommandShape | null = null
const commandIndex = new Map<string, CommandShape>()

let pendingTrailing: CommandShape[] = []

let lastDropDownLocator: Pick<
  CommandShape,
  'targets' | 'locatorId' | 'locatorFile' | 'url' | 'comment'
> | null = null

function rememberDropDownLocator(command: CommandShape): void {
  lastDropDownLocator = {
    targets: command.targets,
    locatorId: command.locatorId,
    locatorFile: command.locatorFile,
    url: command.url,
    comment: command.comment,
  }
}

function wrapOrphanOneValueAsDeselect(oneValue: CommandShape): CommandShape {
  const attributes = (oneValue.attributes ?? []).map((attr) =>
    attr.name === 'type' ? { ...attr, value: 'deselect' } : attr
  )
  if (!attributes.some((attr) => attr.name === 'type')) {
    attributes.push({ name: 'type', value: 'deselect' })
  }

  const parentId = randomUUID()
  const child: CommandShape = { ...oneValue, parentId, attributes }

  return {
    id: parentId,
    command: 'dropDown',
    target: '',
    value: '',
    targets: lastDropDownLocator?.targets,
    locatorId: lastDropDownLocator?.locatorId,
    locatorFile: lastDropDownLocator?.locatorFile,
    url: lastDropDownLocator?.url,
    comment: lastDropDownLocator?.comment,
    attributes: [],
    tags: [child],
  }
}

// Click commands are buffered briefly so a following dblclick can cancel them.
const CLICK_BUFFER_MS = 300
let pendingClickTimer: ReturnType<typeof setTimeout> | null = null
let pendingClickCommand: CommandShape | null = null

function flushPendingClick(): void {
  if (pendingClickTimer !== null) {
    clearTimeout(pendingClickTimer)
    pendingClickTimer = null
  }
  if (pendingClickCommand !== null) {
    const cmd = pendingClickCommand
    pendingClickCommand = null
    sendAction(cmd)
  }
}

export function cancelPendingClick(): void {
  if (pendingClickTimer !== null) {
    clearTimeout(pendingClickTimer)
    pendingClickTimer = null
    pendingClickCommand = null
  }
}

function indexCommand(command: CommandShape): void {
  commandIndex.set(command.id, command)
  command.tags?.forEach(indexCommand)
}

const ROOT_BUFFER_MS = 300
let pendingRootTimer: ReturnType<typeof setTimeout> | null = null

function scheduleRootFlush(): void {
  if (pendingRootTimer !== null) {
    clearTimeout(pendingRootTimer)
  }
  pendingRootTimer = setTimeout(() => {
    pendingRootTimer = null
    flushPending()
  }, ROOT_BUFFER_MS)
}

function flushPending(): void {
  if (pendingRootTimer !== null) {
    clearTimeout(pendingRootTimer)
    pendingRootTimer = null
  }
  if (pendingRoot) {
    sendAction(pendingRoot)
    pendingRoot = null
    commandIndex.clear()
    if (pendingTrailing.length) {
      const trailing = pendingTrailing
      pendingTrailing = []
      trailing.forEach(sendAction)
    }
  }
}

/**
 * Register commands to be sent right after the current buffered container root
 * flushes (after all its children have attached). No-op when no container is
 * pending, so a trailing wait/image is never emitted without its container.
 */
export function queueTrailingAfterContainer(commands: CommandShape[]): void {
  if (pendingRoot) {
    pendingTrailing.push(...commands)
  }
}

/**
 * Route a recorded command through the buffer.
 *
 * - If the command's parentId resolves to a buffered container → attach it
 *   as a child (subTag) so the pair is sent as one payload.
 * - If the command is itself a container → flush any prior pending root and
 *   start buffering this one.
 * - Otherwise → flush any pending root and send the command immediately.
 *
 * @param command  The fully-built CommandShape from the recorder handler.
 * @param webId    The current recording session's web-container ID. Commands
 *                 with this parentId are considered top-level.
 */
export function queueCommand(
  command: CommandShape,
  webId: string | null
): void {
  const parentId = command.parentId

  if (parentId && parentId !== webId) {
    const parent = commandIndex.get(parentId)
    if (parent) {
      parent.tags = parent.tags ?? []
      parent.tags.push(command)
      indexCommand(command)
      scheduleRootFlush()
      return
    }
  }

  if (containerCommands.has(command.command)) {
    flushPendingClick()
    flushPending()
    if (command.command === 'dropDown') {
      rememberDropDownLocator(command)
    }
    pendingRoot = command
    commandIndex.clear()
    indexCommand(command)
    scheduleRootFlush()
  } else if (command.command === 'click') {
    flushPendingClick()
    flushPending()
    pendingClickCommand = command
    pendingClickTimer = setTimeout(() => {
      pendingClickTimer = null
      const cmd = pendingClickCommand
      pendingClickCommand = null
      if (cmd) sendAction(cmd)
    }, CLICK_BUFFER_MS)
  } else if (command.command === 'oneValue') {
    flushPendingClick()
    flushPending()
    sendAction(wrapOrphanOneValueAsDeselect(command))
  } else {
    flushPendingClick()
    flushPending()
    sendAction(command)
  }
}

/**
 * Flush the buffer immediately. Must be called when the recording session
 * ends so the last buffered container command is not silently dropped.
 */
export function flushCommandBuffer(): void {
  flushPendingClick()
  flushPending()
}
