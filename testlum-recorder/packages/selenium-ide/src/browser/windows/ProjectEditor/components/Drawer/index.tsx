import { CoreSessionData } from '@seleniumhq/side-api'
import React from 'react'
import { DrawerWrapperProps } from './Wrapper'
import TabPanel from '../Tab/Panel'
import { PROJECT_TAB, TAB, TESTS_TAB } from '../../enums/tab'
// import SuitesDrawer from '../../tabs/Suites/SuitesDrawer'
import TestsDrawer from '../../tabs/Tests/TestsDrawer'
import ProjectDrawer from '../../tabs/Project/ProjectDrawer'

interface SIDEDrawerProps
  extends Omit<DrawerWrapperProps, 'footerID' | 'header'> {
  session: CoreSessionData
  tab: TAB
}

const SIDEDrawer: React.FC<SIDEDrawerProps> = ({ session, tab, ...props }) => {
  const {
    project: {tests},
    state: {
      activeSuiteID,
      activeTestID,
      editor: { configSettingsGroup },
      playback: {}
    },
  } = session
  return (
    <>
      <TabPanel index={TESTS_TAB} value={tab}>
        <TestsDrawer
          activeTest={activeTestID}
          activeSuite={activeSuiteID}
          tests={tests}
          {...props}
        />
      </TabPanel>
      <TabPanel index={PROJECT_TAB} value={tab}>
        <ProjectDrawer configSettingsGroup={configSettingsGroup} {...props} />
      </TabPanel>
    </>
  )
}

export default SIDEDrawer
