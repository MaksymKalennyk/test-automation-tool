// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.LocatorsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.context.LocatorsUiServiceContext;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.search.LocatorSearchService;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.LocatorDetailsPanelRenderer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.renderer.LocatorEntityPanelRenderer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.entity.LocatorsFileType;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsDetailsPanel;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.ui.LocatorsEntityPanel;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.ResizableCardLayout;
import com.intellij.openapi.fileEditor.impl.shared.util.TabsUiUtil;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.AsyncProcessIcon;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Document;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector.LocatorUiConstants.*;

public class LocatorsEditorUiService {

  private final LocatorsPreviewFileEditor fileEditor;
  private final LocatorSearchService locatorSearchService;
  private final LocatorsUiServiceContext uiContext;
  private final JBScrollPane mainScrollPane;

  private final JBPanel<?> tabPanel = new JBPanel<>(new FlowLayout(FlowLayout.LEFT, 10, 12));
  private final CardLayout cardLayout = new ResizableCardLayout();
  private final JBPanel<?> contentPanel = new JBPanel<>(cardLayout);

  private boolean isPageEditor = false;

  private LocatorEntityPanelRenderer entityPanelRenderer;

  public LocatorsEditorUiService(final LocatorsPreviewFileEditor fileEditor, final JBScrollPane mainScrollPane) {
    this.mainScrollPane = mainScrollPane;
    this.fileEditor = fileEditor;
    this.uiContext = new LocatorsUiServiceContext();
    this.locatorSearchService = new LocatorSearchService(contentPanel);
  }

  public JPanel createLoadingPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.add(new AsyncProcessIcon(UI_EDITOR_LOADING_MESSAGE), new GridBagConstraints());
    this.mainScrollPane.getViewport().setView(panel);
    return panel;
  }

  public void initView() {
    createTabbedPane();
    createTabs();
  }

  public void disposePanel() {
    this.tabPanel.removeAll();
    this.mainScrollPane.getViewport().removeAll();
    this.mainScrollPane.revalidate();
    this.mainScrollPane.repaint();
  }

  private void createTabbedPane() {
    JBPanel<?> mainJPanel = new JBPanel<>(new BorderLayout());
    mainJPanel.setBorder(JBUI.Borders.empty(10));

    JBPanel<?> contentWrapperPanel = new JBPanel<>(new BorderLayout());
    Border padding = JBUI.Borders.empty(5);
    contentWrapperPanel.setBorder(padding);
    contentWrapperPanel.add(this.tabPanel, BorderLayout.NORTH);
    contentWrapperPanel.add(this.contentPanel, BorderLayout.CENTER);
    mainJPanel.add(contentWrapperPanel, BorderLayout.CENTER);

    this.tabPanel.setOpaque(false);
    this.contentPanel.setOpaque(false);

    this.mainScrollPane.setViewportView(mainJPanel);
    this.uiContext.setMainJPanel(mainJPanel);
  }

  private void createTabs() {
    Document xmlDocument = this.fileEditor.getDomDocument();
    ButtonGroup group = new ButtonGroup();
    if (xmlDocument != null && xmlDocument.getDocumentElement() != null) {
      LocatorsFileType locatorsFileType = LocatorsFileType.fromRootTagName(xmlDocument.getDocumentElement().getNodeName());
      createLocatorEntityPanel(locatorsFileType);
      createLocatorDetailsPanel(locatorsFileType, group);
      processTabSwitching(group, LOCATOR_SECTION);
      restoreSelectedTab(group);
    } else {
      String rootTagName = this.isPageEditor ? "page" : "component";
      LocatorsXmlUtil.initDefaultLocatorFileStructure(xmlDocument, fileEditor.getFile().toNioPath(), rootTagName);
    }
  }

  private void restoreSelectedTab(ButtonGroup group) {
    String savedTab = PropertiesComponent.getInstance().getValue(getStorageKey());
    String tabToOpen;
    if (savedTab != null) {
      if (savedTab.equals(LOCATOR_DETAILS) && !isPageEditor) {
        tabToOpen = LOCATOR_SECTION;
      } else {
        tabToOpen = savedTab;
      }
    } else {
      tabToOpen = this.isPageEditor ? LOCATOR_DETAILS : LOCATOR_SECTION;
    }
    this.cardLayout.show(this.contentPanel, tabToOpen);
    TabsUiUtil.selectButtonInGroup(group, tabToOpen);
  }

  private void createLocatorEntityPanel(LocatorsFileType locatorsFileType) {
    LocatorsEntityPanel entityPanel = new LocatorsEntityPanel();
    entityPanel.setLayout(new BorderLayout());
    entityPanel.setOpaque(false);
    this.contentPanel.add(entityPanel, LOCATOR_SECTION);
    this.entityPanelRenderer = new LocatorEntityPanelRenderer(entityPanel, fileEditor, locatorsFileType, locatorSearchService);
    this.uiContext.setEntityPanel(entityPanel);
  }

  private void createLocatorDetailsPanel(LocatorsFileType locatorsFileType, ButtonGroup group) {
    if (locatorsFileType == LocatorsFileType.PAGE) {
      LocatorsDetailsPanel detailsPanel = new LocatorsDetailsPanel();
      detailsPanel.setLayout(new BorderLayout());
      detailsPanel.setOpaque(false);
      this.contentPanel.add(detailsPanel, LOCATOR_DETAILS);
      new LocatorDetailsPanelRenderer(detailsPanel, fileEditor.getDomDocument());
      this.uiContext.setDetailsPanel(detailsPanel);
      processTabSwitching(group, LOCATOR_DETAILS);
      this.isPageEditor = true;
    }
  }

  private void processTabSwitching(ButtonGroup group, String tabName) {
    TabsUiUtil.addTabButton(group, tabName, this.tabPanel, getStorageKey(),
                            () -> this.cardLayout.show(this.contentPanel, tabName));
  }

  public JBScrollPane getMainScrollPane() {
    return this.mainScrollPane;
  }

  public LocatorEntityPanelRenderer getEntityPanelRenderer() {
    return this.entityPanelRenderer;
  }

  public void clearMainScrollPane() {
    this.mainScrollPane.removeAll();
    this.mainScrollPane.getViewport().setView(null);
  }

  private String getStorageKey() {
    return "LocatorsSelectedTab." + this.fileEditor.getFile().getPath();
  }
}
