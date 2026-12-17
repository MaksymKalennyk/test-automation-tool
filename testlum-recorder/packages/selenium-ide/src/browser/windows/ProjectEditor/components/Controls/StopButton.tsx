import StopIcon from '@mui/icons-material/Stop'
import IconButton from '@mui/material/IconButton'
import Tooltip from '@mui/material/Tooltip'
import React, { FC } from 'react'
import baseControlProps from './BaseProps'
import LocatorField from 'browser/windows/ProjectEditor/tabs/Tests/CommandFields/LocatorField'
import { ipcRenderer } from 'electron'

const StopButton: FC = () => (
  <Tooltip title="Stop" aria-label="stop">
    <IconButton
      {...baseControlProps}
      onClick={() => {
        window.sideAPI.playback.stop()
        ipcRenderer.send('set-is-assertion-mode-enabled', false)
        ipcRenderer.send('set-is-capturing-element-screenshot-mode-enabled', false)
        ipcRenderer.invoke('assert-config:cancel').catch(console.error)
        window.sideAPI.recorder.requestSelectElement(
          false, LocatorField.prototype
        )
      }}
    >
      <StopIcon />
    </IconButton>
  </Tooltip>
)

export default StopButton
