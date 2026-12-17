import React, { useState, useEffect } from 'react'
import AppWrapper from 'browser/components/AppWrapper'
import {
  Box,
  Button,
  IconButton,
  TextField,
  Typography,
  ThemeProvider,
  createTheme,
  CssBaseline, FormControlLabel, Checkbox,
} from '@mui/material'
import CloseIcon from '@mui/icons-material/Close'
import AddIcon from '@mui/icons-material/Add'
import renderWhenReady from 'browser/helpers/renderWhenReady'
import PositiveNumberInput from 'browser/windows/ProjectEditor/components/Inputs/PositiveNumberInput'
import CollapsibleConfigGroup from 'browser/windows/ProjectEditor/tabs/Project/CollapsibleConfigGroup'
import PercentageInput from 'browser/windows/ProjectEditor/components/Inputs/PercentageInput'
import ScreenshotWidthInput from 'browser/windows/ProjectEditor/components/Inputs/ScreenshotWidthInput'
import ScreenshotHeightInput from 'browser/windows/ProjectEditor/components/Inputs/ScreenshotHeightInput'

interface Tab {
  id: number
  url: string
}

declare global {
  interface Window {
    env: {
      PROJECT_BASE_URL?: string
    }
    electronTabs: {
      create: (url: string) => Promise<{ id: number; url: string }>
      navigate: (id: number, url: string) => Promise<void>
      activate: (id: number) => Promise<void>
      close: (id: number) => Promise<void>
    }
    globalRecordingConfiguration: {
      isAutoWaitEnabled: (isEnabled: boolean) => Promise<void>
      autoWaitTime: (timeToWait: string) => Promise<void>
      isAutoScreenshotEnabled: (isEnabled: boolean) => Promise<void>
      screenshotMatchPercentage: (percentage: string) => Promise<void>
      screenshotWidth: (width: string) => Promise<void>
      screenshotHeight: (height: string) => Promise<void>
      browserWindowResolution: (resolution: string) => Promise<void>
    }
  }
}

