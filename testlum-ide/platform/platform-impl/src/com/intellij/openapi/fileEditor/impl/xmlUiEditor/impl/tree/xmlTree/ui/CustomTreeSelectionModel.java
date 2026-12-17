// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.ui;

import javax.swing.tree.DefaultTreeSelectionModel;
import javax.swing.tree.TreePath;
import java.util.ArrayList;
import java.util.List;

/**
 * A tree selection model that restricts multi-selection to siblings only.
 *
 * <p>This model keeps multi-selections consistent by ensuring that all selected
 * {@link TreePath}s share the same parent path. It supports multi-selection
 * among siblings but filters exclude any paths that do not have the required parent.</p>
 *
 * <p>This constraint move, copy/paste operations that expect sibling nodes to be processed
 * together, and prevents illegal selections with different parents or levels.</p>
 *
 */
public class CustomTreeSelectionModel extends DefaultTreeSelectionModel {

  /**
   * Sets the selection, restricting multi-selection to sibling nodes only.
   *
   * <p>If multiple paths are provided, only those whose parent equals the parent
   * of the first path are retained.</p>
   *
   * @param paths selected paths
   */
  @Override
  public void setSelectionPaths(TreePath[] paths) {
    if (paths != null && paths.length > 1) {
      paths = filterPaths(paths);
    }
    super.setSelectionPaths(paths);
  }

  /**
   * Adds to the selection while enforcing sibling-only multi-selection.
   *
   * @param paths selected paths
   */
  @Override
  public void addSelectionPaths(TreePath[] paths) {
    if (paths == null || paths.length == 0) {
      return;
    }

    TreePath existingFirstPath = getSelectionPath();
    if (existingFirstPath == null) {
      super.addSelectionPaths(filterPaths(paths));
    } else {
      Object requiredParent = existingFirstPath.getParentPath();
      List<TreePath> validPaths = new ArrayList<>();
      for (TreePath path : paths) {
        if (path.getParentPath().equals(requiredParent)) {
          validPaths.add(path);
        }
      }
      super.addSelectionPaths(validPaths.toArray(new TreePath[0]));
    }
  }

  /**
   * Filters the given paths to those that share the same parent as the first path.
   *
   * @param paths input paths
   * @return a new array containing only sibling paths relative to the first element
   */
  private TreePath[] filterPaths(TreePath[] paths) {
    if (paths.length == 0) {
      return paths;
    }
    Object firstParent = paths[0].getParentPath();
    List<TreePath> filtered = new ArrayList<>();
    for (TreePath path : paths) {
      if (path.getParentPath().equals(firstParent)) {
        filtered.add(path);
      }
    }
    return filtered.toArray(new TreePath[0]);
  }

}
