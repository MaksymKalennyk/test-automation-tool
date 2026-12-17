// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.PanelUiHelper;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsUiButtonsUtils;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.ui.ResizableCardLayout;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.BrowserContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browserType.BrowserTypePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.CapabilitiesPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.WebPanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.CompoundBorder;

import java.awt.*;
import java.util.concurrent.atomic.AtomicReference;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.CONFIG_PANELS_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil.isSafariBrowser;

public class BrowserPanelCreator {

  public static JBPanel<?> createBrowserPreviewPanel(String browserName,
                                                     JBPanel<?> browserConfigPanel,
                                                     JPanel collapseButtonWrapper,
                                                     boolean showBrowserIcon,
                                                     Node webNode,
                                                     Node browsersNode,
                                                     RestoredPanelStateHolder stateHolder,
                                                     String alias,
                                                     JBPanel<?> browserListPanel) {
    boolean isExpanded = false;
    if (stateHolder != null && StringUtils.isNotBlank(alias)) {
      isExpanded = stateHolder.isBrowserExpanded(alias);
    }

    JLabel minusButton = LocatorsUiButtonsUtils.createMinusButton();
    JBLabel browserIcon = BrowserUtil.createBrowserIconLabel(browserName, showBrowserIcon, isExpanded, stateHolder, alias,
                                                             browserConfigPanel, collapseButtonWrapper,minusButton);

    JBPanel<?> browserPreviewPanel = new ConfigRoundedPanel(new BorderLayout(), 0, 15, CONFIG_PANELS_COLOR);
    RoundedLineBorder roundedBorder = new RoundedLineBorder(Color.GRAY, 1, 15);
    browserPreviewPanel.setBorder(new CompoundBorder(roundedBorder, JBUI.Borders.empty(10)));

    JBPanel<?> wrapper = UiPanelUtil.createContentWrapper();
    wrapper.setBorder(JBUI.Borders.emptyTop(10));
    wrapper.add(browserPreviewPanel);

    BrowserUtil.addMinusButtonListener(minusButton, wrapper, browsersNode, webNode, stateHolder, alias, browserListPanel);
    minusButton.setVisible(!isExpanded && showBrowserIcon);

    if (isExpanded) {
      browserConfigPanel.setVisible(true);
      collapseButtonWrapper.setVisible(true);
    }
    browserPreviewPanel.add(browserIcon, BorderLayout.WEST);
    browserPreviewPanel.add(browserConfigPanel, BorderLayout.CENTER);
    browserPreviewPanel.add(minusButton, BorderLayout.EAST);
    return wrapper;
  }

