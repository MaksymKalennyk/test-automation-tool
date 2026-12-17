// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.control.PanelControl;
import com.intellij.openapi.fileEditor.impl.shared.ui.ResizableCardLayout;
import com.intellij.openapi.fileEditor.impl.shared.ui.TabButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.UiSettingsFileEditor;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiSettingsContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums.UiSettingsPanel;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.BrowserStackLoginTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.WebConfigTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.CONTROL_CLIENT_KEY;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.INTEGRATION_PANEL_TYPE_KEY;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil.addComponentWithHorizontalStrut;

public class UiSettingsService {

  private final UiSettingsContext editorContext;
  private final JBScrollPane mainScrollPane;
  private final ParsingService parsingService;
  private final UiSettingsFileEditor uiSettingsFileEditor;


  public UiSettingsService(UiSettingsContext editorContext, JBScrollPane scrollPane, ParsingService parsingService, UiSettingsFileEditor editor) {
    this.editorContext = editorContext;
    this.mainScrollPane = scrollPane;
    this.parsingService = parsingService;
    this.uiSettingsFileEditor = editor;
  }

  public ParsingService getParsingService() {
    return parsingService;
  }

  public void initView() {
    createUIFromDocument();
  }

  public UiSettingsContext getEditorContext() {
    return editorContext;
  }

  public JBScrollPane getMainScrollPane() {
    return mainScrollPane;
  }

  public UiSettingsFileEditor getUiSettingsFileEditor() {
    return uiSettingsFileEditor;
  }

  public void disposePanel() {
    mainScrollPane.getViewport().removeAll();
    mainScrollPane.revalidate();
    mainScrollPane.repaint();
  }

  public void createUIFromDocument() {
    if (parsingService.getDom() != null) {
      createMainPanel();
    }
  }

  private void createMainPanel() {
    CardLayout cardLayout = new ResizableCardLayout();
    JBPanel<?> contentPanel = createContentPanel(cardLayout);
    JBPanel<?> configTabsPanel = createConfigTabsPanel(cardLayout, contentPanel);

    JBPanel<?> mainPanel = new JBPanel<>(new BorderLayout());
    mainPanel.setBorder(JBUI.Borders.empty(15, 25));
    UiPanelUtil.composeWrapperPanel(mainPanel, configTabsPanel, contentPanel);

    mainScrollPane.setViewportView(mainPanel);

    PanelStateRestorer.restoreUiConfigPanels(configTabsPanel, editorContext.getRestoredPanelStateHolder());
  }

