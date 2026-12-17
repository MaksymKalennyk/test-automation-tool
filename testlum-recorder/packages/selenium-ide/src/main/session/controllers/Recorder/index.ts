import { CommandShape,} from "@seleniumhq/side-model";
import {
  getActiveCommand,
} from '@seleniumhq/side-api/dist/helpers/getActiveData'
import {
  CoreSessionData,
  LocatorFields,
  RecordNewCommandInput
} from "@seleniumhq/side-api";
import { randomUUID } from 'crypto'
import BaseController from '../Base'

let globalFrameId: string | undefined = undefined;
let currentFrameLocationPath: string = 'root';

const normalizeFramePath = (path?: string) => (path ?? 'root').replace(/\\/g, '/');
const frameLocatorCache = new Map<string, {
  target: string;
  locator?: string;
  targets?: [string, string][];
  locatorId?: string;
  locatorFile?: string;
}>();

function resetFrameState() {
  currentFrameLocationPath = 'root';
  globalFrameId = undefined;
  frameLocatorCache.clear();
}

function camelFromReadableName(readableName: string): string {
  return readableName
    .trim()
    .split(/[^a-zA-Z0-9]+/)
    .filter(Boolean)
    .map((part, index) => (index ? part[0].toUpperCase() + part.slice(1) : part[0].toLowerCase() + part.slice(1)))
    .join('');
}

function buildFrameTraversal(targetFramePath: string, session: CoreSessionData): CommandShape[] {
  const absolutePath = normalizeFramePath(targetFramePath).replace(/^root\/?/, '');
  if (!absolutePath) return [];

  const pathIndices = absolutePath.split('/').filter(Boolean);
  let parentWebId = session.state.webId as string;
  const traversalCommands: CommandShape[] = [];

  let accumulatedPath = 'root';
  for (const indexPart of pathIndices) {
    accumulatedPath += `/${indexPart}`;
    const newCommandId = randomUUID();
    const cachedLocatorData = frameLocatorCache.get(accumulatedPath);

    if (cachedLocatorData?.locator) {
      traversalCommands.push({
        command: 'switchToFrame',
        id: newCommandId,
        parentId: parentWebId,
        target: cachedLocatorData.target,
        targets: cachedLocatorData.targets,
        locatorId: cachedLocatorData.locatorId,
        locatorFile: cachedLocatorData.locatorFile,
        tags: [],
        attributes: [{ name: 'locator', value: cachedLocatorData.locator }],
      } as CommandShape);
    } else {
      console.warn(
        `[recorder] switchToFrame: no locator cached for path "${accumulatedPath}", falling back to index=${indexPart}. ` +
        'Index-based frame selection may be unreliable if the DOM changes between recording and playback.'
      )
      traversalCommands.push({
        command: 'switchToFrame',
        id: newCommandId,
        parentId: parentWebId,
        target: `index=${indexPart}`,
        tags: [],
        attributes: [{ name: 'index', value: String(indexPart) }],
      });
    }
    parentWebId = newCommandId;
    globalFrameId = newCommandId;
  }
  return traversalCommands;
}

export default class RecorderController extends BaseController {
  windowIDs: number[] = []
  private frameDeletedListenerAdded = false

