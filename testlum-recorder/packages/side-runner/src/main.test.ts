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
import fs from 'fs'
import { globSync } from 'glob'
import { Configuration, Project } from './types'
import { ProjectShape } from '@seleniumhq/side-model'

const metadata = require('../package.json')

process.title = metadata.name

// Capture and show unhandled exceptions
process.on('unhandledRejection', function handleWarning(reason) {
  console.log('[PROCESS] Unhandled Promise Rejection')
  console.log('- - - - - - - - - - - - - - - - - - -')
  console.log(reason)
  console.log('- -')
})

process.on('uncaughtException', (error) => {
  console.error('Unhandled Error', error)
})

const configuration: Configuration = JSON.parse(
  process.env.SE_CONFIGURATION as string
)

if (configuration.retries > 0) {
  jest.retryTimes(configuration.retries)
}
// Jest timeout should be really far back, otherwise it will impede people
// When working right, we should close shop and detonate on our own much sooner
jest.setTimeout(60 * 60 * 1000) // 60 minutes before we just cut it off

const allMatchingProjects: Project[] = [
  ...configuration.projects.reduce((projects, project) => {
    globSync(project).forEach((p) => {
      projects.add(p)
    })
    return projects
  }, new Set<string>()),
].map((p) => {
  const project = JSON.parse(fs.readFileSync(p, 'utf8'))
  project.path = p
  return project
})

if (!allMatchingProjects.length) {
  throw new Error(
    'No matching projects found, supplied filepaths: ' +
      configuration.projects.join(', ')
  )
}

const projects = allMatchingProjects.filter((p: ProjectShape) => {
  const projectIsFound = Boolean(p)
  if (projectIsFound) {
    const hasSuites = p.suites.filter(
      (suite) =>
        suite.tests.length && new RegExp(configuration.filter).test(suite.name)
    ).length
    if (hasSuites) {
      return true
    }
    const hasTests = p.tests.filter((test) =>
      new RegExp(configuration.filter).test(test.name)
    ).length
    if (hasTests) {
      return true
    }
  }
  return false
})
if (!projects.length) {
  throw new Error(
    'No matching suites or tests found for filter in any projects, supplied filter: ' +
      configuration.filter
  )
}
