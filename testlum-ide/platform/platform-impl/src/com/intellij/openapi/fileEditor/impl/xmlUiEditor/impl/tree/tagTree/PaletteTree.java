// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.config.PaletteConfig;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.Scenario;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred.StarredItemsManagerImpl;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PaletteTagDragComponent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.palette.TagPaletteFactory;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.ui.treeStructure.Tree;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.datatransfer.Transferable;
import java.awt.event.InputEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.*;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Represents tree of {@link Tag} which can be imported to {@link XmlPreviewTree}
 * via DnD
 */
public class PaletteTree extends Tree {


  public PaletteTree(final TagCatalogueGroup tagCatalogueGroup) {
    setupTree(tagCatalogueGroup, this);
  }

  public PaletteTree(final TagCatalogueGroup tagCatalogueGroup, final List<Tag<?>> starredTags) {
    setupTree(tagCatalogueGroup, starredTags, this);
  }

  private void setupTree(TagCatalogueGroup tagCatalogueGroup, PaletteTree tree) {
    TagCatalogueItem rootTreeNode = tagCatalogueGroup.getRootTreeNode();
    DefaultMutableTreeNode root = createTreeNodeStructure((Tag<?>)rootTreeNode);
    configureTree(tagCatalogueGroup, tree, root);
  }

  private void setupTree(TagCatalogueGroup tagCatalogueGroup, List<Tag<?>> groupedTags, PaletteTree tree) {
    TagCatalogueItem rootTreeNode = tagCatalogueGroup.getRootTreeNode();
    groupedTags = groupedTags.stream().sorted(Comparator.comparing(Tag::getXmlTagName)).toList();
    DefaultMutableTreeNode root = createTreeNodeStructureFromList((Tag<?>)rootTreeNode, groupedTags, new ArrayList<>());
    configureTree(tagCatalogueGroup, tree, root);
  }

  private void configureTree(TagCatalogueGroup tagCatalogueGroup, PaletteTree tree, DefaultMutableTreeNode root) {
    tree.setRowHeight(35);
    tree.setModel(new DefaultTreeModel(root));
    tree.setRootVisible(false);
    tree.setEditable(false);
    tree.setDragEnabled(true);
    tree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
    initMouseListeners(tagCatalogueGroup.getClass(), this);
    addExpandListener();
    setCellRenderer();
  }

