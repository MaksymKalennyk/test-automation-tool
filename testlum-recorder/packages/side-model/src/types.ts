/**
 * The shape of all the serialized bits in a SIDE file
 */

export interface CommandShape {
  id: string
  tagId?: string
  comment?: string
  command: string
  target?: string
  targets?: [string, string][]
  targetFallback?: [string, string][]
  value?: string
  values?: [string, string][]
  valueFallback?: [string, string][]
  locatorId?: string
  locatorFile?: string
  index?: string
  parentId?: string
  tags: CommandShape[]
  attributes: Attribute[]
  tabMetaInfo?: string
  elementScreenshotBase64?: string
  url?: string
}

export interface ScenarioShape {
  id?: number
  description?: string
  name: string
  filePath?: string
  locatorPath?: string
  jira?: string
  developer?: string
  link?: string
  scenarioTags?: string
  variations?: string
  active?: boolean
  onlyThis?: boolean
  tags: TagsShape[]
  sender: string
  timestamp: string
  url?: string
}

export interface TagsShape {
  id: string
  comment?: string
  command: string
  index: string
  parentIndex?: string
  value?: string
  tags: TagsShape[]
  attributes: Attribute[]
  locator: LocatorShape | null
}

export interface Attribute {
  name: string
  value: string
}

export interface LocatorShape {
  locatorFile: string
  locatorId: string
  values: string[]
  url?: string
}

export interface SnapshotTestShape {
  id: string
  snapshot: {
    commands: { [key: string]: '\n' }
    setupHooks: []
    teardownHooks: []
  }
}

export interface SnapshotShape {
  tests: SnapshotTestShape[]
  dependencies: { [key: string]: string }
  jest: {
    extraGlobals: string[]
  }
}

export interface SuiteShape {
  id: string
  name: string
  persistSession: boolean
  parallel: boolean
  timeout: number
  tests: string[]
}

export interface TestShape {
  id: string
  scenarioId?: number
  description?: string
  name: string
  jwt?: string
  filePath?: string
  locatorPath?: string
  variations?: string
  jira?: string
  developer?: string
  link?: string
  scenarioTags?: string
  active?: boolean
  onlyThis?: boolean
  commands: CommandShape[]
  url?: string
}

export interface UpdateObject {
  testShapes: TestShape[]
  deleted: string[]
}

export interface RecorderConfig {
  projectBasePath: string
  scenarioPath: string
  baseUrl: string
}

export interface RecordedLocator {
  fileName: string
  id: string
  values: string[]
  url: string
}

export interface RecordedCommandPayload {
  tagName: string
  comment?: string
  value?: string
  attributes?: Attribute[]
  locators?: RecordedLocator[]
  subTags?: RecordedCommandPayload[]
}

export interface ProjectShape {
  id: string
  version: '1.0' | '1.1' | '2.0' | '3.0'
  name: string
  url: string
  isAutoWaitEnabled: boolean
  isAssertionModeEnabled: boolean
  isCapturingElementScreenshotModeEnabled: boolean
  autoWaitTime: string
  urls: string[]
  delay?: number
  plugins: string[]
  tests: TestShape[]
  suites: SuiteShape[]
  snapshot: SnapshotShape
}
