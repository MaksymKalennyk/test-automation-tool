// Licensed to the Software Freedom Conservancy (SFC) under one
// or more contributor license agreements.  See the NOTICE file
// distributed with this work for additional information
// regarding copyright ownership.  The SFC licenses this file
// to you under the Apache License, Version 2.0 (the
// "License"); you may not use this file except in compliance
// with the License.  You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.

import ArgTypes, { ArgType } from './ArgTypes'

export interface CommandType {
  name: string
  description: string
  target?: ArgType
  value?: ArgType
  clearCookiesAfterExecution?: ArgType
  clearLocalStorageByKey?: ArgType
  locator?: ArgType
  locatorStrategy?: ArgType
  method?: ArgType
  highlight?: ArgType
  attributeName?: ArgType
  negative?: ArgType
  type?: ArgType
  by?: ArgType
  time?: ArgType
  unit?: ArgType
  direction?: ArgType
  measure?: ArgType
  attribute?: ArgType
  percentage?: ArgType
  file?: ArgType
  path?: ArgType
  command?: ArgType
  moveToEmptySpace?: ArgType
  toLocator?: ArgType
  toLocatorStrategy?: ArgType
  times?: ArgType
  index?: ArgType
  url?: ArgType
  varName?: ArgType
  fileName?: ArgType
  dbType?: ArgType
  length?: ArgType
  pattern?: ArgType
  conditionName?: ArgType
  spel?: ArgType
  variations?: ArgType
  scenario?: ArgType
  apiAlias?: ArgType
  credentials?: ArgType
  loginEndpoint?: ArgType
  alias?: ArgType
  endpoint?: ArgType
  code?: ArgType
  headerName?: ArgType
  data?: ArgType
  body?: ArgType
  paramName?: ArgType
  contentType?: ArgType
  pName?: ArgType
  storageName?: ArgType
  routingKey?: ArgType
  exchange?: ArgType
  correlationId?: ArgType
  headers?: ArgType
  queue?: ArgType
  prefetchCount?: ArgType
  topic?: ArgType
  commit?: ArgType
  bucket?: ArgType
  charset?: ArgType
  comment?: ArgType
  create?: ArgType
  delaySeconds?: ArgType
  destination?: ArgType
  disconnect?: ArgType
  functionName?: ArgType
  html?: ArgType
  key?: ArgType
  limit?: ArgType
  messageDeduplicationId?: ArgType
  messageGroupId?: ArgType
  sesMessage?: ArgType
  maxNumberOfMessages?: ArgType
  queryParam?: ArgType
  recipientEmail?: ArgType
  source?: ArgType
  subject?: ArgType
  sesText?: ArgType
  timeoutMillis?: ArgType
  visibilityTimeout?: ArgType
  warningName?: ArgType
  waitTimeSeconds?: ArgType
  websocketReceive?: ArgType
  websocketSend?: ArgType
  swipeElement?: ArgType
  swipePage?: ArgType
  locatorId?: ArgType
  highlightDifference?: ArgType
  percent?: ArgType
  quantity?: ArgType
  destinationPhoneNumber?: ArgType
  threshold?: ArgType
  condition?: ArgType
  locatorFile?: ArgType
  action?: ArgType
  text?: ArgType
  timeout?: ArgType
  waitUntilVisible?: ArgType
  format?: ArgType
  timezone?: ArgType
  dateType?: ArgType
  aiName?: ArgType
  prompt?: ArgType
  x?: ArgType
  y?: ArgType
  width?: ArgType
  height?: ArgType
}

export interface CommandTypes {
  [key: string]: CommandType
}