  private void initMouseListeners(Class<? extends TagCatalogueGroup> group, PaletteTree tree) {
    /**
     * if you change the width of star component in the {@code createPaletteComponent} method in the class {@link com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer}
     * need to change starStartX and starEndX appropriately
     */
    tree.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int row = tree.getClosestRowForLocation(e.getX(), e.getY());
        TreePath path = tree.getPathForRow(row);
        if (path != null) {
          int treeWidth = tree.getWidth();
          int starWidth = 30;
          int paddingRight = 20;
          int starStartX = treeWidth - starWidth - paddingRight;
          int starEndX = starStartX + starWidth;

          if (e.getX() >= starStartX && e.getX() <= starEndX) {
            changeIsStarredForTag(group);
          }
        }
      }
    });

    tree.addMouseMotionListener(new MouseMotionAdapter() {
      @Override
      public void mouseMoved(MouseEvent e) {
        TreePath path = getPathForLocation(e.getX(), e.getY());

        if (path != null) {
          //todo fix choosing element ('cause it selects only from time to time, sometimes dummy click occurs)
          startEditingAtPath(path);
        }
        else {
          cancelEditing();
          UIUtil.repaintViewport(PaletteTree.this);
        }
      }
    });

    tree.setTransferHandler(new TransferHandler() {
      @Override
      public int getSourceActions(JComponent c) {
        return COPY;
      }

      @Override
      public Transferable createTransferable(JComponent c) {
        Tag<?> currentTag = (Tag<?>)((DefaultMutableTreeNode)((PaletteTree)c).getLastSelectedPathComponent()).getUserObject();
        PaletteTagDragComponent currentTagComponent =
          new PaletteTagDragComponent(currentTag, TagHolder.getTagIcons().get(currentTag.getClazz().getSimpleName()));
        c.getTransferHandler().setDragImage(UIUtils.createDragImage(currentTagComponent));
        return currentTagComponent;
      }

      @Override
      public void exportAsDrag(JComponent comp, InputEvent e, int action) {
        UIUtils.installBlankDragCursor();
        super.exportAsDrag(comp, e, action);
      }
    });
  }

  private void setCellRenderer() {
    this.setCellRenderer(new TreeCellRenderer() {
      @Override
      public Component getTreeCellRendererComponent(JTree tree,
                                                    Object value,
                                                    boolean selected,
                                                    boolean expanded,
                                                    boolean leaf,
                                                    int row,
                                                    boolean hasFocus) {
        DefaultMutableTreeNode node = (DefaultMutableTreeNode)value;
        if(node.getParent() == null) return null;
        return TagPaletteFactory.create(node);
      }
    });

    //todo remove?
    this.setCellEditor(new MyTreeCellEditor(this, new DefaultTreeCellRenderer()));
  }

  /**
   * Adds/removes a tag to/from starred components
   */
  private void changeIsStarredForTag(Class<? extends TagCatalogueGroup> group) {
    if (getLastSelectedPathComponent() != null) {
      DefaultMutableTreeNode uiComponent = (DefaultMutableTreeNode)getLastSelectedPathComponent();
      Tag<?> tag = (Tag<?>)uiComponent.getUserObject();
      tag.setBelongsToGroup(group);
      boolean isStarred = tag.isStarred();
      tag.setStarred(isStarred = !isStarred);
      Set<Tag<?>> starredTags = StarredItemsManagerImpl.getInstance().readStarredItemsFromFile();
      if (isStarred) {
        tag.setTagHierarchyInPalette(TagUtils.getParentHierarchy(uiComponent));
        markParentTagsAsStarred(uiComponent, starredTags, group);
        starredTags.add(tag);
      } else {
        removeChildrenWithStar(uiComponent, starredTags);
        starredTags.remove(tag);
      }
      StarredItemsManagerImpl.getInstance().writeStarredItems(starredTags);
      Point originalLocation = getLocation();
      setLocation(originalLocation.x, originalLocation.y + 1);
      SwingUtilities.invokeLater(() -> setLocation(originalLocation));
    }
  }

  private void markParentTagsAsStarred(DefaultMutableTreeNode node, Set<Tag<?>> starredTags, Class<? extends TagCatalogueGroup> group) {
    DefaultMutableTreeNode parentUi = (DefaultMutableTreeNode)node.getParent();
    while (parentUi != null) {
      Tag<?> parentTag = (Tag<?>)parentUi.getUserObject();
      String hierarchy = TagUtils.getParentHierarchy(parentUi);
      if(!StringUtil.isEmptyOrSpaces(hierarchy.trim()) && !hierarchy.trim().equals(parentTag.getName())) {
        parentTag.setBelongsToGroup(group);
        parentTag.setStarred(true);
        parentTag.setTagHierarchyInPalette(hierarchy);
        starredTags.add(parentTag);
      }
      parentUi = (DefaultMutableTreeNode)parentUi.getParent();
    }
  }

  private void removeChildrenWithStar(DefaultMutableTreeNode node, Set<Tag<?>> starredTags) {
    Enumeration<?> children = node.children();
    while (children.hasMoreElements()) {
      DefaultMutableTreeNode childNode = (DefaultMutableTreeNode) children.nextElement();
      Object userObject = childNode.getUserObject();
      if (userObject instanceof Tag<?> tag && tag.isStarred()) {
        unstarMatchingTags(tag, starredTags);
      }
      removeChildrenWithStar(childNode, starredTags);
    }
  }


  private void unstarMatchingTags(Tag<?> childTag, Set<Tag<?>> starredTags) {
    Set<Tag<?>> tagsToUnstar = starredTags.stream()
      .filter(tag -> tag.getTagHierarchyInPalette().equals(childTag.getTagHierarchyInPalette()))
      .peek(tag -> tag.setStarred(false))
      .collect(Collectors.toSet());
    starredTags.removeAll(tagsToUnstar);
  }

  private DefaultMutableTreeNode createTreeNodeStructure(Tag<?> rootTag) {
    DefaultMutableTreeNode rootUiTreeNode = new DefaultMutableTreeNode(rootTag);
    List<Tag<?>> subTagClasses = rootTag.getSubTagClasses();
    if (subTagClasses == null) {
      return rootUiTreeNode;
    }
    for (Tag<?> subTag : subTagClasses) {
      Class<?> subTagClazz = subTag.getClazz();
      if (subTagClazz.isAnnotationPresent(PaletteConfig.class)
          && subTagClazz.getAnnotation(PaletteConfig.class).showChildren()) {
        rootUiTreeNode.add(createTreeNodeStructure(subTag));
      }
      else {
        rootUiTreeNode.add(new DefaultMutableTreeNode(subTag));
      }
    }

    return rootUiTreeNode;
  }

  private DefaultMutableTreeNode createTreeNodeStructureFromList(Tag<?> rootTag, List<Tag<?>> groupedTags, List<Tag<?>> processedTags) {

    DefaultMutableTreeNode rootNode = new DefaultMutableTreeNode(rootTag);
    List<Tag<?>> children = findHierarchicalChildren(rootTag, groupedTags);

    for (Tag<?> child : children) {
      if (isTagAlreadyProcessed(child, processedTags)) {
        continue;
      }

      List<Tag<?>> subChildren = findHierarchicalChildren(child, children);
      if (!subChildren.isEmpty() && isLeafAttachable(child, rootTag)) {
        rootNode.add(createTreeNodeStructureFromList(child, subChildren, processedTags));
      } else if (isLeafAttachable(child, rootTag)) {
        rootNode.add(new DefaultMutableTreeNode(child));
        processedTags.add(child);
      }
    }

    return rootNode;
  }

  private static List<Tag<?>> findHierarchicalChildren(Tag<?> parentTag, List<Tag<?>> groupedTags) {
    return groupedTags.stream()
      .filter(tag -> tag.getTagHierarchyInPalette().contains(String.valueOf(parentTag.getName())))
      .toList();
  }

  private static boolean isTagAlreadyProcessed(Tag<?> tag, List<Tag<?>> processedTags) {
    Function<Tag<?>, String> getQualifiedTagName = tagToProcess -> tagToProcess.getTagHierarchyInPalette() + tagToProcess.getName();
    return ContainerUtil.exists(processedTags, processed -> getQualifiedTagName.apply(processed).equals(getQualifiedTagName.apply(tag)));
  }

  private static boolean isLeafAttachable(Tag<?> subTag, Tag<?> parentTag) {
    return subTag.getParentTagClass().equals(Scenario.class)
           || subTag.getParentTagClass().getSimpleName().equals(parentTag.getName());
  }

  private void addExpandListener() {
    addTreeExpansionListener(new TreeExpansionListener() {
      @Override
      public void treeExpanded(TreeExpansionEvent event) {
        SwingUtilities.invokeLater(PaletteTree.this::updateUI);
      }

      @Override
      public void treeCollapsed(TreeExpansionEvent event) {
        SwingUtilities.invokeLater(PaletteTree.this::updateUI);
      }
    });
  }

  @Override
  public void updateUI() {
    super.updateUI();
    invalidate();
  }

  private static class MyTreeCellEditor extends DefaultTreeCellEditor {
    private MyTreeCellEditor(JTree tree, DefaultTreeCellRenderer renderer) {
      super(tree, renderer);
    }

    @Override
    public Component getTreeCellEditorComponent(JTree tree, Object value, boolean isSelected, boolean expanded, boolean leaf, int row) {
      DefaultMutableTreeNode node = (DefaultMutableTreeNode)value;
      return TagPaletteFactory.create(node);
    }

    @Override
    public boolean isCellEditable(EventObject anEvent) {
      return true;
    }

    @Override
    public boolean shouldSelectCell(EventObject anEvent) {
      return false;
    }

    @Override
    public boolean stopCellEditing() {
      return true;
    }
  }

  public int getPreferredHeight() {
    return getPreferredSize().height;
  }
}
