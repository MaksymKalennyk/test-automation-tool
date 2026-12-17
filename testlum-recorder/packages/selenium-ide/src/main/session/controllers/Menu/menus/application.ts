import { Menu } from 'electron'
import { Session } from 'main/types'
import { projectViewCommands } from './projectView'
import { platform } from 'os'
import { recordingConfigurationCommands } from './recordingConfiguration'

const applicationMenu = (session: Session) => async () => {
  const sessionData = await session.state.get()
  const isRecording = sessionData.state.status === 'recording'
  const recordingTopItemLabel = isRecording
    ? '👀 Recording'
    : '🚫 Recording Disabled'
  const recordingSubItemLabel = isRecording
    ? '🛑 Stop Recording'
    : '🎥 Start Recording'



  return Menu.buildFromTemplate([
    {
      label: 'Testlum Recorder',
      submenu: [
        { role: 'about' },
        { type: 'separator' },
        { role: 'services' },
        { type: 'separator' },
        { role: 'hide' },
        { role: 'hideOthers' },
        { role: 'unhide' },
        { type: 'separator' },
        {
          accelerator: platform() === 'win32' ? 'Alt+F4' : 'CommandOrControl+Q',
          label: 'Quit',
          click: async () => {
            await session.system.quit()
          },
        },
      ],
    },
    {
      label: '&View',
      submenu: await projectViewCommands(session)(),
    },
    {
      label: recordingTopItemLabel,
      submenu: [
        {
          label: recordingSubItemLabel,
          accelerator: 'CommandOrControl+Shift+R',
          click: async () => {
            if (isRecording) {
              await session.api.recorder.stop()
            } else {
              await session.api.recorder.start()
            }
          },
        },
      ],
    },
    {
      label: '⚙️ Recording Configuration',
      submenu: await recordingConfigurationCommands(session)(),
    },
  ])
}

export default applicationMenu