  async recordNewCommand(
    cmd: RecordNewCommandInput
  ): Promise<CommandShape[] | null> {
    const session = await this.session.state.get()
    // console.log("index.ts - session: ", session)
    if (session.state.status !== 'recording') {
      return null
    }
    if (session.state.webId === null) {
      session.state.webId = randomUUID()
    }

    if (
      cmd.command === 'navigate' ||
      cmd.command === 'open' ||
      cmd.command === 'openWindow' ||
      cmd.command === 'selectWindow' ||
      cmd.command === 'browserTab'
    ) {
      resetFrameState()
    }

    const generatedId = cmd.id ?? randomUUID();
    const isSwitchToFrameSelf = cmd.command === 'switchToFrame';

    const requestedFrameLocation = normalizeFramePath(cmd.frameLocation as string | undefined);

    if (requestedFrameLocation === 'root' && !isSwitchToFrameSelf) {
      currentFrameLocationPath = 'root';
      globalFrameId = undefined;
    }

    const isSameFramePath = normalizeFramePath(currentFrameLocationPath) === requestedFrameLocation;
    const needsFrameTraversal =
      !isSwitchToFrameSelf &&
      (!isSameFramePath || (requestedFrameLocation !== 'root' && !cmd.parentId));

    const mainCommand: CommandShape = {
      attributes: [],
      tags: [],
      ...cmd,
      id: generatedId,
      parentId: cmd.parentId ?? (isSwitchToFrameSelf ? session.state.webId : (globalFrameId ?? session.state.webId)),
      target: Array.isArray(cmd.target) ? cmd.target[0][0] : (cmd.target as any),
      targets: Array.isArray(cmd.target) ? (cmd.target as any) : [[cmd.target as any, '']],
      value: Array.isArray(cmd.value) ? cmd.value[0][0] : (cmd.value as any),
      values: Array.isArray(cmd.value) ? (cmd.value as [string, string][]) : undefined,
    };

    if (isSwitchToFrameSelf) {
      if (isSameFramePath && requestedFrameLocation !== 'root' && globalFrameId) {
        return [];
      }

      globalFrameId = generatedId;
      currentFrameLocationPath = requestedFrameLocation;

      let locatorId: string | undefined = (mainCommand as any).locatorId;

      if (!locatorId && Array.isArray(mainCommand.targets)) {
        const readableNameEntry = mainCommand.targets.find(([key]) => key === 'readableName');
        if (readableNameEntry && readableNameEntry[1]) {
          locatorId = camelFromReadableName(String(readableNameEntry[1]));
        }
      }

      const indexAttribute = (mainCommand.attributes ?? []).find(attr => attr.name === 'index')?.value;
      const indexTargetMatch = (typeof mainCommand.target === 'string' && /^index=\d+$/.test(mainCommand.target.trim()))
        ? mainCommand.target.trim().slice('index='.length)
        : undefined;
      const indexValue = indexAttribute ?? indexTargetMatch;

      if (locatorId) {
        (mainCommand as any).locatorId = locatorId;
        const locatorFile: string | undefined = (mainCommand as any).locatorFile;
        let fileBaseName = 'default';
        if (locatorFile) {
          fileBaseName = locatorFile.startsWith('/')
            ? locatorFile.match(/\/([^/]+)\.xml$/)?.[1] ?? 'default'
            : locatorFile.replace(/\.xml$/, '');
        }

        const finalLocatorValue = locatorId.includes('.') ? locatorId : `${fileBaseName}.${locatorId}`;

        const attributes = mainCommand.attributes ?? (mainCommand.attributes = []);
        if (!attributes.some(attr => attr.name === 'locator')) {
          attributes.push({ name: 'locator', value: finalLocatorValue });
        }

        mainCommand.attributes = (mainCommand.attributes ?? []).filter(attr => attr.name !== 'index');

        if (typeof mainCommand.target === 'string' && /^index=\d+$/.test(mainCommand.target)) {
          mainCommand.target = '';
        }

        const allTargets = mainCommand.targets as [string, string][] | undefined;
        const targetString =
          allTargets?.find(([v]) => v !== 'readableName' && !v.startsWith('index='))?.[0] ??
          String(mainCommand.target ?? '');
        frameLocatorCache.set(requestedFrameLocation, {
          target: targetString,
          locator: finalLocatorValue,
          targets: allTargets,
          locatorId: locatorId,
          locatorFile: locatorFile ?? undefined,
        });

      } else if (indexValue != null) {
        delete (mainCommand as any).locatorFile;
        const normalizedIndexTarget = `index=${indexValue}`;
        mainCommand.target = normalizedIndexTarget;
        mainCommand.targets = [[normalizedIndexTarget, 'index']];

        const attributes = mainCommand.attributes ?? (mainCommand.attributes = []);
        if (!attributes.some(attr => attr.name === 'index')) {
          attributes.push({ name: 'index', value: String(indexValue) });
        }
      }

      return [{ ...mainCommand, historyOnly: true } as CommandShape];
    }

    const commandsToReturn: CommandShape[] = [];
    if (needsFrameTraversal) {
      const traversalCommands = buildFrameTraversal(requestedFrameLocation, session);
      if (traversalCommands.length) {
        currentFrameLocationPath = requestedFrameLocation;
        globalFrameId = traversalCommands[traversalCommands.length - 1].id;
      }
      commandsToReturn.push(...traversalCommands);
    }

    if (!isSwitchToFrameSelf && globalFrameId && !cmd.parentId) {
      mainCommand.parentId = globalFrameId;
    }

    commandsToReturn.push(mainCommand);
    return commandsToReturn;
  }

  resetFrameContext() {
    resetFrameState()
  }

  async requestHighlightElement(fieldName: LocatorFields) {
    const activeCommand = getActiveCommand(await this.session.state.get())
    this.session.api.recorder.onHighlightElement.dispatchEvent(
      activeCommand['attributes'].find((a) => a.name === fieldName)?.value as string
    )
  }

  async handleNewWindow(_details: Electron.HandlerDetails) {
    const session = await this.session.state.get()
    if (session.state.status !== 'recording') return
  }

  async requestSelectElement(activate: boolean, fieldName: LocatorFields) {
    this.session.windows.getLastPlaybackWindow().focus()
    this.session.api.recorder.onRequestSelectElement.dispatchEvent(
      activate,
      fieldName
    )
  }