const ProjectPlaybackControlsInner = ({
                                        tabs,
                                        activeTabId,
                                        inputURL,
                                        createTab,
                                        closeTab,
                                        activateTab,
                                        setInputURL,
                                        navigateTab,
                                      }: any) => {
  const theme = createTheme({
    palette: {
      mode: 'dark',
    },
  })

  const [isAutoWaitEnabled, setIsAutoWaitEnabled] = useState<boolean>(() => {
    return localStorage.getItem('isAutoWaitEnabled') === 'true'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.isAutoWaitEnabled(isAutoWaitEnabled.valueOf())
  }, [isAutoWaitEnabled])

  const handleIsAutoWaitEnabledChange = (
    e: React.ChangeEvent<HTMLInputElement>
  ) => {
    const newValue = e.target.checked
    setIsAutoWaitEnabled(newValue)
    localStorage.setItem('isAutoWaitEnabled', `${newValue}`)
  }

  const [autoWaitTime, setAutoWaitTime] = useState<string>(() => {
    return localStorage.getItem('autoWaitTime') || '2'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.autoWaitTime(autoWaitTime)
  }, [autoWaitTime])

  const handleAutoWaitTimeChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    let value = e.target.value
    value = value.replace(/[^0-9]/g, '')
    setAutoWaitTime(value)
    localStorage.setItem('autoWaitTime', value)
  }

  const [isAutoScreenshotEnabled, setIsAutoScreenshotEnabled] = useState<boolean>(() => {
    return localStorage.getItem('isAutoScreenshotEnabled') === 'true'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.isAutoScreenshotEnabled(isAutoScreenshotEnabled.valueOf())
  }, [isAutoScreenshotEnabled])

  const handleIsAutoScreenshotEnabledChange = (
    e: React.ChangeEvent<HTMLInputElement>
  ) => {
    const newValue = e.target.checked
    setIsAutoScreenshotEnabled(newValue)
    localStorage.setItem('isAutoScreenshotEnabled', `${newValue}`)
  }

  const [screenshotMatchPercentage, setScreenshotMatchPercentage] = useState<string>(() => {
    return localStorage.getItem('screenshotMatchPercentage') || '95'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.screenshotMatchPercentage(screenshotMatchPercentage)
  }, [screenshotMatchPercentage])

  const handleScreenshotMatchPercentageChange = (
    e: React.ChangeEvent<HTMLInputElement>
  )=> {
    let value = e.target.value
    value = value.replace(/[^0-9]/g, '')
    setScreenshotMatchPercentage(value)
    localStorage.setItem('screenshotMatchPercentage', value)
  }

  const [screenshotWidth, setScreenshotWidth] = useState<string>(() => {
    return localStorage.getItem('screenshotWidth') || '1728'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.screenshotWidth(screenshotWidth)
  }, [screenshotWidth])

  const handleScreenshotWidthChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    let value = e.target.value
    value = value.replace(/[^0-9]/g, '')
    setScreenshotWidth(value)
    localStorage.setItem('screenshotWidth', value)
  }

  const [screenshotHeight, setScreenshotHeight] = useState<string>(() => {
    return localStorage.getItem('screenshotHeight') || '992'
  })

  useEffect(() => {
    window.globalRecordingConfiguration.screenshotHeight(screenshotHeight)
  }, [screenshotHeight])

  const handleScreenshotHeightChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    let value = e.target.value
    value = value.replace(/[^0-9]/g, '')
    setScreenshotHeight(value)
    localStorage.setItem('screenshotHeight', value)
  }

  function handleChangeResolution(width: string, height: string) {
    if (!width || !height) {
      console.error('Invalid resolution values');
      return;
    }

    window.globalRecordingConfiguration.browserWindowResolution(width + "-" + height)
  }

  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <AppWrapper>
        {/* Tabs */}
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            px: 2,
            py: 1,
            borderBottom: `1px solid ${theme.palette.divider}`,
            overflowX: 'auto',
            gap: 1,
          }}
        >
          {tabs.map((tab: Tab, index: number) => (
            <Box
              key={tab.id}
              onClick={() => activateTab(tab.id, index + 1)}
              sx={{
                display: 'flex',
                alignItems: 'center',
                px: 2,
                py: 0.5,
                borderRadius: 2,
                backgroundColor:
                  tab.id === activeTabId
                    ? theme.palette.primary.main
                    : theme.palette.grey[800],
                color:
                  tab.id === activeTabId
                    ? theme.palette.primary.contrastText
                    : theme.palette.text.primary,
                cursor: 'pointer',
                '&:hover': {
                  backgroundColor:
                    tab.id === activeTabId
                      ? theme.palette.primary.dark
                      : theme.palette.grey[700],
                },
              }}
            >
              <Typography noWrap sx={{ maxWidth: 120 }}>
                {new URL(tab.url).hostname}
              </Typography>
              {tabs.length > 1 && (
                <IconButton
                  size="small"
                  sx={{ color: 'inherit', ml: 1 }}
                  onClick={(e) => {
                    e.stopPropagation()
                    closeTab(tab.id, index + 1)
                  }}
                >
                  <CloseIcon fontSize="small" />
                </IconButton>
              )}
            </Box>
          ))}
          <IconButton
            onClick={() => createTab(window.env.PROJECT_BASE_URL ?? 'https://testlum.com')}
            sx={{
              ml: 'auto',
              backgroundColor: theme.palette.primary.main,
              color: theme.palette.primary.contrastText,
              '&:hover': {
                backgroundColor: theme.palette.primary.dark,
              },
              borderRadius: 2,
              width: 36,
              height: 36,
            }}
          >
            <AddIcon />
          </IconButton>
        </Box>

        {/* URL Bar */}
        <Box
          sx={{
            display: 'flex',
            alignItems: 'center',
            gap: 1,
            px: 2,
            py: 2,
          }}
        >
          <TextField
            fullWidth
            placeholder="Enter URL"
            variant="outlined"
            value={inputURL}
            onChange={(e) => setInputURL(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') navigateTab(inputURL)
            }}
          />
          <Button variant="contained" onClick={() => navigateTab(inputURL)}>
            Go
          </Button>
        </Box>

        <CollapsibleConfigGroup title="Wait Configuration">
          <FormControlLabel
            control={
              <Checkbox
                checked={isAutoWaitEnabled}
                onChange={handleIsAutoWaitEnabledChange}
              />
            }
            label="Add wait after command"
          />
          <PositiveNumberInput
            value={autoWaitTime}
            onChange={handleAutoWaitTimeChange}
            disabled={!isAutoWaitEnabled}
          />
        </CollapsibleConfigGroup>

        <CollapsibleConfigGroup title="Screenshot Configuration">
          <FormControlLabel
            control={
              <Checkbox
                checked={isAutoScreenshotEnabled}
                onChange={handleIsAutoScreenshotEnabledChange}
              />
            }
            label="Automatically add screenshot comparison after each command"
          />
          <PercentageInput
            value={screenshotMatchPercentage}
            onChange={handleScreenshotMatchPercentageChange}
            disabled={!isAutoScreenshotEnabled}
            label={'Screenshot match percentage'}
          />
          <ScreenshotWidthInput
            value={screenshotWidth}
            onChange={handleScreenshotWidthChange}
            disabled={!isAutoScreenshotEnabled}
          />
          <ScreenshotHeightInput
            value={screenshotHeight}
            onChange={handleScreenshotHeightChange}
            disabled={!isAutoScreenshotEnabled}
          />
          <Button
            variant="contained"
            onClick={() => handleChangeResolution(screenshotWidth, screenshotHeight)}
            disabled={!isAutoScreenshotEnabled}
            style={{ marginTop: '1rem' }}
          >
            Set Browser Resolution
          </Button>
        </CollapsibleConfigGroup>
      </AppWrapper>
    </ThemeProvider>
  )
}

