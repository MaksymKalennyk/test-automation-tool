import Box from '@mui/material/Box';
import IconButton from "@mui/material/IconButton";
import ChatBubbleOutlineRoundedIcon from "@mui/icons-material/ChatBubbleOutlineRounded";
import {alpha, Popover} from "@mui/material";
import Typography from "@mui/material/Typography";
import {styled} from '@mui/material/styles';
import {
  unstable_useTreeItem2 as useTreeItem2,
  UseTreeItem2Parameters,
} from '@mui/x-tree-view/useTreeItem2';
import {
  TreeItem2Content,
  TreeItem2IconContainer,
  TreeItem2GroupTransition,
  TreeItem2Label,
  TreeItem2Root,
} from '@mui/x-tree-view/TreeItem2';
import {TreeItem2Icon} from '@mui/x-tree-view/TreeItem2Icon';
import {TreeItem2Provider} from '@mui/x-tree-view/TreeItem2Provider';
import {CommandShape} from "@seleniumhq/side-model";
import React from "react";

const CustomTreeItemContent = styled(TreeItem2Content)(({theme}) => ({
  padding: theme.spacing(0.5, 1),
}));

const CustomTreeItemTransition = styled(TreeItem2GroupTransition)(({theme}) => ({
  marginLeft: 15,
  paddingLeft: 18,
  borderLeft: `1px dashed ${alpha(theme.palette.text.primary, 0.4)}`,
}));

const StyledTreeItem = styled(TreeItem2Root)(({rootNode}: { rootNode?: boolean }) => ({
  position: "relative",
  "&:before": {
    pointerEvents: "none",
    content: '""',
    position: "absolute",
    width: 32,
    left: -16,
    top: 16,
    borderBottom: rootNode ? 'none' : `1px dashed gray`,
  },
}));

const {
  state: {updateStepSelection},
} = window.sideAPI

interface CustomTreeItemProps
  extends Omit<UseTreeItem2Parameters, 'rootRef'>,
    Omit<React.HTMLAttributes<HTMLLIElement>, 'onFocus'> {
  command: CommandShape
  index: number
  rootNode?: boolean; // Add rootNode prop
}

const argTextFormat = {
  color: 'secondary.main',
  typography: 'subtitle2',
  ml: 2,
}

const CustomTreeItem = React.forwardRef(function CustomTreeItem(
  props: CustomTreeItemProps,
  ref: React.Ref<HTMLLIElement>,
) {
  const {
    id, itemId, label, disabled, children,
    command: {comment, target, parentId}, index, rootNode, ...other
  } = props;
  const hasChildren = React.Children.count(children) > 0;
console.log('parent id in rendering ' + parentId)
  const {
    getRootProps,
    getContentProps,
    getIconContainerProps,
    getLabelProps,
    getGroupTransitionProps,
    status,
  } = useTreeItem2({ id, itemId, children, label, disabled, rootRef: ref });

  const [anchorEl, setAnchorEl] = React.useState<HTMLElement | null>(null);

  const handleCommentHover = (event: React.MouseEvent<HTMLElement>) => {
    setAnchorEl(event.currentTarget);
  };

  const handlePopoverClose = () => {
    setAnchorEl(null);
  };

  const open = Boolean(anchorEl)

  function isRootNode(parentId: string | undefined) {
    if (parentId === undefined) {
      return true;
    } else if (parentId == null) {
      return true;
    }
    return false;
  }

  return (
    <TreeItem2Provider itemId={itemId}>
      <StyledTreeItem rootNode={isRootNode(parentId)} {...getRootProps(other)}>
        <CustomTreeItemContent {...getContentProps()}>
          <TreeItem2IconContainer {...getIconContainerProps()}>
            <TreeItem2Icon status={status}/>
          </TreeItem2IconContainer>
          <Box sx={{
            display: 'flex',
            flexDirection: 'row',
            paddingTop: 0,
            paddingBottom: 0,
            textAlign: 'flex-start',
            width: 'inherit'
          }} onClick={async (e: any) => {
            const selectBatch = e.shiftKey
            const addEntry = !e.altKey && (e.ctrlKey || e.metaKey || e.shiftKey)
            const clearSelection = !e.altKey && !e.shiftKey && !e.ctrlKey
            await updateStepSelection(index, selectBatch, addEntry, clearSelection)
          }}>
              <Box
                sx={{
                  marginLeft: 1
                }}
              >
                <Box sx={{
                  flex: 0, flexBasis: 50, textAlign: 'center', display: 'flex', // Added for icon placement
                  alignItems: 'center', // Added for icon alignment
                  justifyContent: 'center'
                }}>
                  {comment && (
                  <IconButton sx={{
                    p: 0,
                    pr: 1
                  }} aria-owns={open ? 'mouse-over-popover' : undefined} aria-haspopup={true} onMouseEnter={handleCommentHover} onMouseLeave={handlePopoverClose}>
                    {/* Message Icon */}
                    <ChatBubbleOutlineRoundedIcon fontSize="small" color="primary"/>
                    {/* Tooltip for comment (using MUI Popover) */}
                    <Popover
                      id="mouse-over-popover"
                      sx={{ pointerEvents: 'none' }}
                      open={open}
                      anchorEl={anchorEl}
                      onClose={handlePopoverClose}
                      anchorOrigin={{
                        vertical: 'top',
                        horizontal: 'left',
                      }}
                      transformOrigin={{
                        vertical: 'bottom',
                        horizontal: 'center',
                      }}
                      disableRestoreFocus
                    >
                      <Typography sx={{p: 1}} variant="body2"> {comment} </Typography>
                    </Popover>
                  </IconButton>
                  )}
                  <TreeItem2Label {...getLabelProps()} />
                </Box>
              </Box>
            <Box sx={{flex: 2, paddingLeft: 2, ...argTextFormat}}>{!hasChildren && target}</Box>
            <Box sx={{flex: 0, flexBasis: 50}}></Box>
          </Box>
        </CustomTreeItemContent>
        {children && (<CustomTreeItemTransition {...getGroupTransitionProps()} />)}
      </StyledTreeItem>
    </TreeItem2Provider>
  );
});

export default CustomTreeItem;
