import React, {useEffect, useState} from 'react';
import Main from './MainCore';
import TabPanel from '../Tab/Panel';
import {PROJECT_TAB, TESTS_TAB} from '../../enums/tab';
import ProjectTab from '../../tabs/Project/ProjectTab';
// import SuitesTab from '../../tabs/Suites/SuitesTab'
import TestsTab from '../../tabs/Tests/TestsTab';
import {SIDEMainProps} from '../types';

const SIDEMain: React.FC<
  Pick<SIDEMainProps, 'openDrawer' | 'session' | 'tab'>
> = ({openDrawer, session, tab}) => {
  const [isExpanded, setIsExpanded] = useState(false);
  const [paperHeight, setPaperHeight] = useState(132);
  const [windowHeight, setWindowHeight] = useState(window.innerHeight);

  const toggleExpansion = () => {
    setIsExpanded(!isExpanded);
  };

  const handleHeightChange = (height: number) => {
    setPaperHeight(height);
  };

  useEffect(() => {
    const handleResize = () => setWindowHeight(window.innerHeight);

    window.addEventListener('resize', handleResize);

    return () => {
      window.removeEventListener('resize', handleResize);
    };
  }, []);

  const commandListHeight = windowHeight - paperHeight - 10;

  const mainStyles = {height: `${commandListHeight}px`, overflowX: 'auto'};

  return (
    <Main
      className="fill no-select"
      sx={{...mainStyles}}
      hasDrawer={tab !== PROJECT_TAB}
      openDrawer={openDrawer}
    >
      <TabPanel index={TESTS_TAB} value={tab}>
        <TestsTab session={session}
                  isExpanded={isExpanded}
                  toggleExpansion={toggleExpansion}
                  onHeightChange={handleHeightChange}/>
      </TabPanel>
      {/*<TabPanel index={SUITES_TAB} value={tab}>*/}
      {/*  <SuitesTab session={session} />*/}
      {/*</TabPanel>*/}
      <TabPanel index={PROJECT_TAB} value={tab}>
        <ProjectTab session={session}/>
      </TabPanel>
    </Main>
  );
};

export default SIDEMain;
