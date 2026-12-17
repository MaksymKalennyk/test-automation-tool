// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.mobile;

import com.intellij.openapi.fileEditor.impl.shared.ui.TabButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.openapi.util.text.Strings;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.ui.components.JBScrollPane;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;

public class ConnectionTypeActionListener implements ActionListener {

  public static final String ERROR_SWITCHING_TYPES_MESSAGE = "Please, enable configuration before changing connection type";
  private final String type;
  private final Node connectionNode;
  private final JPanel panelForUrl;
  private final JPanel radioButtonsPanel;
  private final TextFieldValidator validator;

  public ConnectionTypeActionListener(final String type, final Node connectionNode, final JPanel panelForUrl,
                                      final JPanel radioButtonsPanel, final TextFieldValidator validator) {
    this.type = type;
    this.connectionNode = connectionNode;
    this.panelForUrl = panelForUrl;
    this.radioButtonsPanel = radioButtonsPanel;
    this.validator = validator;
  }

  @Override
  public void actionPerformed(ActionEvent e) {
    Node root = XMLUtil.findParent(connectionNode, TestlumConfigurationTagNamesBundle.message("ui-settings.config"));
    if (root == null) {
      showErrorBalloon(radioButtonsPanel);
      revertButtonClick(e);
      return;
    }
    JTextComponent urlField = (JTextComponent) panelForUrl.getClientProperty("AppiumServer.URLField");
    String oldAppiumServerURLValue = urlField != null ? urlField.getText() : APPIUM_SERVER_URL_DEFAULT_VALUE;
    XMLUtil.removeAllChildren(connectionNode);
    panelForUrl.removeAll();
    handleConnectionType(oldAppiumServerURLValue);
    handleBrowserStackTab(root);
    radioButtonsPanel.revalidate();
    radioButtonsPanel.repaint();
  }

  private void handleConnectionType(final String oldAppiumServerURLValue) {
    if (Strings.areSameInstance(type, APPIUM_KEY)) {
      handleAppium(oldAppiumServerURLValue);
      radioButtonsPanel.putClientProperty(BROWSERSTACK_LOGIN_PROPERTY_KEY, false);
    } else {
      handleBrowserStack();
      radioButtonsPanel.putClientProperty(BROWSERSTACK_LOGIN_PROPERTY_KEY, true);
    }
  }

  private void handleBrowserStackTab(final Node root) {
    JBScrollPane mainPane = (JBScrollPane)SwingUtilities.getAncestorOfClass(JBScrollPane.class, panelForUrl);
    TabButton browserStackLoginTab =
      (TabButton)UIUtils.findComponentWithClientProperty(mainPane, "browserstack_login", "tab");

    UiSettingsUIUtil.updateBrowserStackLoginTabVisibility(browserStackLoginTab, mainPane);
    if (UiSettingsUIUtil.shouldDisplayBrowserStackLoginTab(mainPane)) {
      UiSettingsUIUtil.replaceBrowserStackLoginCredentialsPanel(mainPane, connectionNode);
    } else {
      Node browserStackLogin = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login"), root, false);
      if (browserStackLogin != null){
        root.removeChild(browserStackLogin);
      }
    }
  }

  private void revertButtonClick(final ActionEvent e) {
    boolean isBrowserStack = Boolean.TRUE.equals(radioButtonsPanel.getClientProperty(BROWSERSTACK_LOGIN_PROPERTY_KEY));
    String previouslySelectedType = isBrowserStack ? BROWSERSTACK_KEY : APPIUM_KEY;
    if (this.type.equals(previouslySelectedType)) {
      return;
    }
    SwingUtilities.invokeLater(() -> {
      for (Component comp : radioButtonsPanel.getComponents()) {
        if (comp instanceof JRadioButton button && button != e.getSource()) {
          button.setSelected(true);
          break;
        }
      }
    });
  }

  private void showErrorBalloon(final JComponent targetComponent) {
    Balloon balloon = JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(ERROR_SWITCHING_TYPES_MESSAGE, MessageType.ERROR, null)
      .setFadeoutTime(1000)
      .setHideOnClickOutside(true)
      .setHideOnKeyOutside(true)
      .createBalloon();

    Point point = new Point(10, 0);
    balloon.show(new RelativePoint(targetComponent, point), Balloon.Position.above);
  }

  private void handleAppium(final String appiumServerURL) {
    Node appiumNode = UiSettingsNodeHelper.findNodeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.appium.server"),
      connectionNode
    );

    Node appiumServerUrlNode = UiSettingsNodeHelper.findNodeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.appium.server-url"),
      appiumNode,
      appiumServerURL
    );

    JComponent appiumServerURLField =
      UiSettingsFieldUtil.configFieldSized(
        appiumServerUrlNode,
        TestlumConfigurationUiLabelsBundle.message("ui-settings.capabilities.appium.server.url"),
        CONFIG_SUBPANEL_COLOR,
        validator,
        ValidationRule.NOT_EMPTY,
        ValidationRule.STRICT_URL
      );

    panelForUrl.add(appiumServerURLField);
    panelForUrl.putClientProperty("AppiumServer.URLField", UiSettingsUIUtil.getConfigFieldFromWrapper(appiumServerURLField));
  }

  private void handleBrowserStack() {
    UiSettingsNodeHelper.findNodeOrCreate(
      TestlumConfigurationTagNamesBundle.message("ui-settings.browser.browser-stack"),
      connectionNode
    );
  }

}
