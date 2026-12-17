import React, { FC } from "react";
import { TestShape } from '@seleniumhq/side-model'
import Drawer from "../../components/Drawer/Wrapper";
import TestNewDialog from "./TestNewDialog";
import { useMediaQuery, ThemeProvider, createTheme } from "@mui/material";
import NestedTestList from 'browser/windows/ProjectEditor/tabs/Tests/NestedTestList'

export interface TestListProps {
  activeSuite: string;
  activeTest: string;
  open: boolean;
  setOpen: (b: boolean) => void;
  tests: TestShape[];
}

const {
  state: { setActiveTest: setSelected },
  tests: { rename },
  recorder: { stop },
} = window.sideAPI;

const TestList: FC<TestListProps> = ({
                                       activeTest,
                                       open,
                                       setOpen,
                                       tests,
                                     }) => {
  const [confirmNew, setConfirmNew] = React.useState(false);

  const prefersDarkMode = useMediaQuery('(prefers-color-scheme: dark)');

  const theme = React.useMemo(() => createTheme({
    palette: {
      mode: prefersDarkMode ? 'dark' : 'light',
    },
  }), [prefersDarkMode]);

  return (
    <ThemeProvider theme={theme}>
      <Drawer
        className="flex flex-col h-100"
        footerID="command-editor"
        open={open}
        header="Select Test"
        setOpen={setOpen}
      >
        <TestNewDialog confirmNew={confirmNew} setConfirmNew={setConfirmNew} />
        <NestedTestList
          tests={tests}
          activeTest={activeTest}
          setConfirmNew={setConfirmNew}
          setSelected={setSelected}
          rename={rename}
          stop={stop}
        />
      </Drawer>
    </ThemeProvider>
  )
};

export default TestList;
