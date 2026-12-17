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

import EventEmitter from 'events'
import { events } from '@seleniumhq/side-commons'
import { PlaybackTree } from './playback-tree'
import Callstack, { Caller } from './callstack'
import Variables from './variables'
import { WebDriverExecutor } from '.'
import { CommandShape, TestShape } from '@seleniumhq/side-model'
import { CommandNode, CommandType } from './playback-tree/command-node'
// import { interpolateString } from './preprocessors'

const EE = 'event-emitter'
const state = 'state'

export interface PlaybackConstructorArgs {
  baseUrl: string
  executor: WebDriverExecutor
  getTestByName: (name: string) => TestShape
  logger: Console
  options?: Partial<PlaybackConstructorOptions>
  variables: Variables
}
export interface PlaybackConstructorOptions {
  pauseOnExceptions: boolean
  ignoreBreakpoints: boolean
  delay: number
}

export interface ExtendedEventEmitter extends EventEmitter {
  emitCommandStateChange: (
    state: PlaybackEventShapes['COMMAND_STATE_CHANGED']
  ) => void
  emitControlFlowChange: (
    state: PlaybackEventShapes['CONTROL_FLOW_CHANGED']
  ) => void
}

export type RunningPromise = Promise<any>
export type VaguePromise = (v?: unknown) => void
export type VaguePromiseWrapper = {
  res: VaguePromise
  rej: VaguePromise
}

export interface PlayOptions {
  pauseImmediately?: boolean
  startingCommandIndex?: number
}

export type PlayTo = VaguePromiseWrapper & { command: string }

export default class Playback {
  constructor({
    baseUrl,
    executor,
    getTestByName,
    logger,
    options = {},
    variables,
  }: PlaybackConstructorArgs) {
    this.baseUrl = baseUrl
    this.executor = executor
    this.getTestByName = getTestByName
    this.logger = logger
    this.options = Object.assign(
      {
        pauseOnExceptions: false,
        ignoreBreakpoints: false,
        delay: 0,
      },
      options
    )
    this.variables = variables || new Variables()
    this[state] = {
      aborting: false,
      initialized: false,
      isPlaying: false,
      pausing: false,
      stopping: false,
    }
    // @ts-expect-error
    this[EE] = new EventEmitter()
    this[EE].emitCommandStateChange = (payload) => {
      this[state].lastSentCommandState = payload
      this[EE].emit(PlaybackEvents.COMMAND_STATE_CHANGED, payload)
    }
    this[EE].emitControlFlowChange = (payload) => {
      this[EE].emit(PlaybackEvents.CONTROL_FLOW_CHANGED, payload)
    }
    events.mergeEventEmitter(this, this[EE])
  }
  baseUrl: string
  executor: WebDriverExecutor
  getTestByName: PlaybackConstructorArgs['getTestByName']
  logger: Console
  options: PlaybackConstructorOptions
  variables: Variables;
  [state]: {
    aborting: boolean
    callstack?: Callstack
    exitCondition?: keyof typeof PlaybackStatesPriorities
    initialized: boolean
    isPlaying: boolean
    lastSentCommandState?: PlaybackEventShapes['COMMAND_STATE_CHANGED']
    pausing: boolean
    pausingResolve?: (v?: unknown) => void
    playPromise?: RunningPromise
    playTo?: PlayTo
    resumeResolve?: VaguePromise
    steps?: number
    stepPromise?: VaguePromiseWrapper
    stopping: boolean
  };
  [EE]: ExtendedEventEmitter
  initialized?: boolean
  commands?: CommandShape[]
  playbackTree?: PlaybackTree
  currentExecutingNode?: CommandNode

  async init() {
    await this.executor.init({
      baseUrl: this.baseUrl,
      logger: this.logger,
      variables: this.variables,
    })
    this[state].initialized = true
  }

  async step(steps = 1) {
    if (this[state].resumeResolve) {
      this[state].steps = steps
      const p = new Promise((res, rej) => {
        this[state].stepPromise = { res, rej }
      }).finally(() => {
        this[state].stepPromise = undefined
        this[state].steps = undefined
      })
      this._resume()
      await p
    } else {
      throw new Error("Can't step through a test that isn't paused")
    }
  }

  async pause({ graceful } = { graceful: false }) {
    this[state].pausing = true
    if (!graceful) {
      await this.executor.cancel()
    }
    this[state].isPlaying = false
    await new Promise((res) => {
      this[state].pausingResolve = res
    })
  }

  resume() {
    this[state].steps = undefined
    this._resume()
  }

  async cleanup() {
    this[EE].removeAllListeners()
    await this.executor.cleanup()
  }

  async _prepareToPlay() {
    this[EE].emit(PlaybackEvents.PLAYBACK_STATE_CHANGED, {
      state: PlaybackStates.PREPARATION,
    })
  }

  async _beforePlay() {
    if (this[state].isPlaying) {
      throw new Error(
        "Can't start playback while a different playback is running"
      )
    } else {
      await this.executor.executeHook('onBeforePlay', {
        driver: this.executor,
      })
      this[state].isPlaying = true
    }
  }

  _resume() {
    if (this[state].resumeResolve) {
      const r = this[state].resumeResolve as VaguePromise
      this[state].resumeResolve = undefined
      r()
      this[EE].emit(PlaybackEvents.PLAYBACK_STATE_CHANGED, {
        state: PlaybackStates.PLAYING,
      })
    }
  }
}

export interface PlaybackEventShapes {
  COMMAND_STATE_CHANGED: {
    id: string
    callstackIndex?: number
    command: CommandShape
    state: typeof CommandStates[keyof typeof CommandStates]
    message?: string
    error?: Error
  }
  PLAYBACK_STATE_CHANGED: {
    state: typeof PlaybackStates[keyof typeof PlaybackStates]
  }
  CALL_STACK_CHANGED: {
    change: typeof CallstackChange[keyof typeof CallstackChange]
    callee: TestShape
    caller: Caller
  }
  CONTROL_FLOW_CHANGED: {
    commandId: string
    type: typeof CommandType[]
    end: boolean
  }
}

export const PlaybackEvents = {
  COMMAND_STATE_CHANGED: 'command-state-changed',
  PLAYBACK_STATE_CHANGED: 'playback-state-changed',
  CALL_STACK_CHANGED: 'call-stack-changed',
  CONTROL_FLOW_CHANGED: 'control-flow-changed',
} as const

export const PlaybackStates = {
  PREPARATION: 'prep',
  PLAYING: 'playing',
  FINISHED: 'finished',
  FAILED: 'failed',
  ERRORED: 'errored',
  PAUSED: 'paused',
  BREAKPOINT: 'breakpoint',
  STOPPED: 'stopped',
  ABORTED: 'aborted',
} as const

export type PlaybackState = typeof PlaybackStates[keyof typeof PlaybackStates]

const PlaybackStatesPriorities = {
  [PlaybackStates.FINISHED]: 0,
  [PlaybackStates.FAILED]: 1,
  [PlaybackStates.ERRORED]: 2,
  [PlaybackStates.STOPPED]: 3,
  [PlaybackStates.ABORTED]: 4,
} as const

export const CommandStates = {
  EXECUTING: 'executing',
  PENDING: 'pending',
  SKIPPED: 'skipped',
  PASSED: 'passed',
  UNDETERMINED: 'undetermined',
  FAILED: 'failed',
  ERRORED: 'errored',
} as const

export type CommandState = typeof CommandStates[keyof typeof CommandStates]

export const CallstackChange = {
  CALLED: 'called',
  UNWINDED: 'unwinded',
} as const
