import { StateShape } from '@seleniumhq/side-api'
import React, { FC, useEffect, useState } from 'react'
// import PlayButton from '../../components/Controls/PlayButton'
import RecordButton from '../../components/Controls/RecordButton'
import StopButton from '../../components/Controls/StopButton'
import LocatorField from 'browser/windows/ProjectEditor/tabs/Tests/CommandFields/LocatorField'
import { ipcRenderer } from 'electron'
import IconButton from '@mui/material/IconButton'
import RecordingActionsMenu from 'browser/windows/ProjectEditor/tabs/Tests/RecordingActions'
import { ListItemText, Menu, MenuItem } from '@mui/material'
// import PauseButton from '../../components/Controls/PauseButton'
// import PlayListButton from '../../components/Controls/PlayListButton'

export interface TestControlsProps {
  state: StateShape
}

const TestControls: FC<TestControlsProps> = ({ state }) => {
  const [isAssertionModeEnabled, setIsAssertionModeEnabled] = useState(false)
  const [isAssertButtonDisabled, setIsAssertButtonDisabled] = useState(false)

  const [
    isCapturingElementScreenshotEnabled,
    setIsCapturingElementScreenshotEnabled,
  ] = useState(false)
  const [
    isCapturingElementScreenshotButtonDisabled,
    setIsCapturingElementScreenshotButtonDisabled,
  ] = useState(false)

  const [isHighlightingModeEnabled, setIsHighlightingModeEnabled] =
    useState(false)
  const [
    isHighlightingModeButtonDisabled,
    setIsHighlightingModeButtonDisabled,
  ] = useState(false)

  const [shouldHighlightCoveredElements, setShouldHighlightCoveredElements] =
    useState(false)

  const [highlightMenuAnchor, setHighlightMenuAnchor] = React.useState(null)
  const isHighlightMenuOpen = Boolean(highlightMenuAnchor)
  const handleOpen = (event: any) => setHighlightMenuAnchor(event.currentTarget)
  const handleClose = () => setHighlightMenuAnchor(null)

  useEffect(() => {
    const updateAssertionModeStatus = (
      _event: any,
      isEnabled: boolean | ((prevState: boolean) => boolean)
    ) => {
      setIsAssertionModeEnabled(isEnabled)
    }

    ipcRenderer.on('assertion-mode-status-updated', updateAssertionModeStatus)

    ipcRenderer.send('get-is-assertion-mode-enabled')

    return () => {
      ipcRenderer.removeListener(
        'assertion-mode-status-updated',
        updateAssertionModeStatus
      )
    }
  }, [])

  useEffect(() => {
    const updateCapturingElementScreenshotModeStatus = (
      _event: any,
      isEnabled: boolean | ((prevState: boolean) => boolean)
    ) => {
      setIsCapturingElementScreenshotEnabled(isEnabled)
    }

    ipcRenderer.on(
      'capturing-element-screenshot-mode-status-updated',
      updateCapturingElementScreenshotModeStatus
    )

    ipcRenderer.send('get-is-capturing-element-screenshot-mode-enabled')

    return () => {
      ipcRenderer.removeListener(
        'capturing-element-screenshot-mode-status-updated',
        updateCapturingElementScreenshotModeStatus
      )
    }
  }, [])

  useEffect(() => {
    const updateHighlightingModeStatus = (
      _event: any,
      isEnabled: boolean | ((prevState: boolean) => boolean),
      shouldHighlightCoveredElements:
        | boolean
        | ((prevState: boolean) => boolean)
    ) => {
      setIsHighlightingModeEnabled(isEnabled)
      setShouldHighlightCoveredElements(shouldHighlightCoveredElements)
    }

    ipcRenderer.on(
      'highlight-mode-status-updated',
      updateHighlightingModeStatus
    )

    ipcRenderer.send('get-is-highlighting-mode-enabled')

    return () => {
      ipcRenderer.removeListener(
        'highlight-mode-status-updated',
        updateHighlightingModeStatus
      )
    }
  }, [])

  const handleAssertButtonClick = () => {
    setIsAssertButtonDisabled(true)

    if (isCapturingElementScreenshotEnabled) {
      window.sideAPI.recorder.requestSelectElement(false, LocatorField.prototype)
      setIsCapturingElementScreenshotEnabled(false)
      ipcRenderer.send('set-is-capturing-element-screenshot-mode-enabled', false)
    }
    ipcRenderer.invoke('assert-config:open').catch(console.error)

    setTimeout(() => {
      setIsAssertButtonDisabled(false)
    }, 500)
  }

  const handleCapturingElementScreenshotButtonClick = () => {
    setIsCapturingElementScreenshotButtonDisabled(true)

    if (!isCapturingElementScreenshotEnabled) {
      if (isAssertionModeEnabled) {
        window.sideAPI.recorder.requestSelectElement(
          false,
          LocatorField.prototype
        )
        setIsAssertionModeEnabled(false)
        ipcRenderer.send('set-is-assertion-mode-enabled', false)
      }

      setIsCapturingElementScreenshotEnabled(true)
      ipcRenderer.send('set-is-capturing-element-screenshot-mode-enabled', true)
      window.sideAPI.recorder.requestSelectElement(true, LocatorField.prototype)
    } else {
      setIsCapturingElementScreenshotEnabled(false)
      ipcRenderer.send(
        'set-is-capturing-element-screenshot-mode-enabled',
        false
      )
      window.sideAPI.recorder.requestSelectElement(
        false,
        LocatorField.prototype
      )
    }

    setTimeout(() => {
      setIsCapturingElementScreenshotButtonDisabled(false)
    }, 500)
  }

  const handleHighlightModeButtonClick = (enabled: boolean, forCovered: boolean) => {
    setIsHighlightingModeButtonDisabled(true)

    setIsHighlightingModeEnabled(enabled)
    ipcRenderer.send('set-is-highlighting-mode-enabled', enabled, forCovered)
    window.sideAPI.recorder.requestHighlightMode(enabled, forCovered)

    setTimeout(() => {
      setIsHighlightingModeButtonDisabled(false)
    }, 500)
  }

  const highlightMenuItems = [
    {
      label: 'Covered Elements',
      active: isHighlightingModeEnabled,
      disabled: isHighlightingModeButtonDisabled,
      isCovered: true,
      enableHighlightMode: true,
      onClick: handleHighlightModeButtonClick,
    },
    {
      label: 'Uncovered Elements',
      active: isHighlightingModeEnabled,
      disabled: isHighlightingModeButtonDisabled,
      isCovered: false,
      enableHighlightMode: true,
      onClick: handleHighlightModeButtonClick,
    },
    {
      label: 'Disable',
      active: isHighlightingModeEnabled,
      disabled: !isHighlightingModeEnabled,
      isCovered: shouldHighlightCoveredElements,
      enableHighlightMode: false,
      onClick: handleHighlightModeButtonClick,
    },
  ]

  const computeColorForHighlightingModeButton = (): string => {
    if (!isHighlightingModeEnabled) {
      return '#FFFFFF'
    }
    if (shouldHighlightCoveredElements) {
      return '#32CD32'
    }
    return '#FF6B92'
  }

  const computeItemColor = (item: any): string => {
    if (!isHighlightingModeEnabled || !item.enableHighlightMode) {
      return '#FFFFFF'
    }
    if (item.isCovered && shouldHighlightCoveredElements) {
        return '#32CD32'
    }
    if (!item.isCovered && !shouldHighlightCoveredElements) {
        return '#FF6B92'
    }
    return '#FFFFFF'
  }

  switch (state.status) {
    case 'idle':
      return (
        <>
          {/*<PlayButton state={state} />*/}
          {/*{!state.activeSuiteID ? null : <PlayListButton state={state} />}*/}
          <RecordButton />
          <IconButton
            aria-label="highlight"
            onClick={handleOpen}
            disabled={isHighlightingModeButtonDisabled}
          >
            <svg
              width="24"
              height="24"
              viewBox="0 0 24 24"
              fill="none"
              xmlns="http://www.w3.org/2000/svg"
            >
              <path
                d="M16.7495 1.39917C16.9087 1.39917 17.0613 1.46238 17.1738 1.57491C17.2863 1.68743 17.3495 1.84004 17.3495 1.99917V2.99877C17.3495 3.1579 17.2863 3.31051 17.1738 3.42303C17.0613 3.53556 16.9087 3.59877 16.7495 3.59877C16.5904 3.59877 16.4378 3.53556 16.3253 3.42303C16.2127 3.31051 16.1495 3.1579 16.1495 2.99877V1.99917C16.1495 1.84004 16.2127 1.68743 16.3253 1.57491C16.4378 1.46238 16.5904 1.39917 16.7495 1.39917ZM21.4235 2.57517C21.536 2.68769 21.5992 2.84027 21.5992 2.99937C21.5992 3.15847 21.536 3.31105 21.4235 3.42357L19.6235 5.22357C19.5682 5.28088 19.502 5.32659 19.4288 5.35803C19.3556 5.38948 19.2768 5.40603 19.1972 5.40672C19.1175 5.40741 19.0385 5.39223 18.9648 5.36206C18.891 5.33189 18.824 5.28734 18.7677 5.23101C18.7114 5.17467 18.6668 5.10768 18.6366 5.03394C18.6065 4.9602 18.5913 4.8812 18.592 4.80153C18.5927 4.72186 18.6092 4.64313 18.6407 4.56993C18.6721 4.49672 18.7178 4.43052 18.7751 4.37517L20.5751 2.57517C20.6876 2.46269 20.8402 2.3995 20.9993 2.3995C21.1584 2.3995 21.311 2.46269 21.4235 2.57517ZM8.39873 6.24717V9.34917L14.6483 15.6H17.7515L8.39873 6.24717ZM18.8483 14.9988L20.1503 13.6968C20.3733 13.4739 20.5502 13.2093 20.6708 12.918C20.7915 12.6268 20.8536 12.3146 20.8536 11.9994C20.8536 11.6841 20.7915 11.3719 20.6708 11.0807C20.5502 10.7895 20.3733 10.5248 20.1503 10.302L13.6967 3.84717C13.4739 3.62421 13.2092 3.44734 12.918 3.32666C12.6268 3.20599 12.3146 3.14388 11.9993 3.14388C11.6841 3.14388 11.3719 3.20599 11.0807 3.32666C10.7894 3.44734 10.5248 3.62421 10.3019 3.84717L8.99993 5.15037L18.8483 14.9988ZM13.1999 15.8472L8.15153 10.8L3.24833 15.7032C3.02537 15.926 2.8485 16.1907 2.72783 16.4819C2.60715 16.7731 2.54504 17.0853 2.54504 17.4006C2.54504 17.7158 2.60715 18.028 2.72783 18.3192C2.8485 18.6105 3.02537 18.8751 3.24833 19.098L4.90313 20.7516C5.3532 21.2015 5.96354 21.4543 6.59993 21.4543C7.23633 21.4543 7.84666 21.2015 8.29673 20.7516L13.1999 15.8472ZM9.42473 15.4236L8.22473 16.6236C8.11223 16.7362 7.95957 16.7996 7.80036 16.7997C7.64114 16.7998 7.4884 16.7367 7.37573 16.6242C7.26307 16.5117 7.19971 16.359 7.1996 16.1998C7.19949 16.0406 7.26263 15.8878 7.37513 15.7752L8.57513 14.5752C8.63084 14.5194 8.69699 14.4751 8.7698 14.4449C8.84262 14.4147 8.92067 14.3991 8.99951 14.399C9.07834 14.399 9.15642 14.4145 9.22928 14.4446C9.30213 14.4747 9.36835 14.5189 9.42413 14.5746C9.47992 14.6303 9.52418 14.6964 9.55441 14.7692C9.58463 14.8421 9.60021 14.9201 9.60027 14.9989C9.60032 15.0778 9.58485 15.1559 9.55473 15.2287C9.52461 15.3016 9.48044 15.3678 9.42473 15.4236ZM20.3999 7.24917C20.3999 7.09004 20.4631 6.93743 20.5757 6.82491C20.6882 6.71238 20.8408 6.64917 20.9999 6.64917H21.9995C22.1587 6.64917 22.3113 6.71238 22.4238 6.82491C22.5363 6.93743 22.5995 7.09004 22.5995 7.24917C22.5995 7.4083 22.5363 7.56091 22.4238 7.67343C22.3113 7.78596 22.1587 7.84917 21.9995 7.84917H20.9999C20.8408 7.84917 20.6882 7.78596 20.5757 7.67343C20.4631 7.56091 20.3999 7.4083 20.3999 7.24917Z"
                fill={computeColorForHighlightingModeButton()}
              />
            </svg>
          </IconButton>

          <Menu
            anchorEl={highlightMenuAnchor}
            open={isHighlightMenuOpen}
            onClose={handleClose}
            PaperProps={{
              sx: {
                backgroundColor: '#1E1E1E',
                color: '#FFFFFF',
                boxShadow: '0px 4px 20px rgba(0,0,0,0.5)',
                border: '1px solid #444',
              },
            }}
          >
            {highlightMenuItems.map((item, index) => (
              <MenuItem
                key={index}
                disabled={item.disabled}
                onClick={() => {
                  item.onClick(item.enableHighlightMode, item.isCovered)
                  handleClose()
                }}
                sx={{
                  '&:hover': { backgroundColor: 'rgba(255, 255, 255, 0.08)' },
                  color: computeItemColor(item),
                }}
              >
                <ListItemText primary={item.label} />
              </MenuItem>
            ))}
          </Menu>
        </>
      )
    case 'paused':
      return (
        <>
          {/*<PlayButton state={state} />*/}
          <RecordButton />
          <StopButton />
        </>
      )
    case 'playing':
      return (
        <>
          <StopButton />
          {/*<PauseButton />*/}
          <RecordButton />
        </>
      )
    case 'recording':
      return (
        <>
          {/*<PlayButton state={state} />*/}
          <StopButton />
          <RecordingActionsMenu
            states={{
              isAssertionModeEnabled,
              isCapturingElementScreenshotEnabled,
              isHighlightingModeEnabled,
              shouldHighlightCoveredElements
            }}
            handlers={{
              handleAssertButtonClick,
              handleCapturingElementScreenshotButtonClick,
              handleHighlightModeButtonClick,
            }}
            disabled={{
              isAssertButtonDisabled,
              isCapturingElementScreenshotButtonDisabled,
              isHighlightingModeButtonDisabled,
            }}
          />
        </>
      )
  }
}

export default TestControls
