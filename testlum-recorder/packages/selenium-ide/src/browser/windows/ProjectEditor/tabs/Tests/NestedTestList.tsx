import React, { FC, useState } from "react";
import List from "@mui/material/List";
import ListItem from "@mui/material/ListItem";
import ListItemText from "@mui/material/ListItemText";
import { FormControl, Tooltip, Stack, IconButton } from "@mui/material";
import EditorToolbar from "browser/windows/ProjectEditor/components/Drawer/EditorToolbar";
import RenamableListItem from "../../components/Drawer/RenamableListItem";
import { TestShape } from "@seleniumhq/side-model";
import { ExpandMore, ExpandLess, Folder, FolderOpen, Article } from "@mui/icons-material";

interface DirectoryNode {
  children: Record<string, DirectoryNode>;
  tests: TestShape[];
}

interface NestedTestListProps {
  tests: TestShape[];
  activeTest: string;
  setConfirmNew: (confirm: boolean) => void;
  setSelected: (testId: string) => void;
  rename: (id: string, name: string) => void;
  stop: () => void;
}

const createFileTree = (tests: TestShape[]): DirectoryNode => {
  const tree: DirectoryNode = { children: {}, tests: [] };

  tests.forEach((test) => {
    const parts = test.filePath
      ?.match(/\/scenarios\/(.+)/)?.[1]
      .split("/")
      .filter((part) => !part.includes(".")) ?? [test.name];

    let current = tree.children;

    parts.forEach((part, index) => {
      if (!current[part]) {
        current[part] = {
          children: {},
          tests: index === parts.length - 1 ? [test] : [],
        };
      } else if (index === parts.length - 1) {
        current[part].tests.push(test);
      }
      current = current[part].children;
    });
  });

  return tree;
};

const NestedTestList: FC<NestedTestListProps> = ({ tests, activeTest, setConfirmNew, setSelected, rename, stop }) => {
  const [openNodes, setOpenNodes] = useState<Record<string, boolean>>({});

  const toggleNode = (nodePath: string) => {
    setOpenNodes((prev) => ({
      ...prev,
      [nodePath]: !prev[nodePath],
    }));
  };

  const renderTree = (nodes: Record<string, DirectoryNode>, path: string[] = []) => (
    Object.entries(nodes).map(([key, value]) => {
      const nodePath = [...path, key].join("/");
      const isOpen = openNodes[nodePath] ?? false;

      return (
        <div key={key} style={{ marginLeft: path.length * 15 }}>
          <ListItem button onClick={() => toggleNode(nodePath)}>
            <IconButton size="small">
              {isOpen ? <FolderOpen color="primary" /> : <Folder color="primary" />}
            </IconButton>
            <ListItemText primary={key} style={{ fontWeight: 600, marginLeft: "5px" }} />
            <IconButton size="small">
              {isOpen ? <ExpandLess /> : <ExpandMore />}
            </IconButton>
          </ListItem>

          {isOpen && (
            <>
              {value.tests.map((test) => (
                <FormControl
                  key={test.id}
                  className="form-control flex flex-row"
                  style={{ marginLeft: `${path.length == 0 ? 30 : (path.length + 1) * 15}px` }}
                >
                  <Article style={{ marginRight: "5px", color: "#2096ea" }} />
                  <RenamableListItem
                    className="flex-1"
                    style={{ wordBreak: "break-all" }}
                    id={test.id}
                    name={test.name}
                    rename={() => rename(test.id, test.name)}
                    selected={test.id === activeTest}
                    stop={stop}
                    setSelected={setSelected}
                    onContextMenu={() => {
                      window.sideAPI.menus.open("testManager", [test.id]);
                    }}
                  />
                  <div className={`${activeTest === test.id ? "selected-item" : ""}`}>
                    <Tooltip title={test.filePath} placement="top-end">
                      <Article style={{ paddingTop: "10px", color: "#2096ea" }} />
                    </Tooltip>
                  </div>
                </FormControl>
              ))}
              {renderTree(value.children, [...path, key])}
            </>
          )}
        </div>
      );
    })
  );

  const tree = createFileTree(tests);

  return (
    <List dense sx={{ borderColor: "primary.main", paddingBottom: "48px", maxHeight: "80%", marginBottom: "200px" }}>
      <Stack>
        <EditorToolbar
          onAdd={async () => setConfirmNew(true)}
          sx={{ top: "47px", zIndex: 100 }}
        />
      </Stack>
      {renderTree(tree.children)}
    </List>
  );
};

export default NestedTestList;