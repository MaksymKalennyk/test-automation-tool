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

const argTypes = {
  alertText: {
    name: 'alert text',
    description: 'Text to check in alert.',
    defaultValue: 'Text in alert',
  },

  attributeLocator: {
    name: 'attribute locator',
    description: `An element locator.`,
    defaultValue: 'change.thisLocator',
  },
  conditionalExpression: {
    name: 'conditional expression',
    description: `JavaScript expression that returns a boolean result for use 
    in control flow commands.`,
    defaultValue: 'true',
  },
  formLocator: {
    name: 'form locator',
    description: `An element locator for the form you want to submit.`,
    defaultValue: 'change.thisLocator',
  },
  handle: {
    name: 'window handle',
    description: `A handle representing a specific page (tab, or window).`,
    defaultValue: 'tab',
  },
  json: {
    name: 'json',
    description: `A string representation of a JavaScript object.`,
    defaultValue: '{}',
  },
  locator: {
    name: 'locator',
    description: 'An element locator.',
    defaultValue: 'change.thisLocator',
  },
  locatorOfDragDestinationObject: {
    name: 'locator of drag destination object',
    description: `The locator of an element whose location (e.g., the center-most 
    pixel within it) will be the point where locator of object to be dragged is 
    dropped`,
    defaultValue: 'change.thisLocator',
  },
  locatorOfObjectToBeDragged: {
    name: 'locator of object to be dragged',
    description: 'The locator of element to be dragged',
    defaultValue: 'change.thisLocator',
  },
  loopLimit: {
    name: 'loop limit',
    description: `Maximum number of times a looping control flow command can execute to protect against infinite loops.`,
    defaultValue: '2',
  },
  message: {
    name: 'message',
    description: 'The message to send.',
    defaultValue: 'The message to send.',
  },
  pattern: {
    name: 'text',
    description: `An exact string match.`,
    defaultValue: 'The text',
  },
  script: {
    name: 'script',
    description: 'The JavaScript snippet to run.',
    defaultValue: 'createMe.js',
  },
  webAlertAction: {
    name: 'action',
    description: `The alert action`,
    defaultValue: 'accept',
  },
  webAlertText: {
    name: 'text',
    description: `The text to input into alert`,
    defaultValue: 'Test',
  },
  webAlertTimeout: {
    name: 'timeout',
    description: `The timeout while waiting for the alert to appear.`,
    defaultValue: '1',
  },
  selectLocator: {
    name: 'select locator',
    description: 'An element locator identifying a drop-down menu.',
    defaultValue: 'change.thisLocator',
  },
  testCase: {
    name: 'test case',
    description: 'Test case name from the project.',
    defaultValue: 'Test case',
  },
  text: {
    name: 'text',
    description: 'The text to verify.',
    defaultValue: 'Text',
  },
  times: {
    name: 'times',
    description: `The number of attempts a times control flow loop will execute 
    the commands within its block.`,
    defaultValue: '2',
  },
  url: {
    name: 'url',
    description: 'The URL (may be relative or absolute).',
    defaultValue: 'https://testlum.com',
  },
  value: {
    name: 'value',
    description: 'The value that will be used.',
    defaultValue: 'some value',
  },
  variableName: {
    name: 'variable name',
    description: `The name of a variable.`,
    defaultValue: 'var',
  },
  variableNameOptional: {
    name: 'variable name',
    isOptional: true,
    description: `The name of a variable (without brackets). Used to either store 
    an expression's result in or reference for a check (e.g., with 'assert' or 
    'verify')`,
  },
  waitTime: {
    name: 'wait time',
    description: 'The amount of time to wait (in milliseconds).',
    defaultValue: '100',
  },
  xpath: {
    name: 'xpath',
    description: 'The xpath expression to evaluate.',
  },
  boolean: {
    name: 'boolean',
    description: 'Boolean type that can be true or false.',
    defaultValue: 'true',
  },
  locatorStrategy: {
    name: 'locator strategy',
    description:
      'The locator strategy that will be used. Default value is locatorId.',
    defaultValue: 'locatorId',
  },
  clickMethod: {
    name: 'click method',
    description:
      'The method to perform click. By default it will be done by Selenium.',
    defaultValue: 'selenium',
  },
  attributeName: {
    name: 'attribute name',
    description: 'The name of the element attribute.',
    defaultValue: 'id',
  },
  selectType: {
    name: 'select type',
    description:
      'The type of select that will be used. Can be select or deselect.',
    defaultValue: 'select',
  },
  selectBy: {
    name: 'select by',
    description: 'Select can be performed by index, value or text of element.',
    defaultValue: 'text',
  },
  waitUnit: {
    name: 'wait unit',
    description: 'Unit of wait command. Can be seconds or millis.',
    defaultValue: '1',
  },
  scrollType: {
    name: 'scroll type',
    description: 'Scroll type. Can be inner or page.',
    defaultValue: 'inner',
  },
  scrollDirection: {
    name: 'scroll direction',
    description:
      'Direction to perform scroll. Can be up or down. Default value is down.',
    defaultValue: 'down',
  },
  scrollMeasure: {
    name: 'scroll measure',
    description:
      'Measure for scroll. Can be pixel or percent. Default value is pixel.',
    defaultValue: 'pixel',
  },
  file: {
    name: 'file',
    description: 'Specific file which content will be used.',
    defaultValue: 'file.txt',
  },
  percentage: {
    name: 'percentage',
    description: 'Specific amount of percents that will be used.',
    defaultValue: '100',
  },
  navigateCommands: {
    name: 'navigate commands',
    description:
      'Commands that will determine navigate behaviour. Can be to, back or reload.',
    defaultValue: 'to',
  },
  tabIndex: {
    name: 'tab index',
    description: 'The index of the web tab.',
    defaultValue: '0',
  },
  index: {
    name: 'index',
    description: 'The index of the web element.',
    defaultValue: '0',
  },
  dbType: {
    name: 'db type',
    description:
      'Type of db that will be used. Can be POSTGRES, MYSQL, ORACLE, CLICKHOUSE.',
    defaultValue: 'POSTGRES',
  },
  alias: {
    name: 'alias',
    description: 'Alias of db or api that will be used.',
    defaultValue: 'DEFAULT',
  },
  length: {
    name: 'length',
    description: 'Specific length that will be used.',
    defaultValue: '10',
  },
  conditionName: {
    name: 'condition name',
    description: 'Name of condition that will be used.',
    defaultValue: 'generatedCondition',
  },
  variations: {
    name: 'variations',
    description: 'Variations file that will be used.',
    defaultValue: 'variations.csv',
  },
  scenario: {
    name: 'scenario',
    description: 'Scenario that will be included.',
    defaultValue: '/scenario',
  },
  apiAlias: {
    name: 'api alias',
    description: 'Alias that will be used for specific api.',
    defaultValue: 'DEFAULT',
  },
  credentials: {
    name: 'credentials',
    description: 'Credentials that will be used to log in.',
    defaultValue: 'credentials.json',
  },
  loginEndpoint: {
    name: 'login endpoint',
    description: 'Endpoint to log in into api.',
    defaultValue: '/login',
  },
  endpoint: {
    name: 'endpoint',
    description: 'Specific endpoint to send requests to.',
    defaultValue: '/endpoint',
  },
  code: {
    name: 'code',
    description: 'Response code.',
    defaultValue: '200',
  },
  headerName: {
    name: 'header name',
    description: 'Name of the header.',
  },
  data: {
    name: 'data',
    description: 'Data that will be used.',
  },
  param: {
    name: 'param',
    description: 'Param that will be used.',
  },
  contentType: {
    name: 'content type',
    description: 'Specific content type that will be used.',
  },
  storageName: {
    name: 'storage name',
    description: 'The name of the storage.',
  },
  routingKey: {
    name: 'routing key',
    description: 'Routing key for rmq.',
  },
  exchange: {
    name: 'exchange',
    description: 'Exchange for rmq.',
  },
  correlationId: {
    name: 'correlation id',
    description: 'Correlation id.',
  },
  queue: {
    name: 'queue',
    description: 'Queue.',
  },
  prefetchCount: {
    name: 'prefetch count',
    description: 'Prefetch count.',
  },
  timeoutMillis: {
    name: 'timeout millis',
    description: 'Timeout milliseconds.',
  },
  bucket: {
    name: 'bucket',
    description: 'S3 bucket.',
  },
  key: {
    name: 'key',
    description: 'S3 bucket key.',
  },
  delaySeconds: {
    name: 'delay seconds',
    description: 'Seconds to delay.',
  },
  messageDeduplicationId: {
    name: 'message deduplication id',
    description: 'Message deduplication id.',
  },
  messageGroupId: {
    name: 'message group id',
    description: 'Message group id.',
  },
  maxNumberOfMessages: {
    name: 'max number of messages',
    description: 'Maximum number of messages.',
  },
  visibilityTimeout: {
    name: 'visibility timeout',
    description: 'Timeout for visibility.',
    defaultValue: '100',
  },
  receiveRequestAttemptId: {
    name: 'receive request attempt id',
    description: 'Receive request attempt id.',
  },
  warningName: {
    name: 'warning name',
    description: 'Warning name.',
  },
  functionName: {
    name: 'function name',
    description: 'Name of the function.',
  },
  charset: {
    name: 'charset',
    description: 'Charset that will be used.',
  },
  comment: {
    name: 'comment',
    description: 'Comment.',
  },
  topic: {
    name: 'topic',
    description: 'Topic to subscribe.',
  },
  limit: {
    name: 'limit',
    description: 'Limit.',
  },
  format: {
    name: 'format',
    description: 'Date format pattern (e.g., yyyy-MM-dd HH:mm:ss).',
  },
  timezone: {
    name: 'timezone',
    description: 'Timezone ID (e.g., UTC, Europe/Kyiv).',
  },
  unit: {
    name: 'unit',
    description: 'Time unit for date shift (e.g., days, hours, minutes).',
  },
  recipientEmail: {
    name: 'recipient email',
    description: 'Email of message recipient.',
  },
  destinationPhoneNumber: {
    name: 'destination phone number',
    description: 'Destination phone number.',
  },
  locatorId: {
    name: 'locatorId',
    description: 'Unique locator identifier.',
  },
  swipeDirection: {
    name: 'swipe direction',
    description: 'Direction for swipe.',
    defaultValue: 'right',
  },
  swipeType: {
    name: 'swipe type',
    description: 'Type of swipe.',
    defaultValue: 'page',
  },
  condition: {
    name: 'condition',
    description:
      "Condition according to which this test step will or won't be executed.",
  },
  threshold: {
    name: 'threshold',
    description: 'Maximum execution time of the command.',
  },
  locatorFile: {
    name: 'locator file',
    description: 'Path to locator file.',
  },
  aiName: {
    name: 'ai name',
    description: `The name of variable where answer will be stored.`,
    defaultValue: 'defaultAiAnswerName',
  },
  prompt: {
    name: 'prompt',
    description: 'Prompt to execute',
    defaultValue: 'Some prompt',
  },
} as const

export type ArgTypes = typeof argTypes
export type ArgNames = ArgTypes[keyof ArgTypes]['name']
export interface ArgType {
  name: ArgNames
  description: string
  isOptional?: boolean
}

export default argTypes