const ProjectPlaybackControls = () => {
  const [tabs, setTabs] = useState<Tab[]>([])

  const [activeTabId, setActiveTabId] = useState<number | null>(null)

  const [inputURL, setInputURL] = useState('')


  const createTab = async (url: string, isInitial: boolean | undefined = false) => {
    const tab = await window.electronTabs.create(url)
    if (!isInitial) {
      await window.sideAPI.recorder.recordNewCommand({
        command: 'browserTab',
        target: 'new',
        value: '',
        tabMetaInfo: url
      })
    }
    setTabs((prev) => [...prev, tab])
    setActiveTabId(tab.id)
    setInputURL(tab.url)
  }

  const closeTab = async (id: number, tabIndex: number) => {
    await window.electronTabs.close(id)
    await window.sideAPI.recorder.recordNewCommand({
      command: 'browserTab',
      target: 'close',
      value: '',
      tabMetaInfo: tabIndex.toString()
    })
    setTabs((prev) => prev.filter((tab) => tab.id !== id))
    if (id === activeTabId) {
      const remaining = tabs.filter((t) => t.id !== id)
      if (remaining.length > 0) {
        const newActive = remaining[remaining.length - 1]
        setActiveTabId(newActive.id)
        setInputURL(newActive.url)
        await window.electronTabs.activate(newActive.id)
      } else {
        setActiveTabId(null)
        setInputURL('')
      }
    }
  }

  const activateTab = async (id: number, tabIndex: number) => {
    setActiveTabId(id)
    const tab = tabs.find((t) => t.id === id)
    if (tab) {
      setInputURL(tab.url)
    }
    await window.electronTabs.activate(id)
    await window.sideAPI.recorder.recordNewCommand({
      command: 'browserTab',
      target: 'switch',
      value: '',
      tabMetaInfo: tabIndex.toString()
    })
  }

  const navigateTab = async (url: string) => {
    if (activeTabId === null) return
    await window.electronTabs.navigate(activeTabId, url)
    await window.sideAPI.recorder.recordNewCommand({
      command: 'navigate',
      target: 'to',
      value: '',
      tabMetaInfo: url
    })
    setTabs((prev) =>
      prev.map((t) => (t.id === activeTabId ? { ...t, url } : t))
    )
  }

  useEffect(() => {
    if (tabs.length === 0) {
      createTab(window.env.PROJECT_BASE_URL ?? 'https://testlum.com', true)
    }
  }, [])

  return (
    <ProjectPlaybackControlsInner
      tabs={tabs}
      activeTabId={activeTabId}
      inputURL={inputURL}
      createTab={createTab}
      closeTab={closeTab}
      activateTab={activateTab}
      setInputURL={setInputURL}
      navigateTab={navigateTab}
    />
  )
}

renderWhenReady(ProjectPlaybackControls)