  async requestHighlightMode(activate: boolean, highlightCoveredElements: boolean) {
    this.session.windows.getLastPlaybackWindow().focus()
    this.session.api.recorder.onRequestHighlightMode.dispatchEvent(
      activate, highlightCoveredElements
    );
  }

  async requestElementAt(x: number, y: number) {
    const results =
      await this.session.api.recorder.onRequestElementAt.dispatchEventAsync(
        x,
        y
      )
    const allResults = results.flat().flat().filter(Boolean);
    if (allResults.length) {
      return allResults[0]
    }
  }

  async getWinHandleId(): Promise<string> {
    // const session = await this.session.state.get()
    // const activeTest = getActiveTest(session)
    // const activeIndex = getActiveCommandIndex(session)

    // if (activeIndex > -1) {
    //   const commands = activeTest.commands
    //   for (let i = activeIndex; i >= 0; i--) {
    //     let item = commands[i]
    //
    //     if (item.command == 'selectWindow') {
    //       let target = item.target as string
    //       return target.substring('handle=${'.length, target.length - 1)
    //     }
    //   }
    // }
    return 'root'
  }

  async getFrameLocation(event: Electron.IpcMainEvent): Promise<string> {
    let frameLocation = 'root'
    let activeFrame = event.senderFrame
    let pathParts = []
    while (activeFrame.parent) {
      const frameIndex = activeFrame.parent.frames.indexOf(activeFrame)
      pathParts.push(frameIndex)
      activeFrame = activeFrame.parent
    }
    pathParts.push(frameLocation)
    frameLocation = pathParts.reverse().join('/')
    return frameLocation
  }

  async start(): Promise<string | null> {
    if (this.session.projects.project.tests.length === 0) {
      const webCommandId = randomUUID()
      const fallbackTest = {
        id: randomUUID(),
        name: 'Recorded Scenario',
        description: 'Auto-created scenario for recorder',
        filePath: 'scenarios/scenario.xml',
        locatorPath: 'locators/default.xml',
        url: process.env.PROJECT_BASE_URL ?? this.session.projects.project.url,
        commands: [
          {
            id: webCommandId,
            command: 'web',
            target: '',
            value: '',
            comment: 'Start web recording',
            attributes: [],
            tags: [],
          },
        ],
      }
      this.session.projects.project.tests = [fallbackTest as any]
      if (this.session.projects.project.suites?.length) {
        this.session.projects.project.suites[0].tests = [fallbackTest.id]
      }
      this.session.state.state.activeTestID = fallbackTest.id
      this.session.state.state.activeTestPath = fallbackTest.filePath
      this.session.state.state.webId = webCommandId
      this.session.state.state.editor.selectedCommandIndexes = [0]
    }

    const stateAtStart = await this.session.state.get()
    const currentActiveTestId = stateAtStart.state.activeTestID
    if (
      !stateAtStart.project.tests.some((test) => test.id === currentActiveTestId)
    ) {
      const firstTest = stateAtStart.project.tests[0]
      if (firstTest) {
        this.session.state.state.activeTestID = firstTest.id
        this.session.state.state.activeTestPath = firstTest.filePath ?? ''
        this.session.state.state.editor.selectedCommandIndexes = [0]
      }
    }
    this.session.state.state.status = 'recording'
    await this.session.api.recorder.onRecordingStarted.dispatchEvent()

    if (!this.frameDeletedListenerAdded) {
      this.session.api.recorder.onFrameDeleted.addListener(async () => {
        resetFrameState()
        await this.session.api.recorder.onRecordingStarted.dispatchEvent()
      })
      this.frameDeletedListenerAdded = true
    }

    let playbackWindow = await this.session.windows.getLastPlaybackWindow()
    if (!playbackWindow) {
      await this.session.windows.openPlaybackWindow()
      playbackWindow = await this.session.windows.getLastPlaybackWindow()
    }

    if (!playbackWindow) {
      return randomUUID()
    }

    const playbackURL = playbackWindow.webContents.getURL()
    const isInitializedUrl =
      !!playbackURL &&
      !playbackURL.startsWith('file://') &&
      playbackURL !== 'about:blank'

    if (!isInitializedUrl) {
      const state = await this.session.state.get()
      const currentCommand = getActiveCommand(state)
      if (currentCommand.command === 'navigate') {
        const url = new URL(currentCommand.target as string, state.project.url)
        playbackWindow.webContents.loadURL(url.toString())
      } else {
        const fallbackUrl = process.env.PROJECT_BASE_URL ?? `${state.project.url}/`
        playbackWindow.webContents.loadURL(fallbackUrl)
        return randomUUID()
      }
    }

    playbackWindow.focus()
    return null
  }
  async stop() {
    this.session.state.state.status = 'idle'
  }
}
