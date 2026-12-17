// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagCatalogueGroup;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.TestlumCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.WebCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.MobileBrowserCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.ui.NativeCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.DatabasesCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.MessagingCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.QueueCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.AWSCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.groupItemImpl.OtherCatalogueGroupItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.starred.StarredItemsManagerImpl;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.tagTree.PaletteTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.setting.AppSettingsHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;

import javax.swing.*;
import javax.swing.event.TreeSelectionEvent;
import javax.swing.event.TreeSelectionListener;
import javax.swing.tree.TreePath;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public class TagCatalogueWindow extends JPanel {

  private final Project project;
  private final List<TagCatalogueGroupHeader> groupHeaders = new ArrayList<>();
  private final Set<TagCatalogueGroup> groups = new LinkedHashSet<>();
  private final JBScrollPane allItemsPanel = new JBScrollPane();
  private final JBScrollPane starredItemsPanel = new JBScrollPane();
  private final TreeSelectionListener myListSelectionListener = new MyTreeSelectionListener();
  private final JBScrollPane myTabbedPane = new JBScrollPane();
  private final AppSettingsHolder appSettingsHolder = AppSettingsHolder.getInstance();
  private final AtomicBoolean initialized = new AtomicBoolean(false);

  public TagCatalogueWindow(Project project) {
    this.project = project;

    setLayout(new GridLayout(1, 1));
    add(myTabbedPane);
    allItemsPanel.setBorder(null);

    addHierarchyListener(e -> {
      if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing() && !initialized.get()) {
        initialized.set(true);
        SwingUtilities.invokeLater(this::refreshPalette);
      }
    });

    appSettingsHolder.addPropertyChangeListener(evt -> {
      if (AppSettingsHolder.IS_STARRED_ENABLED_KEY.equals(evt.getPropertyName())) {
        SwingUtilities.invokeLater(this::refreshPalette);
      }
    });
  }

  public void refreshPalette() {
    groupHeaders.clear();
    groups.clear();

    JPanel panel = new JPanel(new VerticalFlowLayout());

    JPanel groupsPanel = new JPanel(new BorderLayout());
    JLabel commandsLabel = new JLabel(appSettingsHolder.getIsStarredEnabled() ?
                                      TestlumIdeBundle.message("palette.title.commands.starred") :
                                      TestlumIdeBundle.message("palette.title.commands.all"));
    commandsLabel.setFont(commandsLabel.getFont().deriveFont(Font.BOLD));
    commandsLabel.setBorder(JBUI.Borders.emptyLeft(10));
    JLabel star = new JLabel(appSettingsHolder.getIsStarredEnabled() ? AllIcons.Actions.StarWhite2 : AllIcons.Actions.StarWhiteEmpty2);
    star.setToolTipText(appSettingsHolder.getIsStarredEnabled() ? "Close starred" : "Open starred");
    star.setBorder(JBUI.Borders.emptyRight(26));

    star.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        boolean isStarredEnabled = appSettingsHolder.getIsStarredEnabled();
        appSettingsHolder.setIsStarredEnabled(!isStarredEnabled);
      }
    });

    groupsPanel.add(commandsLabel, BorderLayout.WEST);
    groupsPanel.add(star, BorderLayout.EAST);

    panel.add(groupsPanel);

    JComponent items = createItemsContentWindow(appSettingsHolder.getIsStarredEnabled());
    panel.add(items);
    myTabbedPane.setViewportView(panel);

    SwingUtilities.invokeLater(() -> {
      panel.revalidate();
      panel.repaint();
    });
  }

  private JComponent createItemsContentWindow(boolean starredOnlyItems) {
    JComponent itemsContentWindow = new TagCatalogueContentWindow();
    List<TagCatalogueGroup> itemGroups = collectGroups();
    for (TagCatalogueGroup group : itemGroups) {
      if (starredOnlyItems) {
        addStarredGroupToControl(group, itemsContentWindow);
      } else {
        addGroupToControl(group, itemsContentWindow);
      }
    }
    return itemsContentWindow;
  }

  public void refreshStarredTags() {
    allItemsPanel.setViewportView(createItemsContentWindow(false));
    starredItemsPanel.setViewportView(createItemsContentWindow(true));
    allItemsPanel.revalidate();
    allItemsPanel.repaint();
    starredItemsPanel.revalidate();
    starredItemsPanel.repaint();
  }

  private void addGroupToControl(final TagCatalogueGroup group, final JComponent control) {
    createPaletteTree(group, null, control);
  }

  private void addStarredGroupToControl(final TagCatalogueGroup group, final JComponent control) {
    Set<Tag<?>> starredTags = StarredItemsManagerImpl.getInstance().readStarredItemsFromFile();
    List<Tag<?>> groupedTags = starredTags.stream()
      .filter(tag -> group.getClass().equals(tag.getBelongsToGroup()))
      .toList();
    if (!groupedTags.isEmpty()) {
      createPaletteTree(group, groupedTags, control);
    }
  }

  private void createPaletteTree(final TagCatalogueGroup group, List<Tag<?>> predefinedTags, final JComponent control) {
    TagCatalogueGroupHeader groupHeader = new TagCatalogueGroupHeader(group);
    groupHeaders.add(groupHeader);
    groups.add(group);
    control.add(groupHeader);
    PaletteTree tree = (predefinedTags == null) ? new PaletteTree(group) : new PaletteTree(group, predefinedTags);
    control.add(tree);
    groupHeader.setComponentList(tree);
    tree.addTreeSelectionListener(myListSelectionListener);
  }

  private List<TagCatalogueGroup> collectGroups() {
    List<TagCatalogueGroup> catalogueGroups = new ArrayList<>();
    catalogueGroups.add(new TestlumCatalogueGroupItem());
    catalogueGroups.add(new WebCatalogueGroupItem());
    catalogueGroups.add(new MobileBrowserCatalogueGroupItem());
    catalogueGroups.add(new NativeCatalogueGroupItem());
    catalogueGroups.add(new DatabasesCatalogueGroupItem());
    catalogueGroups.add(new MessagingCatalogueGroupItem());
    catalogueGroups.add(new QueueCatalogueGroupItem());
    catalogueGroups.add(new AWSCatalogueGroupItem());
    catalogueGroups.add(new OtherCatalogueGroupItem());
    return catalogueGroups;
  }

  public Project getProject() {
    return project;
  }

  private class MyTreeSelectionListener implements TreeSelectionListener {
    @Override
    public void valueChanged(final TreeSelectionEvent e) {
      PaletteTree sourceTree = (PaletteTree)e.getSource();
      TreePath[] paths = e.getPaths();
      for (TreePath path : paths) {
        if (sourceTree.isPathSelected(path)) {
          for (TagCatalogueGroupHeader group : groupHeaders) {
            if (group.getComponentTree() != sourceTree) {
              group.getComponentTree().clearSelection();
            }
          }
          break;
        }
      }
    }
  }
}
