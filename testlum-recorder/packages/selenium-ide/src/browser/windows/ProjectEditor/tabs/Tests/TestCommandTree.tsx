import Box from '@mui/material/Box';
import { CommandShape } from '@seleniumhq/side-model';
import { camelToTitleCase } from '@seleniumhq/side-api/dist/helpers/string';
import ReorderableListItem from 'browser/components/ReorderableListItem';
import React, { useEffect } from 'react';
import { ReorderPreview } from 'browser/hooks/useReorderPreview';
import CustomTreeItem from './CustomTreeItem';
import { SimpleTreeView } from '@mui/x-tree-view/SimpleTreeView';
import { ipcRenderer } from 'electron';
import { CoreSessionData, getActiveTest, hasID } from '@seleniumhq/side-api';

const {
  state: { updateStepSelection },
} = window.sideAPI;

const commandIndexTextFormat = { color: 'primary.main' };

interface CommandRowProps {
  activeTest: string;
  commandShape: CommandShape;
  index: number;
  reorderPreview: ReorderPreview;
  resetPreview: () => void;
  selected: boolean;
  session: CoreSessionData;
  onCommandClick: () => void;
}

const CommandRow: React.FC<CommandRowProps> = ({
                                                 activeTest,
                                                 commandShape,
                                                 index,
                                                 reorderPreview,
                                                 resetPreview,
                                                 session,
                                                 selected,
                                                 onCommandClick,
                                               }) => {
  let command = commandShape.command;
  if (typeof command != 'string') {
    command = '//unknown - could not process';
  }

  useEffect(() => {
    ipcRenderer.on('tests.updateStep.complete', async (_event) => {
      console.log('get message from update');
    });
  }, []);

  const renderTreeItems = (tags: CommandShape[], ind: number) => {
    return tags
      .filter((tag) => tag.command !== undefined)
      .map((tag) => {
        ind = getActiveTest(session).commands.findIndex(hasID(tag.id));
        if (tag.tags) {
          return (
            <CustomTreeItem
              command={tag}
              index={ind}
              key={tag.id}
              itemId={tag.id}
              label={camelToTitleCase(tag.command)}
              id={tag.id}
            >
              {renderTreeItems(tag.tags, ind)}
            </CustomTreeItem>
          );
        } else {
          return (
            <CustomTreeItem
              command={tag}
              index={ind}
              key={tag.id}
              itemId={tag.id}
              label={camelToTitleCase(tag.command)}
              id={tag.id}
            />
          )
        }
      })
  };

  const isDisabled = command.startsWith('//')
  const commandText = isDisabled ? command.slice(2) : command
  const mainClass = ['pos-rel'].concat(isDisabled ? ['o-50'] : []).join(' ')

  return (
    <ReorderableListItem
      className={mainClass}
      componentsProps={{
        root: {
          style: {
            display: 'flex',
            flexDirection: 'column',
          },
        },
      }}
      divider
      dragType="COMMAND"
      id={commandShape.id}
      index={index}
      onClick={onCommandClick}
      onContextMenu={async () => {
        await updateStepSelection(index, false, true, false)
        await window.sideAPI.menus.open('testEditor', commandShape.id)
      }}
      disablePadding
      reorder={(_, newIndex) => reorderPreview({ newIndex })}
      reorderConfirm={(_, newIndex) =>
        window.sideAPI.tests.reorderSteps(activeTest, newIndex)
      }
      reorderReset={resetPreview}
      selected={selected}
      select={updateStepSelection}
      sx={{
        width: '100%',
      }}
    >
      <Box
        sx={{
          display: 'flex',
          flexDirection: 'row',
          paddingTop: 0,
          paddingBottom: 0,
          textAlign: 'flex-start',
          width: 'inherit',
        }}
      >
        <Box sx={{
          flex: 1,
          flexBasis: 50,
          textAlign: 'center',
          display: 'flex', // Added for icon placement
          alignItems: 'center', // Added for icon alignment
          justifyContent: 'center', // Added for icon alignment
          ...commandIndexTextFormat,
        }}>
          <SimpleTreeView
            aaria-label="icon expansion"
            sx={{ width: '100%',}}
            onKeyDown={(event) => {
                if (['ArrowUp', 'ArrowDown', 'ArrowLeft', 'ArrowRight'].includes(event.key)) {
                    event.stopPropagation(); // Prevent default behavior
                }
            }}
          >
            <CustomTreeItem
              command={commandShape}
              index={index}
              itemId="root"
              label={camelToTitleCase(commandText)}
              id={commandShape.id}
            >
              {renderTreeItems(commandShape.tags, index)}
            </CustomTreeItem>
          </SimpleTreeView>
        </Box>
      </Box>
      <Box />
    </ReorderableListItem>
  )
}

export default CommandRow
