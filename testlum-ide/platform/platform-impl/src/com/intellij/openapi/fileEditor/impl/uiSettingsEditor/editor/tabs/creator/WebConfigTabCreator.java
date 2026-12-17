// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.enums.UiSettingsPanel;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service.UiSettingsService;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser.BrowserPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser.BrowserUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.WebPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.*;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil.getNextAliasFromExisting;

public class WebConfigTabCreator {

  public static JBPanel<?> createWebConfigContent(Node webNode, RestoredPanelStateHolder stateHolder, UiSettingsService service) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);
    UiSettingsNodeHelper.generateWebNodes(webNode);

    JPanel generalConfigsPanel = PanelCreator.createGeneralConfigsPanel(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig"),
                                                                        webNode, VALIDATOR, service);
    JPanel browsersPanel = createBrowsersPanel(webNode, stateHolder);
    JPanel emptyPanel = new JPanel();
    emptyPanel.setOpaque(false);

    JBPanel<?> webConfigPanel = new JBPanel<>(new GridBagLayout());
    webConfigPanel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 1.0;
    gbc.anchor = GridBagConstraints.NORTHWEST;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = JBUI.insets(10, 0);
    webConfigPanel.add(generalConfigsPanel, gbc);

    gbc.gridy++;
    webConfigPanel.add(browsersPanel, gbc);

    gbc.weighty = 1.0;
    gbc.gridy++;
    webConfigPanel.add(emptyPanel, gbc);

    return webConfigPanel;
  }

  private static JPanel createBrowsersPanel(Node webNode, RestoredPanelStateHolder stateHolder) {
    Node rootNode = webNode.getParentNode();
    Node browsersNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browsers"), webNode, true);

    JBLabel addNewBrowserLabel = new JBLabel("Add browser");
    addNewBrowserLabel.setBorder(JBUI.Borders.empty(10));
    addNewBrowserLabel.setIcon(AllIcons.Testlum.Icons.Plus_icon_white);
    addNewBrowserLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    JBPanel<?> browsersSettingsPanel = createBrowsersSettingsPanel(addNewBrowserLabel);

    JBPanel<?> browsersListPanel = createBrowserListPanel(webNode, rootNode, browsersNode, stateHolder);
    browsersSettingsPanel.add(browsersListPanel, BorderLayout.CENTER);
    browsersListPanel.setVisible(true);
    BrowserUtil.setupAddNewBrowserButton(addNewBrowserLabel, browsersListPanel, webNode, rootNode, browsersNode, stateHolder);

    JSeparator separator = UiSettingsUIUtil.createSeparator();
    JButton detailsButton = UiSettingsUIUtil
      .createDetailsButton(browsersSettingsPanel, separator, stateHolder, UiSettingsPanel.BROWSERS_PANEL);
    if (!detailsButton.isSelected()) {
      detailsButton.doClick();
    }
    JPanel browsersHeadPanel = WebPanelCreator
      .createBrowsersHeadPanel(TestlumConfigurationUiLabelsBundle.message("ui-settings.webconfig.browsers"), separator, detailsButton);

    JPanel browsersPanel = new ConfigRoundedPanel(new BorderLayout(), 0, 15, CONFIG_SUBPANEL_COLOR);
    RoundedLineBorder roundedBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    browsersPanel.setBorder(new CompoundBorder(roundedBorder, JBUI.Borders.empty(0, 10)));

    UiSettingsUIUtil.setActionControlForPanel(browsersPanel, detailsButton, browsersSettingsPanel, separator);
    browsersPanel.add(browsersHeadPanel, BorderLayout.NORTH);
    browsersPanel.add(browsersSettingsPanel, BorderLayout.CENTER);
    UiSettingsNodeHelper.cleanupWebStructureIfEmpty(webNode);
    return browsersPanel;
  }

  public static JBPanel<?> createBrowsersSettingsPanel(JComponent addButton) {
    JBPanel<?> browsersSettingsPanel = UiPanelUtil.createContentWrapper();
    browsersSettingsPanel.setBorder(JBUI.Borders.emptyBottom(10));

    JBPanel<?> header = UiPanelUtil.createContentWrapper();
    header.setOpaque(false);
    header.setBorder(JBUI.Borders.emptyBottom(10));
    header.add(addButton, BorderLayout.WEST);

    browsersSettingsPanel.add(header, BorderLayout.NORTH);

    return browsersSettingsPanel;
  }

  public static JBPanel<?> createBrowserListPanel(Node webNode, Node rootNode, Node browsersNode, RestoredPanelStateHolder stateHolder) {
    JBPanel<?> browsersListPanel = PanelUiHelper.createBoxLayoutYAxisPanel();

    if (!XMLUtil.getChildElements(browsersNode).isEmpty()) {
      addExistingBrowsers(browsersNode, browsersListPanel, stateHolder);
    }
    return browsersListPanel;
  }

  public static void addDefaultBrowser(Node webNode,
                                       Node rootNode,
                                       Node browsersNode,
                                       JBPanel<?> browsersListPanel,
                                       RestoredPanelStateHolder stateHolder) {
    JButton collapseButton = UiSettingsUIUtil.createCollapseButton();
    JPanel collapseButtonWrapper = UiSettingsUIUtil.createBorderWestWrapper(collapseButton);

    String defaultBrowserName = BROWSER_TYPE_DEFAULT;

    Set<String> usedAliases = BrowserUtil.collectUsedBrowserAliases(browsersNode, browsersListPanel);

    String defaultAlias = getNextAliasFromExisting(WEB_ALIAS_DEFAULT, usedAliases);

    Node browser = UiSettingsNodeHelper.createAndAppendNode(browsersNode, defaultBrowserName);
    JBPanel<?> tabsAndCardsPanel =
      BrowserPanelCreator.createBrowsersTabsAndCards(browser, collapseButtonWrapper, defaultBrowserName, browsersListPanel);
    tabsAndCardsPanel.setVisible(true);

    BrowserUtil.applyDefaultAliasAndWindowSize(tabsAndCardsPanel, defaultAlias, StringUtils.EMPTY);

    String expansionKey = EMPTY_BROWSER_ALIAS_PREFIX + XMLUtil.findNodeIndex(browsersNode, browser);

    JBPanel<?> browserCardWrapper = BrowserPanelCreator.createBrowserPreviewPanel(
      defaultBrowserName,
      tabsAndCardsPanel,
      collapseButtonWrapper,
      false,
      webNode,
      browsersNode,
      stateHolder,
      expansionKey,
      browsersListPanel
    );
    browserCardWrapper.putClientProperty(UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_VALUE);

    BrowserUtil.setupCollapseButtonListener(collapseButton, collapseButtonWrapper, tabsAndCardsPanel, browserCardWrapper, browsersNode, rootNode, webNode, stateHolder, expansionKey, browser);
    browsersListPanel.add(browserCardWrapper);
  }

  public static void addExistingBrowsers(Node browsersNode, JBPanel<?> browsersListPanel, RestoredPanelStateHolder stateHolder) {
    Node webNode = browsersNode.getParentNode().getParentNode();
    Node rootNode = webNode.getParentNode();
    List<Element> browsersList = XMLUtil.getChildElements(browsersNode);
    for (Node browser : browsersList) {
      JButton collapseButton = UiSettingsUIUtil.createCollapseButton();
      JPanel collapseButtonWrapper = UiSettingsUIUtil.createBorderWestWrapper(collapseButton);
      String browserName = browser.getNodeName();

      String alias = XMLUtil.getNodeAttributeValue(browser, "alias");
      JBPanel<?> browsersTabsAndCardsPanel =
        BrowserPanelCreator.createBrowsersTabsAndCards(browser, collapseButtonWrapper, browserName, browsersListPanel);
      browsersTabsAndCardsPanel.setVisible(false);

      String expansionKey = EMPTY_BROWSER_ALIAS_PREFIX + XMLUtil.findNodeIndex(browsersNode, browser);

      JBPanel<?> browserPreviewPanel = BrowserPanelCreator.createBrowserPreviewPanel(
        browserName,
        browsersTabsAndCardsPanel,
        collapseButtonWrapper,
        true,
        webNode,
        browsersNode,
        stateHolder,
        expansionKey,
        browsersListPanel
      );
      browserPreviewPanel.putClientProperty(UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_VALUE);

      BrowserUtil.setupCollapseButtonListener(collapseButton, collapseButtonWrapper, browsersTabsAndCardsPanel, browserPreviewPanel, browsersNode, rootNode, webNode, stateHolder, expansionKey, browser);
      browsersListPanel.add(browserPreviewPanel);
    }
  }
}