export default {
  web: {
    name: 'web',
    description: `Add web tag for UI command recording.`,
    clearCookiesAfterExecution: ArgTypes.boolean,
    clearLocalStorageByKey: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  mobilebrowser: {
    name: 'mobilebrowser',
    description: `Add mobilebrowser tag for recording commands in mobile browser.`,
    clearCookiesAfterExecution: ArgTypes.boolean,
    clearLocalStorageByKey: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  native: {
    name: 'native',
    description: `Add native tag for testing native mobile apps.`,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  refresh: {
    name: 'refresh',
    description: `Add refresh tag for page refreshing in mobile app.`,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  webView: {
    name: 'webView',
    description: `Add webView tag to switch to web view from native mobile app.`,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  click: {
    name: 'click',
    description: 'Add click command.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    method: ArgTypes.clickMethod,
    highlight: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  swipe: {
    name: 'swipe',
    description: 'Add swipe command.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  swipePage: {
    name: 'swipePage',
    description: 'Add swipe page command.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
    direction: ArgTypes.swipeDirection,
    percent: ArgTypes.percentage,
    quantity: ArgTypes.value,
  },
  swipeElement: {
    name: 'swipeElement',
    description: 'Add swipe element command.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    direction: ArgTypes.swipeDirection,
    percent: ArgTypes.percentage,
    quantity: ArgTypes.value,
  },
  webAlert: {
    name: 'webAlert',
    description: 'Add alert command.',
    comment: ArgTypes.comment,
    action: ArgTypes.webAlertAction,
    text: ArgTypes.webAlertText,
    timeout: ArgTypes.webAlertTimeout,
    waitUntilVisible: ArgTypes.boolean,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  input: {
    name: 'input',
    description: 'Add input command.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    highlight: ArgTypes.boolean,
    value: ArgTypes.value,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //assert commands
  assert: {
    name: 'assert',
    description: 'Add assert block.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  attribute: {
    name: 'attribute',
    description: "Assert by any UI element's attribute.",
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    attributeName: ArgTypes.attributeName,
    negative: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  content: {
    name: 'content',
    description: 'Content that asserted.',
    value: ArgTypes.value,
  },
  title: {
    name: 'title',
    description: 'Assert by title of the page.',
    negative: ArgTypes.boolean,
  },
  equal: {
    name: 'equal',
    description: 'Assert that content is equal.',
  },
  notEqual: {
    name: 'notEqual',
    description: 'Assert that content is equal.',
  },
  alert: {
    name: 'alert',
    description: 'Verifies the presence and content of alert messages.',
    negative: ArgTypes.boolean,
  },
  text: {
    name: 'text',
    description: 'Text field.',
    value: ArgTypes.value,
    charset: ArgTypes.charset,
  },
  checked: {
    name: 'checked',
    description: 'Assert that UI element is checked.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    negative: ArgTypes.boolean,
  },
  present: {
    name: 'present',
    description: 'Assert that UI element is present.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    negative: ArgTypes.boolean,
    comment: ArgTypes.comment,
  },
  // dropDown
  dropDown: {
    name: 'dropDown',
    description: 'Command to select from the drop-down list menu.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  oneValue: {
    name: 'oneValue',
    description: 'Details for one value selection.',
    type: ArgTypes.selectType,
    by: ArgTypes.selectBy,
    value: ArgTypes.value,
  },
  allValues: {
    name: 'allValues',
    description: 'Details for all values selection.',
    type: ArgTypes.selectType,
  },
  //wait
  wait: {
    name: 'wait',
    description: 'Pause scenario execution for specified amount of time.',
    time: ArgTypes.waitTime,
    unit: ArgTypes.waitUnit,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  clickable: {
    name: 'clickable',
    description: 'Wait for element to become clickable.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
  },
  visible: {
    name: 'visible',
    description: 'Wait for element to become visible.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
  },
  //clear
  clear: {
    name: 'clear',
    description: 'Clear the field.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    highlight: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  scroll: {
    name: 'scroll',
    description:
      'Scroll content by percentage or pixels. Use type=page for viewport scroll and type=inner for element scroll.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    type: ArgTypes.scrollType,
    direction: ArgTypes.scrollDirection,
    measure: ArgTypes.scrollMeasure,
    value: ArgTypes.value,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  scrollTo: {
    name: 'scrollTo',
    description: 'Scroll to the element.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //image
  image: {
    name: 'image',
    description: 'Image comparison.',
    file: ArgTypes.file,
    highlightDifference: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  fullScreen: {
    name: 'fullScreen',
    description: 'Full screen image comparison.',
    percentage: ArgTypes.percentage,
  },
  exclude: {
    name: 'exclude',
    description:
      'Excluding element by locator from screenshot for image comparison.',
  },
  byLocator: {
    name: 'byLocator',
    description:
      'Excluding element by locator from screenshot for image comparison.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
  },
  byArea: {
    name: 'byArea',
    description:
      'Excluding element by area from screenshot for image comparison.',
    x: ArgTypes.length,
    y: ArgTypes.length,
    width: ArgTypes.length,
    height: ArgTypes.length,
  },
  picture: {
    name: 'picture',
    description: 'Compare image file by locator.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    attribute: ArgTypes.value,
  },
  part: {
    name: 'part',
    description:
      'Compare a part screenshot of the specific element by locator.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    percentage: ArgTypes.percentage,
  },
  //js
  javascript: {
    name: 'javascript',
    description: "Command to execute user's javascript commands.",
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  navigate: {
    name: 'navigate',
    description: 'Command to perform navigation on web page.',
    command: ArgTypes.navigateCommands,
    path: ArgTypes.url,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  hover: {
    name: 'hover',
    description: 'Command to perform hover action.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    moveToEmptySpace: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  switchToFrame: {
    name: 'switchToFrame',
    description: 'The command that allows you to work in another frame.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    index: ArgTypes.index,
    locatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //drag & drop
  dragAndDrop: {
    name: 'dragAndDrop',
    description:
      'Command that allows you to check by clicking on an object and dragging it to another location.',
    locatorFile: ArgTypes.locatorFile,
    toLocator: ArgTypes.locator,
    toLocatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  fromLocator: {
    name: 'fromLocator',
    description: 'Locator id of the element which you need to drag and drop.',
    value: ArgTypes.value,
  },
  fileName: {
    name: 'fileName',
    description: 'File which you need to drag and drop.',
    value: ArgTypes.value,
  },
  // hotkeys
  hotKey: {
    name: 'hotKey',
    description:
      'The command responsible for individual keys or their combinations.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  copy: {
    name: 'copy',
    description: 'Hotkey responsible for copy action.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  paste: {
    name: 'paste',
    description: 'Hotkey responsible for paste action.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  cut: {
    name: 'cut',
    description: 'Hotkey responsible for cut action.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  highlight: {
    name: 'highlight',
    description: 'Hotkey responsible for highlight action.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  tab: {
    name: 'tab',
    description: 'Hotkey responsible for tab key.',
    times: ArgTypes.times,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  enter: {
    name: 'enter',
    description: 'Hotkey responsible for enter key.',
    times: ArgTypes.times,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  backSpace: {
    name: 'backSpace',
    description: 'Hotkey responsible for backSpace key.',
    times: ArgTypes.times,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  escape: {
    name: 'escape',
    description: 'Hotkey responsible for escape key.',
    times: ArgTypes.times,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  space: {
    name: 'space',
    description: 'Hotkey responsible for space key.',
    times: ArgTypes.times,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //tab
  browserTab: {
    name: 'browserTab',
    description: 'Command to work with browser tabs.',
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  close: {
    name: 'close',
    description: 'Close tab action.',
    index: ArgTypes.tabIndex,
  },
  open: {
    name: 'open',
    description: 'Open tab action.',
    url: ArgTypes.url,
  },
  switch: {
    name: 'switch',
    description: 'Switch tab action.',
    index: ArgTypes.tabIndex,
  },
  // var
  var: {
    name: 'var',
    description: 'Command to start creation of variables.',
    varName: ArgTypes.variableName,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },

  file: {
    name: 'file',
    description: 'File that can be used in request or var creation.',
    fileName: ArgTypes.file,
    value: ArgTypes.value,
    contentType: ArgTypes.contentType,
    comment: ArgTypes.comment,
  },

  path: {
    name: 'path',
    description: 'Creating var from path.',
    value: ArgTypes.value,
  },

  constant: {
    name: 'constant',
    description: 'Constant for var creation.',
    value: ArgTypes.value,
  },
  expression: {
    name: 'expression',
    description: 'Creating var from expression.',
    value: ArgTypes.value,
  },
  sql: {
    name: 'sql',
    description: 'Sql request.',
    dbType: ArgTypes.dbType,
    alias: ArgTypes.alias,
  },
  query: {
    name: 'query',
    description: 'Query that will be executed.',
    value: ArgTypes.value,
  },
  generate: {
    name: 'generate',
    description: 'Generate var value with specific lenght.',
    length: ArgTypes.length,
  },
  date: {
    name: 'date',
    description: 'Date variable creation.',
    format: ArgTypes.format,
    timezone: ArgTypes.timezone,
  },
  now: {
    name: 'now',
    description: 'Current date and time.',
  },
  beforeNow: {
    name: 'beforeNow',
    description: 'Date in the past relative to now.',
    value: ArgTypes.value,
    unit: ArgTypes.unit,
  },
  afterNow: {
    name: 'afterNow',
    description: 'Date in the future relative to now.',
    value: ArgTypes.value,
    unit: ArgTypes.unit,
  },
  numeric: {
    name: 'numeric',
    description: 'Numeric generated var.',
  },
  alphabetic: {
    name: 'alphabetic',
    description: 'Alphabetic generated var.',
  },
  alphanumeric: {
    name: 'alphanumeric',
    description: 'Alphanumeric generated var.',
  },
  randomRegexp: {
    name: 'randomRegexp',
    description: 'Random generated var.',
    pattern: ArgTypes.pattern,
  },
  cookie: {
    name: 'cookie',
    description: 'Create var from cookie.',
  },
  url: {
    name: 'url',
    description: 'URL.',
  },
  dom: {
    name: 'dom',
    description: 'Create var from dom.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
  },
  element: {
    name: 'element',
    description: 'Var from element.',
  },

  condition: {
    name: 'condition',
    description:
      "Condition according to which this test step will or won't be executed.",
    conditionName: ArgTypes.conditionName,
    spel: ArgTypes.conditionalExpression,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },

  repeat: {
    name: 'repeat',
    description:
      'All commands inside this tag will be executed repeatedly for specified amount of times or with variations.',
    times: ArgTypes.times,
    variations: ArgTypes.variations,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  doubleClick: {
    name: 'doubleClick',
    description: 'Add doubleClick command.',
    locatorId: ArgTypes.locatorId,
    locatorFile: ArgTypes.locatorFile,
    locator: ArgTypes.locator,
    locatorStrategy: ArgTypes.locatorStrategy,
    highlight: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  // End of UI commands
  include: {
    name: 'include',
    description: 'Include commands from other scenario.',
    scenario: ArgTypes.scenario,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },

  auth: {
    name: 'auth',
    description: 'Allows to log in and send authenticated requests to API.',
    apiAlias: ArgTypes.apiAlias,
    credentials: ArgTypes.credentials,
    loginEndpoint: ArgTypes.loginEndpoint,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  // http
  http: {
    name: 'http',
    description: 'Command to send HTTP request.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  get: {
    name: 'get',
    description: 'GET method with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  response: {
    name: 'response',
    description: 'Expected response.',
    code: ArgTypes.code,
    file: ArgTypes.file,
  },
  header: {
    name: 'header',
    description: 'Header of API call.',
    headerName: ArgTypes.headerName,
    data: ArgTypes.data,
  },
  post: {
    name: 'post',
    description: 'POST method with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  body: {
    name: 'body',
    description: 'Body of request.',
  },
  param: {
    name: 'param',
    description: 'Param of request.',
    paramName: ArgTypes.param,
    data: ArgTypes.data,
  },
  multipart: {
    name: 'multipart',
    description: 'Multipart request.',
  },
  partParam: {
    name: 'partParam',
    description: 'Part param of multipart.',
    contentType: ArgTypes.contentType,
    paramName: ArgTypes.param,
    data: ArgTypes.data,
  },
  partFile: {
    name: 'partFile',
    description: 'Part file of multipart.',
    fileName: ArgTypes.file,
    contentType: ArgTypes.contentType,
    pName: ArgTypes.value,
  },
  from: {
    name: 'from',
    description: 'Specific file that content will be used.',
    file: ArgTypes.file,
  },
  raw: {
    name: 'raw',
    description: 'Raw data that will be used.',
    value: ArgTypes.value,
  },
  put: {
    name: 'put',
    description: 'PUT method with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  patch: {
    name: 'patch',
    description: 'PATCH method with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  delete: {
    name: 'delete',
    description: 'DELETE method with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  options: {
    name: 'options',
    description: 'Options with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  head: {
    name: 'head',
    description: 'Head with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  trace: {
    name: 'trace',
    description: 'Trace with specified endpoint.',
    endpoint: ArgTypes.endpoint,
  },
  //End of http

  migrate: {
    name: 'migrate',
    description: 'Allow to migrate data from patch to specific database.',
    storageName: ArgTypes.storageName,
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  dataset: {
    name: 'dataset',
    description: 'Dataset that will be migrated.',
    value: ArgTypes.value,
  },

  postgres: {
    name: 'postgres',
    description: 'Allows to interact with PostgreSQL.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  mysql: {
    name: 'mysql',
    description: 'Allows to interact with MySQL.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  oracle: {
    name: 'oracle',
    description: 'Allows to interact with OracleDB.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  mongo: {
    name: 'mongo',
    description: 'Allows to interact with MongoDB.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  redis: {
    name: 'redis',
    description: 'Allows to interact with Redis.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  command: {
    name: 'command',
    description: 'Command that will be executed.',
    value: ArgTypes.value,
  },
  arg: {
    name: 'arg',
    description: 'Argument field.',
    value: ArgTypes.value,
  },
  //rabbit
  rabbit: {
    name: 'rabbit',
    description: 'Allows to interact with RabbitMQ(rmq).',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  send: {
    name: 'send',
    description: 'Send message with rmq.',
    routingKey: ArgTypes.routingKey,
    exchange: ArgTypes.exchange,
    correlationId: ArgTypes.correlationId,
  },
  rmqBody: {
    name: 'rmq body',
    description: 'Body of rmq message.',
    value: ArgTypes.value,
  },
  headers: {
    name: 'headers',
    description: 'Headers of request.',
  },
  headerRMQ: {
    name: 'rmq header',
    description: 'Header for rmq.',
    headerName: ArgTypes.headerName,
    value: ArgTypes.value,
  },
  message: {
    name: 'message',
    description: 'Value of message that will be send.',
    value: ArgTypes.value,
  },
  receive: {
    name: 'receive',
    description: 'Receive rmq message.',
    queue: ArgTypes.queue,
    prefetchCount: ArgTypes.prefetchCount,
    timeoutMillis: ArgTypes.timeoutMillis,
    headers: ArgTypes.boolean,
  },
  //kafka
  kafka: {
    name: 'kafka',
    description: 'Allows to interact with Kafka.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  sendK: {
    name: 'send kafka',
    description: 'Sed Kafka message.',
    topic: ArgTypes.value,
    correlationId: ArgTypes.correlationId,
  },
  value: {
    name: 'value',
    description: 'Specify the value.',
    value: ArgTypes.value,
  },
  key: {
    name: 'key',
    description: 'Specify the key.',
    value: ArgTypes.value,
  },
  receiveK: {
    name: 'receive kafka',
    description: 'Receive Kafka message.',
    topic: ArgTypes.value,
    timeoutMillis: ArgTypes.timeoutMillis,
    headers: ArgTypes.boolean,
    commit: ArgTypes.boolean,
  },
  //s3
  s3: {
    name: 's3',
    description: 'Allows to interact with S3 storage.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  s3File: {
    name: 's3File',
    description: 'File on S3.',
    bucket: ArgTypes.bucket,
    key: ArgTypes.key,
    comment: ArgTypes.comment,
    threshold: ArgTypes.threshold,
    condition: ArgTypes.condition,
  },
  upload: {
    name: 'upload',
    description: 'Upload to S3.',
    value: ArgTypes.value,
  },
  download: {
    name: 'download',
    description: 'Download from S3.',
  },
  remove: {
    name: 'remove',
    description: 'Remove from S3.',
  },
  bucket: {
    name: 'bucket',
    description: 'S3 bucket.',
  },
  create: {
    name: 'create',
    description: 'Create on S3.',
    value: ArgTypes.value,
  },
  //sqs
  sqs: {
    name: 'sqs',
    description: 'Allows to interact with SQS.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  sendSqs: {
    name: 'sendSqs',
    description: 'Send to SQS.',
    queue: ArgTypes.queue,
    delaySeconds: ArgTypes.delaySeconds,
    messageDeduplicationId: ArgTypes.messageDeduplicationId,
    messageGroupId: ArgTypes.messageGroupId,
  },
  receiveSqs: {
    name: 'receiveSqs',
    description: 'Receive from SQS.',
    queue: ArgTypes.queue,
    maxNumberOfMessages: ArgTypes.maxNumberOfMessages,
    visibilityTimeout: ArgTypes.visibilityTimeout,
    waitTimeSeconds: ArgTypes.waitTime,
    receiveRequestAttemptId: ArgTypes.receiveRequestAttemptId,
  },
  clickhouse: {
    name: 'clickhouse',
    description: 'Allows to interact with Clickhouse.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  dynamo: {
    name: 'dynamo',
    description: 'Allows to interact with DynamoDB.',
    alias: ArgTypes.alias,
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //elasticsearch
  elasticsearch: {
    name: 'elasticsearch',
    description: 'Allows to interact with Elasticsearch.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  warning: {
    name: 'warning',
    description: 'Specify warning.',
    warningName: ArgTypes.warningName,
  },
  //lambda
  lambda: {
    name: 'lambda',
    description: 'Allows to interact with Lambda functions.',
    alias: ArgTypes.alias,
    functionName: ArgTypes.functionName,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //sendgrid
  sendgrid: {
    name: 'sendgrid',
    description: 'Allows to interact with Sendgrid.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  queryParam: {
    name: 'queryParam',
    description: 'Query param for Sendgrid.',
    key: ArgTypes.key,
    value: ArgTypes.value,
  },
  //ses
  ses: {
    name: 'ses',
    description: 'Allows to interact with SeS.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  destination: {
    name: 'destination',
    description: 'Specify destination for SeS.',
    value: ArgTypes.value,
  },
  source: {
    name: 'source',
    description: 'Specify source for SeS.',
    value: ArgTypes.value,
  },
  sesMessage: {
    name: 'ses message',
    description: 'SeS message.',
    value: ArgTypes.value,
  },
  html: {
    name: 'html',
    description: 'HTML element.',
    charset: ArgTypes.charset,
    value: ArgTypes.value,
  },
  sesText: {
    name: 'ses text',
    description: 'SeS text.',
    charset: ArgTypes.charset,
    value: ArgTypes.value,
  },
  //graphql
  graphql: {
    name: 'graphql',
    description: 'Allows to interact with GraphQL.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  //websocket
  websocket: {
    name: 'websocket',
    description: 'Allows to interact with Websockets.',
    alias: ArgTypes.alias,
    disconnect: ArgTypes.boolean,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  stomp: {
    name: 'stomp',
    description: 'Using STOMP protocol.',
  },
  subscribe: {
    name: 'subscribe',
    description: 'Subscribe to the topic.',
    comment: ArgTypes.comment,
    topic: ArgTypes.topic,
  },
  websocketSend: {
    name: 'websocketSend',
    description: 'Send via websocket connection.',
    comment: ArgTypes.comment,
    topic: ArgTypes.endpoint,
  },
  websocketReceive: {
    name: 'websocketReceive',
    description: 'Receive via websocket connection.',
    comment: ArgTypes.comment,
    topic: ArgTypes.topic,
    limit: ArgTypes.limit,
    timeoutMillis: ArgTypes.timeoutMillis,
  },
  shell: {
    name: 'shell',
    description: 'Allows to interact with shell scripts.',
    file: ArgTypes.file,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  shellFile: {
    name: 'shellFile',
    description: 'File that contains shell script.',
    value: ArgTypes.value,
  },
  shellCommand: {
    name: 'shellCommand',
    description: 'Shell command that will be performed.',
    value: ArgTypes.value,
  },
  smtp: {
    name: 'smtp',
    description: 'Allows to interact with SMTP.',
    alias: ArgTypes.alias,
    recipientEmail: ArgTypes.recipientEmail,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  subject: {
    name: 'subject',
    description: 'Subject of message.',
    value: ArgTypes.value,
    charset: ArgTypes.charset,
  },
  twilio: {
    name: 'twilio',
    description: 'Allows to interact with Twilio.',
    alias: ArgTypes.alias,
    destinationPhoneNumber: ArgTypes.destinationPhoneNumber,
    comment: ArgTypes.comment,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
  ai: {
    name: 'ai',
    description: 'Allows to interact with AI.',
    alias: ArgTypes.alias,
    comment: ArgTypes.comment,
    aiName: ArgTypes.aiName,
    prompt: ArgTypes.prompt,
    condition: ArgTypes.condition,
    threshold: ArgTypes.threshold,
  },
} as CommandTypes
