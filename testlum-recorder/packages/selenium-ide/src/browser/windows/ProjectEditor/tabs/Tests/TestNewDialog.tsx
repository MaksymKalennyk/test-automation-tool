import * as React from 'react'
import Button, {ButtonProps} from "@mui/material/Button";
import Dialog from '@mui/material/Dialog'
import DialogActions from '@mui/material/DialogActions'
import DialogContent from '@mui/material/DialogContent'
import TextField from '@mui/material/TextField'
import {CommandShape, ScenarioShape, TagsShape, TestShape} from "@seleniumhq/side-model";
import {randomUUID} from "crypto";
import Typography from "@mui/material/Typography";
import {styled} from "@mui/material";
import { useEffect, useState } from 'react'
import { ipcRenderer } from 'electron'

const {
  state: {setActiveTest: setSelected},
} = window.sideAPI

type CloseReason = 'Create' | 'Cancel'

export interface TestNewDialogProps {
  confirmNew: boolean
  setConfirmNew: React.Dispatch<React.SetStateAction<boolean>>
}

const isWindows = () => {
  return window.navigator.platform.toLowerCase().includes("win")
}

export function mapTestToScenario(test: TestShape): ScenarioShape {
  return {
    id: test.scenarioId ? test.scenarioId : 0,
    active: true,
    description: test.description,
    filePath: test.filePath,
    name: test.name,
    onlyThis: false,
    scenarioTags: test.scenarioTags,
    sender: 'RECORDER',
    tags: test.commands ? mapCommandsToTags(test.commands) : [],
    timestamp: new Date().toISOString(),
  }
}

function mapCommandsToTags(commands: CommandShape[]): TagsShape[] {
  return commands.map((command: CommandShape) => ({
    id: command.tagId ? command.tagId : '',
    index: command.id,
    parentIndex: command.parentId,
    comment: command.comment,
    command: command.command,
    value: command.value,
    tags: command.tags ? mapCommandsToTags(command.tags) : [],
    attributes: [],
    locator: command.locatorId
      ? {
        locatorId: command.locatorId ? command.locatorId : '',
        locatorFile: command.locatorFile ? command.locatorFile : '',
        values: command.targets
          ? command.targets.map((value) => value[0])
          : [],
        url: 'http://google.com'
      }
      : null,
  }))
}


