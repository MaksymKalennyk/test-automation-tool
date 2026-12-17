import { CommandShape } from "@seleniumhq/side-model";
import { CommandsStateShape, CoreSessionData } from '@seleniumhq/side-api';
import useReorderPreview from 'browser/hooks/useReorderPreview';
import React, { FC } from "react";
import CommandRow from './TestCommandTree';
import EditorToolbar from '../../components/Drawer/EditorToolbar';
import ReorderableList from 'browser/components/ReorderableList';
import { Box } from '@mui/material';

export interface CommandListProps {
  activeTest: string;
  bottomOffset: number;
  commands: CommandShape[];
  commandStates: CommandsStateShape;
  selectedCommandIndexes: number[];
  session: CoreSessionData;
  onCommandClick: () => void;
}

const CommandList: FC<CommandListProps> = ({
                                             activeTest,
                                             bottomOffset,
                                             commands,
                                             selectedCommandIndexes,
                                             session,
                                             onCommandClick,
                                           }) => {
  const [preview, reorderPreview, resetPreview] = useReorderPreview(
    commands,
    selectedCommandIndexes,
    (c) => c.id
  );

  return (
    <ReorderableList
      bottomOffset={bottomOffset}
      dense
      subheader={
        <EditorToolbar
          sx={{ top: '48px', zIndex: 100 }}
          onRemove={
            commands.length > 1
              ? () =>
                window.sideAPI.tests.removeSteps(
                  activeTest,
                  selectedCommandIndexes
                )
              : undefined
          }
        >
          <Box sx={{ display: 'flex', flexDirection: 'row' }}>
            <Box sx={{ flex: 0, flexBasis: 50 }}>&nbsp;</Box>
            <Box sx={{ flex: 1 }}>Cmd</Box>
            <Box sx={{ flex: 2, paddingLeft: 2 }}>Target</Box>
          </Box>
        </EditorToolbar>
      }
    >
      {preview
        .slice()
        .filter(([command]) => command?.parentId === undefined || command.parentId === null)
        .map(([command, origIndex]) => {
          if (!command) {
            return null;
          }
          const { id } = command;
          return (
            <CommandRow
              activeTest={activeTest}
              commandShape={command}
              key={id}
              index={origIndex}
              reorderPreview={reorderPreview}
              resetPreview={resetPreview}
              selected={selectedCommandIndexes.includes(origIndex)}
              session={session}
              onCommandClick={onCommandClick}
            />
          );
        })}
    </ReorderableList>
  );
};

export default CommandList;
