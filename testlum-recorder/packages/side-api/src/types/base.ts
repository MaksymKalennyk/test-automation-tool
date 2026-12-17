import { Attribute, ProjectShape } from '@seleniumhq/side-model'
import { Chrome } from '@seleniumhq/browser-info'
import { Browser } from '@seleniumhq/get-driver'
import { StateShape } from '../models/state'

export interface BrowserInfo extends Pick<Chrome.BrowserInfo, 'version'> {
  browser: Browser
}

export interface BrowsersInfo {
  browsers: BrowserInfo[]
  selected: BrowserInfo
}

export { StateShape } from '../models/state'

export type VariadicArgs = any[]

export type ApiHandler = (...args: any[]) => any
export type EmptyApiHandler = (...args: any[]) => void

export type ApiPromiseHandler = (...args: any[]) => PromiseLike<any>

export type ThenArg<T> = T extends PromiseLike<infer U> ? U : T

export interface ApiEntry {
  mutator?: (...args: any[]) => any
}

export interface ApiNamespace {
  [key: string]: ApiEntry
}

export interface BaseApi {
  [key: string]: ApiNamespace
}

export type GenericApiNamespace = {
  [key: string]: any
}

export type GenericApi = {
  [key: string]: GenericApiNamespace
}

export interface CoreSessionData {
  project: ProjectShape
  state: StateShape
}

export type RequestData<Type extends ApiHandler> = {
  params: Parameters<Type>
  result: Awaited<Promise<ReturnType<Type>>>
}
export type EventMutator<Type extends any> = (
  session: CoreSessionData,
  req: Type
) => CoreSessionData

export type DefaultRouteShape = () => Promise<void>

export type Mutator<Type extends ApiHandler = DefaultRouteShape> = (
  session: CoreSessionData,
  req: RequestData<Type>
) => CoreSessionData

export type ListenerFn<ARGS extends VariadicArgs, RESULT = void> = (
  ...args: ARGS
) => RESULT

export interface BaseListener<ARGS extends VariadicArgs, RESULT = void> {
  addListener: (listener: ListenerFn<ARGS>) => void
  hasListener: (listener: ListenerFn<ARGS>) => boolean
  dispatchEvent: ListenerFn<ARGS, RESULT[]>
  listeners: ListenerFn<ARGS>[]
  removeListener: (listener: ListenerFn<ARGS>) => void
}

export type EventListenerParams<LISTENER extends BaseListener<any>> =
  Parameters<Parameters<LISTENER['addListener']>[0]>

export type LocatorFields =
  | 'locatorId'
  | 'locatorFile'
  | 'target'
  | 'value'
  | 'conditionName'
  | 'spel'
  | 'clearCookiesAfterExecution'
  | 'clearLocalStorageByKey'
  | 'locator'
  | 'locatorStrategy'
  | 'method'
  | 'highlight'
  | 'pattern'
  | 'highlightDifference'
  | 'attributeName'
  | 'negative'
  | 'type'
  | 'by'
  | 'time'
  | 'unit'
  | 'direction'
  | 'measure'
  | 'attribute'
  | 'percentage'
  | 'file'
  | 'path'
  | 'command'
  | 'moveToEmptySpace'
  | 'toLocator'
  | 'toLocatorStrategy'
  | 'times'
  | 'index'
  | 'url'
  | 'varName'
  | 'scenario'
  | 'apiAlias'
  | 'credentials'
  | 'loginEndpoint'
  | 'alias'
  | 'endpoint'
  | 'code'
  | 'headerName'
  | 'data'
  | 'destinationPhoneNumber'
  | 'body'
  | 'paramName'
  | 'contentType'
  | 'pName'
  | 'storageName'
  | 'routingKey'
  | 'exchange'
  | 'correlationId'
  | 'headers'
  | 'queue'
  | 'prefetchCount'
  | 'percent'
  | 'quantity'
  | 'topic'
  | 'commit'
  | 'bucket'
  | 'charset'
  | 'comment'
  | 'condition'
  | 'threshold'
  | 'create'
  | 'delaySeconds'
  | 'destination'
  | 'disconnect'
  | 'functionName'
  | 'html'
  | 'key'
  | 'limit'
  | 'messageDeduplicationId'
  | 'messageGroupId'
  | 'sesMessage'
  | 'maxNumberOfMessages'
  | 'queryParam'
  | 'recipientEmail'
  | 'source'
  | 'subject'
  | 'sesText'
  | 'timeoutMillis'
  | 'visibilityTimeout'
  | 'variations'
  | 'warningName'
  | 'waitTimeSeconds'
  | 'websocketReceive'
  | 'websocketSend'
  | 'swipePage'
  | 'swipeElement'
  | 'action'
  | 'text'
  | 'timeout'
  | 'waitUntilVisible'
  | 'aiName'
  | 'prompt'
  | 'format'
  | 'timezone'
  | 'x'
  | 'y'
  | 'width'
  | 'height'

export interface RecordNewCommandInput {
  command: string
  target: string | [string, string][]
  value: string | [string, string][]
  parentId?: string
  id?: string
  attributes?: Attribute[]
  insertBeforeLastCommand?: boolean
  frameLocation?: string
  winHandleId?: string
  tabMetaInfo?: string
  locatorFile?: string
  elementScreenshotBase64?: string
  url?: string
  suppressHistory?: boolean
}
