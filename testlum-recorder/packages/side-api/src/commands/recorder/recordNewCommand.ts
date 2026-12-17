import { CommandShape } from '@seleniumhq/side-model'
import {
  CoreSessionData,
  Mutator,
  RecordNewCommandInput,
} from '../../types/base'
import { randomUUID } from 'crypto'
import * as process from 'node:process'
import { BrowserWindow } from 'electron'
import path from 'path'
import fs from 'fs'
import {
  queueCommand,
  queueTrailingAfterContainer,
} from '../../helpers/commandBuffer'

export type Shape = (
  cmd: RecordNewCommandInput
) => Promise<CommandShape[] | null>

const ignoreForWaitAndScreenshot = new Set([
  'oneValue',
  'fromLocator',
  'present',
  'open',
  'close',
  'switch',
  'space',
  'backSpace',
  'enter',
  'escape',
  'copy',
  'cut',
  'paste',
  'highlight',
  'tab',
  'image',
  'part',
  'assert',
  'dropDown',
  'switchToFrame',
  'dragAndDrop',
])

const containerAutoWaitCommands = new Set([
  'dropDown',
  'dragAndDrop',
  'assert',
  'hotKey',
  'image',
])

const captureAndStoreScreenshot = async (
  win: Electron.BrowserWindow,
  screenshotPath: string
): Promise<void> => {
  const maxAttempts = 5
  for (let attempt = 0; attempt < maxAttempts; attempt++) {
    if (win.isDestroyed()) {
      return
    }
    const image = await win.webContents.capturePage()
    if (!image.isEmpty()) {
      const resizedImage = image.resize({
        width: parseInt(process.env.SCREENSHOT_WIDTH ?? '1728', 10),
        height: parseInt(process.env.SCREENSHOT_HEIGHT ?? '992', 10),
      })
      const buffer = resizedImage.toPNG()
      if (buffer.length > 0) {
        fs.writeFileSync(screenshotPath, buffer)
        return
      }
    }
    await new Promise((resolve) => setTimeout(resolve, 200))
  }
  console.error(`Failed to capture non-empty screenshot: ${screenshotPath}`)
}

const captureScreenshotWithDelay = (
  win: Electron.BrowserWindow,
  screenshotPath: string
) => {
  const autoWaitTime = parseInt(process.env.AUTO_WAIT_TIME || '2', 10) * 1000
  setTimeout(() => {
    captureAndStoreScreenshot(win, screenshotPath).catch((error) => {
      console.error(`Error capturing screenshot: ${screenshotPath}`, error)
    })
  }, autoWaitTime)
}

const storeCapturedScreenshotInFile = (
  elementScreenshotBase64: string | undefined,
  screenshotPath: string
) => {
  if (!elementScreenshotBase64) return
  fs.writeFile(screenshotPath, elementScreenshotBase64, 'base64', (_err) => {})
}

function buildScenarioDir(): string {
  const scenarioPath = process.env.SCENARIO_PATH ?? ''
  return path.dirname(scenarioPath) + path.sep
}

export const mutator: Mutator<Shape> = (
  session: CoreSessionData,
  { params: [cmdInput], result }
) => {
  if (!result) return session

  if (cmdInput.command === 'image') {
    const scenarioDir = buildScenarioDir()
    const readableName = generateSingleReadableLocator(
      cmdInput.target as [string, string][]
    )
    const screenshotFileName = `image_${readableName}.png`
    const screenshotPath = path.join(scenarioDir, screenshotFileName)
    storeCapturedScreenshotInFile(
      cmdInput.elementScreenshotBase64,
      screenshotPath
    )
    const mainCmd = result[result.length - 1]
    if (mainCmd && !mainCmd.attributes?.find((a) => a.name === 'file')) {
      mainCmd.attributes = mainCmd.attributes ?? []
      mainCmd.attributes.push({ name: 'file', value: screenshotFileName })
    }
  }

  if (cmdInput.command === 'part') {
    const mainCmd = result[result.length - 1]
    if (mainCmd && !mainCmd.attributes?.find((a) => a.name === 'percentage')) {
      mainCmd.attributes = mainCmd.attributes ?? []
      mainCmd.attributes.push({
        name: 'percentage',
        value: process.env.SCREENSHOT_MATCH_PERCENTAGE ?? '95',
      })
    }
  }

  const commandsToSend: CommandShape[] = result.filter(
    (cmd) => !(cmd as any).historyOnly
  )

  const isAutoWaitEnabled = process.env.IS_AUTO_WAIT_ENABLED === 'true'
  const isAutoScreenshotEnabled =
    process.env.IS_AUTO_SCREENSHOT_ENABLED === 'true'

  const buildAutoCommands = (
    label: string,
    currentCommandsToSend: CommandShape[],
    id?: string
  ): CommandShape[] => {
    const commands: CommandShape[] = []

    const isSwitchToFramePresent = currentCommandsToSend.some(
      (c) => c.command === 'switchToFrame'
    )
    if (isAutoWaitEnabled) {
      const autoWaitTime = process.env.AUTO_WAIT_TIME || '2'
      commands.push({
        id: randomUUID(),
        command: 'wait',
        parentId: isSwitchToFramePresent
          ? currentCommandsToSend[0].id
          : undefined,
        comment: `Wait ${autoWaitTime} seconds for stability`,
        attributes: [
          { name: 'time', value: autoWaitTime },
          { name: 'unit', value: 'seconds' },
        ],
        tags: [],
      })
    }

    if (isAutoScreenshotEnabled) {
      const scenarioDir = buildScenarioDir()
      const win = BrowserWindow.getAllWindows().find(
        (w) => w.title !== 'Project Editor'
      )
      if (win) {
        if (!fs.existsSync(scenarioDir)) {
          fs.mkdirSync(scenarioDir, { recursive: true })
        }
        const screenshotFileName = `${label}_${id ?? randomUUID()}.png`
        captureScreenshotWithDelay(
          win,
          path.join(scenarioDir, screenshotFileName)
        )

        commands.push({
          id: randomUUID(),
          command: 'image',
          comment: 'Compare screenshot',
          parentId: isSwitchToFramePresent
            ? currentCommandsToSend[0].id
            : undefined,
          attributes: [
            { name: 'file', value: screenshotFileName },
            { name: 'highlightDifference', value: 'true' },
          ],
          tags: [
            {
              id: randomUUID(),
              command: 'fullScreen',
              attributes: [
                {
                  name: 'percentage',
                  value: process.env.SCREENSHOT_MATCH_PERCENTAGE ?? '95',
                },
              ],
              tags: [],
            },
          ],
        })
      }
    }

    return commands
  }

  const webId = (session.state.webId as string | null) ?? null

  if (containerAutoWaitCommands.has(cmdInput.command)) {
    commandsToSend.forEach((cmd) => queueCommand(cmd, webId))
    queueTrailingAfterContainer(
      buildAutoCommands(cmdInput.command, commandsToSend, cmdInput.id)
    )
    return session
  }

  if (!ignoreForWaitAndScreenshot.has(cmdInput.command)) {
    commandsToSend.push(
      ...buildAutoCommands(cmdInput.command, commandsToSend, cmdInput.id)
    )
  }
  commandsToSend.forEach((cmd) => queueCommand(cmd, webId))
  return session
}

function generateSingleReadableLocator(
  locatorArray: [string, string][]
): string {
  let readableName = randomUUID()
  if (locatorArray) {
    locatorArray.filter(([key, value]) => {
      if (key === 'readableName') {
        readableName = value
        return false
      }
      return true
    })
  }
  return readableName
}
