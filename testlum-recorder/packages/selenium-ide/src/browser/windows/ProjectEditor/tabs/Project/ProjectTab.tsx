import Paper from '@mui/material/Paper'
import { CoreSessionData, getActiveTest} from "@seleniumhq/side-api";
import React, { FC, } from "react";
import MainHeader from '../../components/Main/Header'
import TestSettings from "browser/windows/ProjectEditor/tabs/Project/TestSettings";

export interface ProjectTabProps {
  session: CoreSessionData
}

export interface MiniProjectShape {
  id: string
  name: string
}

const SettingsWrapper: FC<ProjectTabProps> = ({ session }) => {
  return (
    <TestSettings test={getActiveTest(session)} />
  );
};

const ProjectTab: FC<ProjectTabProps> = ({ session }) => (
  <>
    <MainHeader />
    <Paper elevation={1} id="project-editor" square>
      <SettingsWrapper session={session} />
    </Paper>
  </>
)

export default ProjectTab