const TestNewDialog: React.FC<TestNewDialogProps> = ({
                                                       confirmNew,
                                                       setConfirmNew,
                                                     }) => {
  const [testName, setTestName] = React.useState('')
  const [testNameError, setTestNameError] = useState(false)
  const [testPath, setTestPath] = React.useState('')
  const [testPathError, setTestPathError] = useState(false)
  const [testDescription, setTestDescription] = React.useState('')
  const [testDescriptionError, setTestDescriptionError] = useState(false)

  useEffect(() => {
    if (!testName) {
      setTestNameError(true);
    }

    if (!testPath) {
      setTestPathError(true);
    }

    if (!testDescription) {
      setTestDescriptionError(true);
    }
  }, []);

  const handleClose = async (value: CloseReason) => {
    handleTestNameChange(testName);
    handleTestPathChange(testPath, getResourceFolderName());
    handleTestDescriptionChange(testDescription);
    if (value === 'Create') {
      if (!(testNameError || testPathError || testDescriptionError)) {
        await createTest()
        setConfirmNew(false)
      }
    } else {
      setConfirmNew(false)
    }
  }

  const handleTestNameChange = (e: string) => {
    setTestName(e)
    if (e === '') {
      setTestNameError(true)
    } else {
      setTestNameError(false)
    }
  }

  const handleTestPathChange = (e: string, resourceFolderName: string) => {
    setTestPath(e);
    const regexString = isWindows()
      ? '^\\\\\\\\?[^\\\\]+\\\\(?:[^\\\\]+\\\\)*scenario\\.xml$'
      : `^\/${resourceFolderName}\/scenarios\/(?:[^/]+\/)*scenario\.xml$`
    const regExp = new RegExp(regexString)
    if (regExp.test(e)) {
      setTestPathError(false);
    } else {
      setTestPathError(true);
    }
  }

  const handleTestDescriptionChange = (e: string) => {
    setTestDescription(e);
    if (e.length < 10) {
      setTestDescriptionError(true);
    } else {
      setTestDescriptionError(false);
    }
  }

  // const onKeyDown = (event: React.KeyboardEvent<HTMLDivElement>): void => {
  //   // 'keypress' event misbehaves on mobile so we track 'Enter' key via 'keydown' event
  //   if (event.key === 'Enter') {
  //     event.preventDefault()
  //     event.stopPropagation()
  //     createTest()
  //     setConfirmNew(false)
  //   }
  // }

  const send = async (test: TestShape) => {
    test.commands = test.commands.filter(
      (command: CommandShape) =>
        command?.parentId === undefined || command?.parentId === null
    )
    const scenario = mapTestToScenario(test)
    const response = await fetch(
      'http://localhost:50000/scenario',
      {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          // Authorization: 'Bearer ' + jwt,
        },
        body: JSON.stringify({body: {scenarios: [scenario], deletedScenarios: []}}),
      }
    )

    if (!response.ok) {
      throw new Error(`Error sending newInputCommand: ${response.statusText}`)
    }
    // console.log(`Successfully sent scenario  ` + JSON.stringify(scenario))
  }

  const createTest = async () => {
    const locatorPath = createDefaultLocatorPath(testPath);
    const test: TestShape = {
      active: true,
      commands: [
        {
          id: randomUUID(),
          command: 'web',
          target: '',
          value: '',
          comment: 'Start web recording',
          attributes: [],
          tags: [],
        }
      ],
      description: testDescription,
      filePath: testPath,
      locatorPath: locatorPath,
      id: randomUUID(),
      jwt: process.env.JWT_TOKEN,
      name: testName,
      onlyThis: false,
      scenarioTags: 'web'
    }
    await window.sideAPI.tests.create(test)
    send(test)
    // console.log('activeTest is ' + activeTest)
    setSelected(test.id)
  }

  function createDefaultLocatorPath(testPath: string): string {
    const match = testPath.match(/^(.*?)[\\/](scenarios)/)

    let trimmedPath: string

    if (match) {
      trimmedPath = match[1]

      const slash = match[0].includes('/') ? '/' : '\\'

      console.log('sliced path ', trimmedPath)
      console.log('slash ', slash)

      const locatorPath = `${trimmedPath}${slash}locators${slash}pages${slash}`

      console.log('New Test locator path -> ', locatorPath)

      return locatorPath
    } else {
      console.log('scenarios not found')
    }

    return ''
  }

  function getResourceFolderName(): string {
    return ipcRenderer.sendSync('get-resource-folder-name')
  }

  const CustomButton = styled(Button)<ButtonProps>(({}) => ({
    alignItems: "center",
    justifyContent: "center",
    gap: "8px",
    width: "148px",
    height: "48px",
    borderRadius: "100px",
    textTransform: "capitalize",
  }));

  return (
    <Dialog open={confirmNew} onClose={handleClose} style={{zIndex: 99999, borderRadius: "20px"}}>
      <DialogContent>
        <Typography align="center" variant="h4" sx={{mb: "32px", mt: "32px"}}>Add new test</Typography>
        <TextField
          sx={{
            mb: "52px",
            height: "56px",
          }}
          required
          value={testName}
          error={testNameError}
          autoFocus
          fullWidth
          id="name"
          label="Test Name"
          margin="dense"
          onChange={(e) => handleTestNameChange(e.target.value)}
          // onKeyDown={onKeyDown}
          variant="outlined"
          helperText={'Please specify the new test name'}
        />
        <TextField
          sx={{
            mb: "52px",
            height: "56px",
          }}
          id="path"
          required
          value={testPath}
          error={testPathError}
          label={
            'New test scenario path'
          }
          margin="dense"
          onChange={(e) => handleTestPathChange(e.target.value, getResourceFolderName())}
          // onKeyDown={onKeyDown}
          variant="outlined"
          fullWidth
          helperText={
            testPathError
              ? (isWindows()
                  ? `Test path should be: \\${getResourceFolderName()}\\scenarios\\...\\scenario.xml`
                  : `Test path should be: /${getResourceFolderName()}/scenarios/.../scenario.xml`
              )
              : "Please specify the new test path"
          }
        />
        <TextField
          sx={{
            mb: "32px",
            height: "56px"
          }}
          fullWidth
          required
          value={testDescription}
          error={testDescriptionError}
          id="description"
          label="New test description"
          margin="dense"
          onChange={(e) => handleTestDescriptionChange(e.target.value)}
          // onKeyDown={onKeyDown}
          variant="outlined"
          helperText={
            testDescriptionError ? "Test description should be at least 10 characters length" : 'Please specify the new test description'
          }
        />
      </DialogContent>
      <DialogActions sx={{justifyContent: "center", mb: "32px"}}>
        <CustomButton
          variant="outlined" size="large" onClick={() => handleClose('Cancel')}>Cancel</CustomButton>
        <CustomButton
          variant="contained" size="large" onClick={() => handleClose('Create')}>Create</CustomButton>
      </DialogActions>
    </Dialog>
  )
}

export default TestNewDialog
