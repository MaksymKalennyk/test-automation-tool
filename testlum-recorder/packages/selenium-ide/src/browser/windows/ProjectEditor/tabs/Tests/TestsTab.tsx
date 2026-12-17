import React, {useLayoutEffect, useRef, useState} from 'react';
import Paper from '@mui/material/Paper';
import { getActiveCommand, getActiveTest } from '@seleniumhq/side-api/dist/helpers/getActiveData';
import { useHeightFromElement } from 'browser/helpers/useHeightFromElement';
import CommandEditor from './TestCommandEditor';
import ShortCommandEditor from './TestCommandEditorShort';
import CommandTable from './TestCommandTable';
import { CoreSessionData } from '@seleniumhq/side-api';
import MainHeader from '../../components/Main/Header';
import { loadingID } from '@seleniumhq/side-api/dist/constants/loadingID';
import { SvgIcon, Typography } from '@mui/material';
import IconButton from '@mui/material/IconButton';

const sxCenter = { textAlign: 'center' };

const NoTestFound = () => (
  <>
    <MainHeader />
    <Paper className="p-4" elevation={1} id="command-editor" square>
      <Typography sx={sxCenter}>No Test Selected</Typography>
    </Paper>
  </>
);

const TestsTab: React.FC<{
  session: CoreSessionData;
  isExpanded: boolean;
  toggleExpansion: () => void;
  onHeightChange: (height: number) => void;
}> = ({ session, isExpanded, toggleExpansion, onHeightChange }) => {
  const {
    state: { activeTestID, commands, editor: { selectedCommandIndexes }, playback },
  } = session;

  const paperRef = useRef<HTMLDivElement | null>(null);
  const [clickCounter, setClickCounter] = useState(0);

  const CommandsComponent = CommandTable;
  const bottomOffset = useHeightFromElement('command-editor');

  useLayoutEffect(() => {
    if (paperRef.current) {
      const height = paperRef.current.offsetHeight;
      onHeightChange(height);
    }
  }, [isExpanded, clickCounter]);

  const handleCommandClick = () => {
    requestAnimationFrame(() => {
      setTimeout(() => {
        if (paperRef.current) {
          const height = paperRef.current.offsetHeight;
          onHeightChange(height);
        }
      }, 50);
    });

    setClickCounter((prevCount) => prevCount + 1);
  };

  if (activeTestID === loadingID) {
    return <NoTestFound />;
  }

  const activeTest = getActiveTest(session);
  const activeCommand = getActiveCommand(session);

  const commandEditorStyles = {
    position: 'fixed',
    bottom: 0,
    left: 0,
    right: 0,
    zIndex: 2000,
    maxHeight: '75vh',
    transition: 'height 0.3s ease-in-out',
    padding: '10px',
    display: 'flex',
    flexDirection: 'column',
  };

  return (
    <>
      <MainHeader />
      <CommandsComponent
        activeTest={activeTestID}
        bottomOffset={bottomOffset}
        commands={activeTest.commands}
        commandStates={playback.commands}
        selectedCommandIndexes={selectedCommandIndexes}
        session={session}
        onCommandClick={handleCommandClick}
      />
      <Paper
        ref={paperRef}
        elevation={1}
        id="command-editor"
        square
        sx={commandEditorStyles}
      >
        <IconButton
          aria-label="toggle expansion"
          onClick={toggleExpansion}
          sx={{ position: 'absolute', top: -20, right: 25 }}
        >
          {isExpanded ? (
            <SvgIcon>
              <svg width="56" height="56" viewBox="0 0 56 56" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="28" cy="28" r="27" fill="#EFF4FB" stroke="#BECADB" strokeWidth="2" />
                <path d="M21.3334 29.3333L28 36L34.6667 29.3333" stroke="#222426" strokeWidth="2.66667" strokeLinecap="round" strokeLinejoin="round" />
                <path d="M21.3334 20L28 26.6666L34.6667 20" stroke="#222426" strokeWidth="2.66667" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </SvgIcon>
          ) : (
            <SvgIcon>
              <svg width="56" height="56" viewBox="0 0 56 56" fill="none" xmlns="http://www.w3.org/2000/svg">
                <circle cx="28" cy="28" r="27" fill="#EFF4FB" stroke="#BECADB" strokeWidth="2" />
                <path d="M34.6666 26.6667L27.9999 20L21.3333 26.6667" stroke="#222426" strokeWidth="2.66667" strokeLinecap="round" strokeLinejoin="round" />
                <path d="M34.6666 35.9999L27.9999 29.3333L21.3333 35.9999" stroke="#222426" strokeWidth="2.66667" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </SvgIcon>
          )}
        </IconButton>
        <div style={{ flex: 1, overflowY: 'auto', marginTop: 8 }}>
          {isExpanded ? (
            <CommandEditor
              commands={commands}
              command={activeCommand}
              selectedCommandIndexes={selectedCommandIndexes}
              testID={activeTestID}
            />
          ) : (
            <ShortCommandEditor
              command={activeCommand}
              commands={commands}
              selectedCommandIndexes={selectedCommandIndexes}
              testID={activeTestID}
            />
          )}
        </div>
      </Paper>
    </>
  );
};

export default TestsTab;
