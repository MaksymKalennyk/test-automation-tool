// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.CustomEditorDialog;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.BrowserContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.SavedXmlNodesHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.WebConfigTabCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsXmlUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.EMPTY_BROWSER_ALIAS_PREFIX;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil.collectAliases;

public class BrowserUtil {

  public static void setupAddNewBrowserButton(JComponent newBrowserLabel, JBPanel<?> browsersListPanel, Node webNode, Node rootNode, Node browsersNode, RestoredPanelStateHolder stateHolder) {
    newBrowserLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        WebConfigTabCreator.addDefaultBrowser(webNode, rootNode, browsersNode, browsersListPanel, stateHolder);//TODO
        browsersListPanel.revalidate();
        browsersListPanel.repaint();
      }
    });
  }

  public static Set<String> collectUsedBrowserAliases(Node browsersNode, JBPanel<?> browserCardsListPanel) {
    Set<String> usedAliases = new HashSet<>();
    for (String browserTagName : getSupportedBrowserTagNames()) {
      usedAliases.addAll(collectAliases(browsersNode, browserTagName));
    }
    usedAliases.addAll(collectAliasesFromUnsavedBrowserPanels(browserCardsListPanel));

    return usedAliases;
  }

  private static String[] getSupportedBrowserTagNames() {
    return new String[] {
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.chrome"),
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.safari"),
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.firefox"),
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.edge")
    };
  }

  private static Set<String> collectAliasesFromUnsavedBrowserPanels(JBPanel<?> browserCardsListPanel) {
    Set<String> usedAliases = new HashSet<>();

    for (Component cardWrapper : browserCardsListPanel.getComponents()) {
      if (!(cardWrapper instanceof JComponent wrapperComponent)) {
        continue;
      }

      Optional<JPanel> browserCardPanelOpt = findFirstChildPanel(wrapperComponent);
      if (browserCardPanelOpt.isEmpty()) {
        continue;
      }
      JPanel browserCardPanel = browserCardPanelOpt.get();

      Optional<BrowserContext> context = tryGetBrowserContextFromCard(browserCardPanel);
      if (context.isEmpty() || context.get().getAliasField() == null) {
        continue;
      }

      String aliasText = context.get().getAliasField().getText();
      if (StringUtils.isNotBlank(aliasText)) {
        usedAliases.add(aliasText.trim());
      }
    }

    return usedAliases;
  }

  private static Optional<JPanel> findFirstChildPanel(JComponent wrapperComponent) {
    for (Component child : wrapperComponent.getComponents()) {
      if (child instanceof JPanel panel) {
        return Optional.of(panel);
      }
    }
    return Optional.empty();
  }

  private static Optional<BrowserContext> tryGetBrowserContextFromCard(JPanel browserCardPanel) {
    try {
      JBPanel<?> tabsAndCardsPanel = (JBPanel<?>) browserCardPanel.getComponent(1);
      return Optional.ofNullable(UIUtils.findComponentWithClientProperty(tabsAndCardsPanel,
                                                                         "BrowserConfig", String.format("%s.%s", "Panel.", "DEFAULT")))
        .map(browserConfigPanel -> (JBPanel<?>)browserConfigPanel)
        .map(browserConfigPanel -> (BrowserContext) browserConfigPanel.getClientProperty("BrowserConfig.Context"));
    } catch (Exception ignored) {
      return Optional.empty();
    }
  }

  public static boolean matchesBrowser(Node browserNode, String browserName) {
    return browserNode != null
           && browserNode.getNodeName().equals(browserName);
  }

  public static void addHeadlessModeButton(BrowserContext browserContext, JBPanel<?> browserSettingsPanel, Node browserNode, String browserName) {
    String headlessModeTag = TestlumConfigurationTagNamesBundle.message("ui-settings.browser.headless-mode");
    Node headlessModeNode = UiSettingsNodeHelper.findAttribute(headlessModeTag, browserNode);
    if (headlessModeNode == null && !"safari".equals(browserName)) {
      headlessModeNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(headlessModeTag, browserNode);
    }
    JBPanel<?> headlessModeButton = UiSettingsUIUtil.createToggleButtonWithLabel(
      TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.headless-mode"), headlessModeNode);
    headlessModeButton.setVisible(!browserName.equals("safari"));
    if (headlessModeButton.isVisible()) {
      UiSettingsUIUtil.addComponentWithHorizontalStrut(browserSettingsPanel, headlessModeButton, 20);
    } else {
      browserSettingsPanel.add(headlessModeButton);
    }

    browserContext.setHeadlessModeButton(UiSettingsUIUtil.getToggleButtonFromWrapper(headlessModeButton));
    browserSettingsPanel.putClientProperty("HeadlessMode.Button", headlessModeButton);
  }

  public static void addKeepDownloadedFilesButton(BrowserContext browserContext, JBPanel<?> browserSettingsPanel, Node browserNode) {
    String keepDownloadedFilesTag = TestlumConfigurationTagNamesBundle.message("ui-settings.browser.keep-downloaded-files");
    Node keepDownloadedFilesNode = UiSettingsNodeHelper.findAttribute(keepDownloadedFilesTag, browserNode);
    if (keepDownloadedFilesNode == null) {
      keepDownloadedFilesNode = UiSettingsNodeHelper.findBooleanAttributeOrCreate(keepDownloadedFilesTag, browserNode);
    }
    JBPanel<?> keepDownloadedFilesButton = UiSettingsUIUtil.createToggleButtonWithLabel(
      TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.keep-downloaded-files"), keepDownloadedFilesNode);
    UiSettingsUIUtil.addComponentWithHorizontalStrut(browserSettingsPanel, keepDownloadedFilesButton, 20);

    browserContext.setKeepDownloadedFilesButton(UiSettingsUIUtil.getToggleButtonFromWrapper(keepDownloadedFilesButton));
    browserSettingsPanel.putClientProperty("KeepDownloadedFiles.Button", keepDownloadedFilesButton);
  }

  public static int getBrowserNumber(JPanel browsersListPanel) {
    return UiSettingsUIUtil.getPanelOrder(browsersListPanel);
  }

  public static void setSelectedBrowser(String browserName, JBPanel<?> browsersTabsPanel) {
    for (Component c : browsersTabsPanel.getComponents()) {
      if (c instanceof JBPanel browserTab) {
        if (browserTab.getName().equals(browserName)) {
          UiSettingsUIUtil.setSelected(browserTab, true);
        }
      }
    }
  }

  public static JBLabel createBrowserIconLabel(String browserName, boolean showBrowserIcon, boolean isExpanded, RestoredPanelStateHolder stateHolder, String alias, JBPanel<?> browserConfigPanel, JPanel collapseButtonWrapper, JLabel minusButton) {
    JBLabel browserIcon = new JBLabel(getIconForBrowser(browserName));
    browserIcon.setOpaque(false);
    browserIcon.setFont(browserIcon.getFont().deriveFont(15f));
    browserIcon.setText(StringUtils.capitalize(browserName));
    browserIcon.setVisible(showBrowserIcon);
    browserIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    browserIcon.setVisible(!isExpanded && showBrowserIcon);
    browserIcon.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        browserConfigPanel.setVisible(true);
        collapseButtonWrapper.setVisible(true);
        browserIcon.setVisible(false);
        if (stateHolder != null && StringUtils.isNotBlank(alias)) {
          stateHolder.setBrowserExpanded(alias, true);
        }
        minusButton.setVisible(false);
      }
    });
    return browserIcon;
  }

  public static Icon getIconForBrowser(String browserName) {
    Icon icon = null;
    switch (browserName) {
      case "chrome" -> icon = AllIcons.Xml.Browsers.Chrome;
      case "firefox" -> icon = AllIcons.Xml.Browsers.Firefox;
      case "safari" -> icon = AllIcons.Xml.Browsers.Safari;
      case "edge" -> icon = AllIcons.Xml.Browsers.Edge;
    }
    return UiSettingsUIUtil.scaleIcon(icon, 2f);
  }

  public static void applyDefaultAliasAndWindowSize(JBPanel<?> tabsAndCardsPanel,
                                                     String defaultAlias,
                                                     String defaultWindowSize) {
    JBPanel<?> browserConfigPanel = (JBPanel<?>) UIUtils.findComponentWithClientProperty(
      tabsAndCardsPanel,
      "BrowserConfig",
      String.format("%s.%s", "Panel.", "DEFAULT")
    );
    if (browserConfigPanel == null) {
      return;
    }

    BrowserContext context = (BrowserContext) browserConfigPanel.getClientProperty("BrowserConfig.Context");
    if (context == null) {
      return;
    }

    if (context.getAliasField() != null && StringUtils.isBlank(context.getAliasField().getText())) {
      context.getAliasField().setText(defaultAlias);
    }

    if (context.getWindowSizeField() != null && StringUtils.isBlank(context.getWindowSizeField().getText())) {
      context.getWindowSizeField().setText(defaultWindowSize);
    }
  }

  public static void setupCollapseButtonListener(JButton collapseButton,
                                                 JPanel saveButtonWrapper,
                                                 JPanel browserTabsAndCards,
                                                 JPanel browserPreviewPanelWrapper,
                                                 Node browsersNode,
                                                 Node rootNode,
                                                 Node webNode,
                                                 RestoredPanelStateHolder stateHolder,
                                                 String originalAlias,
                                                 Node browser) {
    collapseButton.addActionListener(e -> {
      UiSettingsNodeHelper.ensureWebStructureExists(webNode, rootNode);
      browserPreviewPanelWrapper.setVisible(true);

      JBPanel<?> browserPreviewPanel = (JBPanel<?>)browserPreviewPanelWrapper.getComponent(0);
      browserPreviewPanel.getComponent(0).setVisible(true);//icon in preview
      browserPreviewPanel.getComponent(2).setVisible(true);//minusButton in preview
      browserTabsAndCards.setVisible(false);
      saveButtonWrapper.setVisible(false);

      BrowserFieldCreator.setBrowserStateAsCollapse(stateHolder, browserPreviewPanel);

      JBPanel<?> browserTabs = (JBPanel<?>)
        UIUtils.findComponentWithClientProperty(browserTabsAndCards, "BrowserTabs", "Panel");

      JBPanel<?> selectedTab = (JBPanel<?>)
        UIUtils.findComponentWithClientProperty(browserTabs, "BrowserTab.isSelected", true);

      String selectedTabName = selectedTab.getName();
      Icon icon = BrowserUtil.getIconForBrowser(selectedTabName);

      for(Component c : browserPreviewPanel.getComponents()) {
        if (c instanceof JBLabel browserLabel) {
          browserLabel.setIcon(icon);
          browserLabel.setText(StringUtils.capitalize(selectedTabName));
        }
      }

      if (stateHolder != null) {
        if (StringUtils.isNotBlank(originalAlias)) {
          stateHolder.setBrowserExpanded(originalAlias, false);
        }
      }
      browserPreviewPanel.revalidate();
      browserPreviewPanel.repaint();
    });
  }

  public static void addBrowserTabMouseListener(JBPanel<?> browserTab, JBPanel<?> parent, String xmlNodeName, CardLayout cardLayout, JPanel cardsPanel, AtomicReference<Node> browserNode, JBPanel<?> browsersListPanel) {
    browserTab.addMouseListener(
      new BrowserTabMouseListener(
        parent,
        browserTab,
        cardLayout,
        cardsPanel,
        xmlNodeName,
        browserNode,
        browsersListPanel
      )
    );
  }


  public static void addMinusButtonListener(JLabel minusButton,
                                            JBPanel<?> wrapper,
                                            Node browsersNode,
                                            Node webNode,
                                            RestoredPanelStateHolder stateHolder,
                                            String alias,
                                            JBPanel<?> browsersListPanel) {
    int configurationOrderForCapabilities = UiSettingsUIUtil.getPanelOrder(browsersListPanel);
    minusButton.addMouseListener(new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        CustomEditorDialog removeDialog = showRemoveBrowserDialog();
        if (removeDialog.showAndGet()) {
          JBPanel<?> parent = (JBPanel<?>) wrapper.getParent();
          int browserPanelIndex = UiSettingsUIUtil.findComponentIndex(parent, wrapper);
          Node browserNode = XMLUtil.findElementNodeByIndex(browsersNode, browserPanelIndex);
          removeSavedCapabilitiesForPanel(browserNode, browsersListPanel, configurationOrderForCapabilities);
          if (browserNode != null) {
            XMLUtil.removeNodeFromParent(browserNode);
          }
          UiSettingsNodeHelper.cleanupWebStructureIfEmpty(webNode);
          if (stateHolder != null && StringUtils.isNotBlank(alias)) {
            stateHolder.setBrowserExpanded(alias, false);
          }
          ApplicationManager.getApplication().invokeLater(() -> BrowserFieldCreator.revalidateAliasFields(browsersListPanel));
          parent.remove(wrapper);
          parent.revalidate();
          parent.repaint();
        }
      }
    });
  }

  private static void removeSavedCapabilitiesForPanel(Node browserNode, JPanel browserListPanel, int configurationOrder) {
    UiConfigurationType type = UiSettingsUIUtil.getConfigurationTypeByDeviceNode(browserNode);
    SavedXmlNodesHolder xmlNodesHolder = UiSettingsUIUtil.getSavedNodesHolder(browserListPanel);
    xmlNodesHolder.removeCapabilitiesNode(configurationOrder, type);
  }

  private static CustomEditorDialog showRemoveBrowserDialog() {
    return new CustomEditorDialog(
      ActiveProjectHolder.getActiveProject(),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.submit"),
      TestlumConfigurationUiLabelsBundle.message("global.config.button.cancel"),
      TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.remove"),
      UiSettingsUIUtil.createRemovePanel(
        TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.remove"),
        TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.remove.message"))
    );
  }

  private static class BrowserTabMouseListener extends MouseAdapter {

    private final JBPanel<?> parent;
    private final JBPanel<?> browserTab;
    private final CardLayout cardLayout;
    private final JPanel cardsPanel;
    private final String key;
    private final AtomicReference<Node> browserNode;
    private final JBPanel<?> browsersListPanel;

    BrowserTabMouseListener(JBPanel<?> parent,
                            JBPanel<?> browserTab,
                            CardLayout cardLayout,
                            JPanel cardsPanel,
                            String key,
                            AtomicReference<Node> browserNode,
                            JBPanel<?> browsersListPanel) {
      this.parent = parent;
      this.browserTab = browserTab;
      this.cardLayout = cardLayout;
      this.cardsPanel = cardsPanel;
      this.key = key;
      this.browserNode = browserNode;
      this.browsersListPanel = browsersListPanel;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
      Node newBrowserNode = UiSettingsXmlUtil.renameBrowserNode(browserNode.get(), key);
      browserNode.set(newBrowserNode);

      Arrays.stream(parent.getComponents())
        .filter(JComponent.class::isInstance)
        .forEach(component -> {
          UiSettingsUIUtil.setSelected((JComponent) component, false);
        });

      JBPanel<?> oldBrowserConfigPanel = (JBPanel<?>)
        UIUtils.findComponentWithClientProperty(cardsPanel, "BrowserConfig", String.format("%s.%s", "Panel.", "DEFAULT"));

      Container browserParentPanel = oldBrowserConfigPanel.getParent();
      browserParentPanel.remove(oldBrowserConfigPanel);

      JBPanel<?> browserConfigPanel = BrowserPanelCreator.createBrowserConfigPanel(newBrowserNode, key, browsersListPanel);
      browserParentPanel.add(browserConfigPanel, key);

      JBPanel<?> browserSettingsPanel = (JBPanel<?>) browserConfigPanel.getClientProperty("BrowserSettings.Panel");

      JBPanel<?> headlessModeButton = (JBPanel<?>) browserSettingsPanel.getClientProperty("HeadlessMode.Button");

      headlessModeButton.setVisible(!key.equals("safari"));

      UiSettingsUIUtil.setSelected(browserTab, true);

      parent.revalidate();
      parent.repaint();
    }
  }
}
