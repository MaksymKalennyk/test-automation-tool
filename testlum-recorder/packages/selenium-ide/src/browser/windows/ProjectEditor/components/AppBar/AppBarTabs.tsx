import Tabs from '@mui/material/Tabs'
import Tab from '@mui/material/Tab'
import React, {useEffect, useState} from 'react'
import {TESTS_TAB} from '../../enums/tab'
import {SIDEMainProps} from '../types'
import {Box, Tooltip} from "@mui/material";
import {TestShape, getActiveTest, UpdateObject} from "@seleniumhq/side-api";
import Typography from "@mui/material/Typography";
import { ipcRenderer } from 'electron'

function a11yProps(index: number) {
    return {
        'aria-controls': `tabpanel-${index}`,
        id: `tab-${index}`,
    }
}

const AppBarTabs: React.FC<Pick<SIDEMainProps, 'setTab' | 'tab' | 'session'>> = ({
                                                                                     setTab,
                                                                                     tab, session
                                                                                 }) => {
    const [activeTest, setActiveTest] = useState<TestShape | undefined>(undefined);

    useEffect(() => {
        const updateActiveTest = () => {
            setActiveTest(getActiveTest(session));
        };
        updateActiveTest();
        return () => {
        };
    }, [session]);

    const tests = session.project.tests

    function computeResourcesFolderName(filePath: string) {
      return filePath.replace(/^[/\\]/, "")
        .split(/[/\\]/)[0];
    }

    useEffect(() => {
        ipcRenderer.on("test-list-updated", async (_event, updatedList: string) => {
            const updateObject: UpdateObject = JSON.parse(updatedList);
            const newTests: TestShape[] = updateObject.testShapes;
            try {

              if (newTests.length > 0 && !newTests[0].url) {
                ipcRenderer.send('no-valid-url-found')
                throw new Error('Website Url is not specified')
              }

                await Promise.all(
                    updateObject.deleted.filter((filePath: string) =>
                        tests.some((existingTest: TestShape) => existingTest.filePath === filePath)
                    ).map((filePath: string) => window.sideAPI.tests.deleteLocal(filePath))
                );
                await Promise.all(
                    newTests.filter((test: TestShape) => tests.some((existingTest: TestShape) => existingTest.filePath === test.filePath)
                    ).map((test: TestShape) =>
                        window.sideAPI.tests.deleteLocal(test.filePath ? test.filePath : "")
                    )
                );
                await Promise.all(
                    newTests.map((test: TestShape) => window.sideAPI.tests.create(test))
                );
                if (newTests.length > 0 && newTests[0].url) {
                    await window.sideAPI.projects.update({ url: newTests[0].url });
                    ipcRenderer.send("update-project-url", newTests[0].url);

                    if (newTests[0].filePath) {
                      ipcRenderer.send('set-resource-folder-name', computeResourcesFolderName(newTests[0].filePath))
                    }
                }
                if (newTests.length > 0) {
                  ipcRenderer.send("new-tests-received")
                }
            } catch (error) {
                console.error("Error creating tests:", error);
            }
        });
        return () => {
            ipcRenderer.removeAllListeners("test-list-updated");
        };
    }, [tests]);

    return (
        <Tabs
            aria-label="Selenium IDE workflows"
            className="not-draggable-not-hoverable"
            indicatorColor="secondary"
            onChange={(_e, v) => setTab(v)}
            textColor="inherit"
            value={tab}
        >
            <Tab label="Tests" {...a11yProps(TESTS_TAB)}
            sx={{
              cursor: 'default',
              pointerEvents: 'none',
            }}/>
            {/*<Tab label="Suites" {...a11yProps(SUITES_TAB)} />*/}
            {/*<Tab label="Config" {...a11yProps(PROJECT_TAB)} />*/}
            <Box sx={{
                flex: 1,
                cursor: 'default'
            }}>
                <Tooltip title={activeTest?.filePath}>
                    <Typography variant="body1" sx={{
                        paddingLeft: '16px',
                        paddingRight: '16px',
                        paddingTop: '13px',
                        fontSize: '0.875rem',
                        fontWeight: 500,}}>
                        {activeTest?.name}
                    </Typography>
                </Tooltip>
            </Box>
        </Tabs>
    )
}

export default AppBarTabs