  private JBPanel<?> createContentPanel(CardLayout cardLayout) {
    Element elem = parsingService.getDom().getDocumentElement();
    SavedXmlNodesHolder xmlNodesHolder = getEditorContext().getSavedXmlNodesHolder();
    Node webConfigNode = UiSettingsXmlUtil.getConfigNode(TestlumConfigurationTagNamesBundle.message("ui-settings.web"), elem, xmlNodesHolder);
    xmlNodesHolder.setWebNode(webConfigNode);
    Node mobileConfigNode = UiSettingsXmlUtil.getConfigNode(TestlumConfigurationTagNamesBundle.message("ui-settings.mobilebrowser"), elem, xmlNodesHolder);
    xmlNodesHolder.setMobileBrowserNode(mobileConfigNode);
    Node nativeConfigNode = UiSettingsXmlUtil.getConfigNode(TestlumConfigurationTagNamesBundle.message("ui-settings.native"), elem, xmlNodesHolder);
    xmlNodesHolder.setNativeNode(nativeConfigNode);
    Node browserStackLoginNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login"), elem, false);

    JBPanel<?> webConfigContent = WebConfigTabCreator.createWebConfigContent(webConfigNode, editorContext.getRestoredPanelStateHolder(), this);
    JBPanel<?> mobileContent = PanelCreator.createConfigContent(mobileConfigNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.mobilebrowser"), this);
    JBPanel<?> nativeContent = PanelCreator.createConfigContent(nativeConfigNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.native"), this);
    JBPanel<?> browserStackLoginContent = BrowserStackLoginTabCreator.createBrowserStackLoginContent(browserStackLoginNode);

    JBPanel<?> contentPanel = new JBPanel<>(cardLayout);
    contentPanel.putClientProperty(UiSettingsConstants.UI_SETTINGS_CONTEXT_KEY, getEditorContext());
    contentPanel.setOpaque(false);
    contentPanel.add(webConfigContent, UiSettingsConstants.WEB_CONFIG_TAB_CONSTRAINT);
    contentPanel.add(mobileContent, UiSettingsConstants.MOBILE_CONFIG_TAB_CONSTRAINT);
    contentPanel.add(nativeContent, UiSettingsConstants.NATIVE_CONFIG_TAB_CONSTRAINT);
    contentPanel.add(browserStackLoginContent, UiSettingsConstants.BROWSER_STACK_LOGIN_TAB_CONSTRAINT);

    PanelStateRestorer.restoreExpandedPanelState(webConfigContent, editorContext.getRestoredPanelStateHolder());
    return contentPanel;
  }

  private JBPanel<?> createConfigTabsPanel(CardLayout cardLayout, JPanel content) {
    JBPanel<?> configTabsPanel = new JBPanel<>();
    configTabsPanel.setLayout(new BoxLayout(configTabsPanel, BoxLayout.X_AXIS));
    configTabsPanel.setOpaque(false);

    ButtonGroup group = new ButtonGroup();
    TabButton webConfig = createTabButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig"));
    group.add(webConfig);
    TabButton mobileConfig = createTabButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.tab.title.mobilebrowser"));
    group.add(mobileConfig);
    TabButton nativeConfig = createTabButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.native"));
    group.add(nativeConfig);
    TabButton browserStackLogin = createTabButton(TestlumConfigurationUiLabelsBundle.message("ui-settings.browserstack-login"));
    group.add(browserStackLogin);
    browserStackLogin.putClientProperty("browserstack_login", "tab");

    UiSettingsUIUtil.updateBrowserStackLoginTabVisibility(browserStackLogin, content);
    Document domDocument = parsingService.getDom();
    if (domDocument != null && domDocument.getDocumentElement() != null) {
      Element elem = domDocument.getDocumentElement();
      Node browserStackLoginNode = XMLUtil.findNodeByName(
        TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login"),
        elem,
        false
      );

      if (browserStackLoginNode != null) {
        browserStackLogin.setVisible(true);
      }
    }

    addConfigTabListener(webConfig, configTabsPanel, content, cardLayout, UiSettingsConstants.WEB_CONFIG_TAB_CONSTRAINT,
                         editorContext.getRestoredPanelStateHolder(), UiSettingsPanel.WEB_CONFIG_TAB);
    addConfigTabListener(mobileConfig, configTabsPanel, content, cardLayout, UiSettingsConstants.MOBILE_CONFIG_TAB_CONSTRAINT,
                         editorContext.getRestoredPanelStateHolder(), UiSettingsPanel.MOBILE_CONFIG_TAB);
    addConfigTabListener(nativeConfig, configTabsPanel, content, cardLayout, UiSettingsConstants.NATIVE_CONFIG_TAB_CONSTRAINT,
                         editorContext.getRestoredPanelStateHolder(), UiSettingsPanel.NATIVE_CONFIG_TAB);
    addConfigTabListener(browserStackLogin, configTabsPanel, content, cardLayout, UiSettingsConstants.BROWSER_STACK_LOGIN_TAB_CONSTRAINT,
                         editorContext.getRestoredPanelStateHolder(), UiSettingsPanel.BROWSERSTACK_LOGIN_TAB);
    webConfig.setSelected(true);

    addComponentWithHorizontalStrut(configTabsPanel, webConfig);
    addComponentWithHorizontalStrut(configTabsPanel, mobileConfig);
    addComponentWithHorizontalStrut(configTabsPanel, nativeConfig);
    addComponentWithHorizontalStrut(configTabsPanel, browserStackLogin);
    return configTabsPanel;
  }

  private TabButton createTabButton(String title) {
    TabButton tabPanel = new TabButton(title);
    tabPanel.putClientProperty("UiSettings.Tab", UiSettingsPanel.fromUiLabel(title));
    return tabPanel;
  }

  public static void addConfigTabListener(TabButton tabButton,
                                          JBPanel<?> parent,
                                          JPanel contentPanel,
                                          CardLayout cardLayout,
                                          String cardKey,
                                          RestoredPanelStateHolder stateHolder,
                                          UiSettingsPanel tab) {
    tabButton.addActionListener(new ConfigTabMouseListener(tabButton, parent, contentPanel, cardLayout, cardKey, stateHolder));
    setActionControlForPanel(cardLayout, contentPanel, tab, parent, tabButton);
  }

  private static void setActionControlForPanel(CardLayout cardLayout,
                                               JPanel contentPanel,
                                               UiSettingsPanel tab,
                                               JBPanel<?> parent,
                                               JComponent tabButton) {
    PanelControl control = expand -> togglePanel(expand, cardLayout,  contentPanel, tab, parent);
    tabButton.putClientProperty(CONTROL_CLIENT_KEY, control);
    tabButton.putClientProperty(INTEGRATION_PANEL_TYPE_KEY, tab);
  }

  private static void togglePanel(boolean expand,
                                  CardLayout cardLayout,
                                  JPanel contentPanel,
                                  UiSettingsPanel tab,
                                  JBPanel<?> parent) {
    if (expand) {
      cardLayout.show(contentPanel, tab.getConfigXmlName());
    }
    parent.revalidate();
    parent.repaint();
    contentPanel.revalidate();
    contentPanel.repaint();
  }

  private record ConfigTabMouseListener(TabButton tabButton,
                                        JBPanel<?> parent,
                                        JPanel contentPanel,
                                        CardLayout cardLayout,
                                        String cardKey,
                                        RestoredPanelStateHolder stateHolder) implements ActionListener {

    @Override
    public void actionPerformed(ActionEvent e) {
      cardLayout.show(contentPanel, cardKey);

      closeNotSelectedTabsOfIntegrations(parent.getComponents());
      tabButton.setSelected(true);
      stateHolder.toggleGeneralPanelExpandedState(UiSettingsPanel.fromXmlTagName(cardKey), true);

      parent.revalidate();
      parent.repaint();
      contentPanel.revalidate();
      contentPanel.repaint();
    }

    private void closeNotSelectedTabsOfIntegrations(final Component[] components) {
      Arrays.stream(components)
        .filter(TabButton.class::isInstance)
        .forEach(component -> {
          TabButton jComponent = (TabButton)component;
          jComponent.setSelected(false);
          stateHolder.toggleGeneralPanelExpandedState((UiSettingsPanel)jComponent.getClientProperty("UiSettings.Tab"),
                                                      false);
        }
        );
    }
  }
}