  public static JBPanel<?> createBrowserConfigPanel(Node browserNode, String browserName, JBPanel<?> browsersListPanel) {
    browserNode = BrowserUtil.matchesBrowser(browserNode, browserName)
                  ? browserNode
                  : null;

    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

    JBPanel<?> browserConfigPanel = new JBPanel<>();
    browserConfigPanel.setLayout(new BoxLayout(browserConfigPanel, BoxLayout.Y_AXIS));
    browserConfigPanel.setOpaque(false);

    JBPanel<?> browserTypesPanel = BrowserTypePanelCreator.createBrowserTypesPanel(browserNode);

    BrowserContext browserContext = new BrowserContext();

    browserConfigPanel.add(Box.createVerticalStrut(10));
    JBPanel<?> browserSettingsPanel = createBrowserSettingsPanel(browserNode, browserContext, browserName);
    JBPanel<?> aliasWindowSizePanel = createAliasWindowSizeSettingsPanel(browserNode, VALIDATOR, browserContext, browsersListPanel);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserConfigPanel, browserSettingsPanel);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserConfigPanel, aliasWindowSizePanel);
    UiSettingsUIUtil.addComponentWithVerticalStrut(browserConfigPanel, browserTypesPanel);
    TextFieldValidator validator = new TextFieldValidator(Disposer.newDisposable());
    UiSettingsUIUtil.addComponentWithVerticalStrut(
      browserConfigPanel,
      CapabilitiesPanelCreator.otherCapabilitiesPanel(browserNode, browsersListPanel, validator));

    if (browserNode != null && !isSafariBrowser(browserNode)) {
      browserConfigPanel.add(WebPanelCreator.argumentsPanel(browserNode, browserName, browsersListPanel, validator));
    }

    browserName = "DEFAULT";//test
    browserConfigPanel.putClientProperty("BrowserConfig", String.format("%s.%s", "Panel.", browserName));
    browserConfigPanel.putClientProperty("BrowserConfig.Context", browserContext);
    browserConfigPanel.putClientProperty("BrowserSettings.Panel", browserSettingsPanel);
    return browserConfigPanel;
  }

  private static JBPanel<?> createBrowserSettingsPanel(Node browserNode, BrowserContext browserContext, String browserName) {
    Node enabledNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("config.enabled"), browserNode, "true");
    Node maximizedBrowserWindowNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.maximized-browser-window"), browserNode);
    JBPanel<?> browserSettingsPanel = PanelUiHelper.createBoxLayoutXAxisPanel();
    browserSettingsPanel.setBorder(JBUI.Borders.empty(10, 0));
    JBPanel<?> enabledButton = UiSettingsUIUtil.createToggleButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("config.enabled"),
                                                                            enabledNode);
    JBPanel<?> maximizedBrowserWindowButton = UiSettingsUIUtil.createToggleButtonWithLabel(
      TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.maximized-browser-window"), maximizedBrowserWindowNode);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browserSettingsPanel, enabledButton, 20);
    BrowserUtil.addHeadlessModeButton(browserContext, browserSettingsPanel, browserNode, browserName);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browserSettingsPanel, maximizedBrowserWindowButton, 20);
    BrowserUtil.addKeepDownloadedFilesButton(browserContext, browserSettingsPanel, browserNode);
    browserSettingsPanel.add(Box.createHorizontalGlue());

    browserContext.setEnabledButton(UiSettingsUIUtil.getToggleButtonFromWrapper(enabledButton));
    browserContext.setMaximizedBrowserWindowButton(UiSettingsUIUtil.getToggleButtonFromWrapper(maximizedBrowserWindowButton));
    return  browserSettingsPanel;
  }

  private static JBPanel<?> createAliasWindowSizeSettingsPanel(Node browserNode, TextFieldValidator VALIDATOR, BrowserContext browserContext, JBPanel browsersListPanel) {
    Node aliasNode = UiSettingsNodeHelper.findAttribute(TestlumConfigurationTagNamesBundle.message("ui-settings.alias"), browserNode);
    if (aliasNode == null) {
      String aliasValue = BrowserFieldCreator.getNewBrowserAlias(browsersListPanel, BrowserUtil.getBrowserNumber(browsersListPanel));
      aliasNode = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.alias"), browserNode, aliasValue);
      BrowserFieldCreator.setBrowserTabExpandedState(browsersListPanel, aliasValue);
    }

    JComponent aliasField = BrowserFieldCreator.createAliasField(aliasNode, browsersListPanel, VALIDATOR, browserNode);
    JComponent windowSizeField = BrowserFieldCreator.createWindowsSizeField(browserNode, VALIDATOR);

    JBPanel<?> aliasWindowSizeSettingsPanel = new JBPanel<>();
    aliasWindowSizeSettingsPanel.setBorder(JBUI.Borders.empty(10, 0));
    aliasWindowSizeSettingsPanel.setLayout(new BoxLayout(aliasWindowSizeSettingsPanel, BoxLayout.X_AXIS));
    aliasWindowSizeSettingsPanel.setOpaque(false);

    UiSettingsUIUtil.addComponentWithHorizontalStrut(aliasWindowSizeSettingsPanel, aliasField, 15);
    aliasWindowSizeSettingsPanel.add(windowSizeField);
    aliasWindowSizeSettingsPanel.add(Box.createHorizontalGlue());

    browserContext.setAliasField(UiSettingsUIUtil.getConfigFieldFromWrapper(aliasField));
    browserContext.setWindowSizeField(UiSettingsUIUtil.getConfigFieldFromWrapper(windowSizeField));
    return aliasWindowSizeSettingsPanel;
  }

  public static JBPanel<?> createBrowsersTabsAndCards(Node browserNode, JPanel collapseButtonWrapper, String browserName, JBPanel<?> browsersListPanel) {
    JBPanel<?> wrapper = new JBPanel<>();
    wrapper.setBorder(JBUI.Borders.empty(20, 0, 10, 0));
    wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
    wrapper.setOpaque(false);

    ResizableCardLayout cardLayout = new ResizableCardLayout();
    JPanel cards = cardsPanel(cardLayout, browserNode, browserName, browsersListPanel);

    JPanel tabs = createBrowsersTabsPanel(cardLayout, cards, browserNode, browsersListPanel);

    wrapper.add(tabs);
    wrapper.add(cards);
    wrapper.add(Box.createVerticalStrut(15));
    wrapper.add(collapseButtonWrapper);
    wrapper.putClientProperty("Browser.Node", browserNode);
    return wrapper;
  }

  private static JBPanel<?> cardsPanel(ResizableCardLayout cardLayout, Node browserNode, String browserName, JBPanel<?> browsersListPanel) {
    JBPanel<?> cardsPanel = new JBPanel<>(cardLayout);
    cardsPanel.setOpaque(false);

    JBPanel<?> browserConfigPanel = createBrowserConfigPanel(browserNode, browserName, browsersListPanel);

    cardsPanel.add(browserConfigPanel, TestlumConfigurationTagNamesBundle.message("ui-settings.browser.chrome"));
    return cardsPanel;
  }

  private static JBPanel<?> createBrowsersTabsPanel(ResizableCardLayout cardLayout, JPanel cardsPanel, Node browserNode, JBPanel<?> browsersListPanel) {
    JBPanel<?> browsersTabsPanel = PanelUiHelper.createBoxLayoutXAxisPanel();

    AtomicReference<Node> browserNodeRef = new AtomicReference<>(browserNode);
    JBPanel<?> googleChromeTab = createBrowserTab(browsersTabsPanel, new JBLabel(UiSettingsUIUtil.scaleIcon(AllIcons.Xml.Browsers.Chrome, 1.5f)),
                                                  new JBLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.chrome")),
                                                  TestlumConfigurationTagNamesBundle.message("ui-settings.browser.chrome"), cardLayout, cardsPanel, browserNodeRef, browsersListPanel);

    JBPanel<?> safariTab = createBrowserTab(browsersTabsPanel, new JBLabel(UiSettingsUIUtil.scaleIcon(AllIcons.Xml.Browsers.Safari, 1.5f)),
                                            new JBLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.safari")),
                                            TestlumConfigurationTagNamesBundle.message("ui-settings.browser.safari"), cardLayout, cardsPanel, browserNodeRef, browsersListPanel);

    JBPanel<?> firefoxTab = createBrowserTab(browsersTabsPanel, new JBLabel(UiSettingsUIUtil.scaleIcon(AllIcons.Xml.Browsers.Firefox, 1.5f)),
                                             new JBLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.firefox")),
                                             TestlumConfigurationTagNamesBundle.message("ui-settings.browser.firefox"), cardLayout, cardsPanel, browserNodeRef, browsersListPanel);

    JBPanel<?> edgeTab = createBrowserTab(browsersTabsPanel, new JBLabel(UiSettingsUIUtil.scaleIcon(AllIcons.Xml.Browsers.Edge, 1.5f)),
                                          new JBLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.edge")),
                                          TestlumConfigurationTagNamesBundle.message("ui-settings.browser.edge"), cardLayout, cardsPanel, browserNodeRef, browsersListPanel);
    googleChromeTab.setName("chrome");
    safariTab.setName("safari");
    firefoxTab.setName("firefox");
    edgeTab.setName("edge");

    UiSettingsUIUtil.addComponentWithHorizontalStrut(browsersTabsPanel,googleChromeTab);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browsersTabsPanel,safariTab);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browsersTabsPanel, firefoxTab);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browsersTabsPanel,edgeTab);
    browsersTabsPanel.add(Box.createHorizontalGlue());

    if (browserNode != null) {
      BrowserUtil.setSelectedBrowser(browserNode.getNodeName(),  browsersTabsPanel);
    } else {
      UiSettingsUIUtil.setSelected(googleChromeTab, true);
    }
    browsersTabsPanel.putClientProperty("BrowserTabs", "Panel");
    return browsersTabsPanel;
  }

  private static JBPanel<?> createBrowserTab(JBPanel<?> parent, JBLabel logo, JBLabel title, String xmlNodeName, CardLayout cardLayout, JPanel cardsPanel, AtomicReference<Node> browserNode, JBPanel<?> browsersListPanel) {
    JBPanel<?> browserTab = new JBPanel<>();
    browserTab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    browserTab.setLayout(new BoxLayout(browserTab, BoxLayout.X_AXIS));
    browserTab.setOpaque(false);
    browserTab.setBorder(new RoundedLineBorder(Color.LIGHT_GRAY, 1, 15));
    browserTab.add(logo);
    browserTab.add(Box.createHorizontalStrut(5));
    browserTab.setName(xmlNodeName);

    title.setForeground(Color.LIGHT_GRAY);
    browserTab.add(title);

    BrowserUtil.addBrowserTabMouseListener(browserTab, parent, xmlNodeName, cardLayout, cardsPanel, browserNode, browsersListPanel);
    return browserTab;
  }

}
