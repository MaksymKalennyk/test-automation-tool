// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.PanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsFieldUtil;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import java.awt.*;

import static com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants.CONFIG_SUBPANEL_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.CONFIG_PANELS_COLOR;

public class BrowserStackLoginTabCreator {

  public static JBPanel<?> createBrowserStackLoginContent(Node browserStackLoginNode) {
    JBPanel<?> credentialsPanel = createCredentialsPanel(browserStackLoginNode);

    JBPanel<?> browserStackLogin = new JBPanel<>(new BorderLayout());
    browserStackLogin.setBorder(JBUI.Borders.empty(10, 0));
    browserStackLogin.setOpaque(false);

    browserStackLogin.add(credentialsPanel, BorderLayout.NORTH);

    browserStackLogin.putClientProperty("browserstack_login", "credentials_PANEL");
    browserStackLogin.putClientProperty(UiSettingsConstants.BROWSERSTACK_CREDENTIALS_PANEL_PROPERTY_KEY, credentialsPanel);
    return browserStackLogin;
  }

  public static JBPanel<?> createCredentialsPanel(Node browserStackLoginNode) {
    JLabel label = UiSettingsUIUtil.boldLabel(TestlumConfigurationUiLabelsBundle.message("ui-settings.browserstack-login"));
    label.setAlignmentX(Component.LEFT_ALIGNMENT);

    Node usernameNode = null;
    Node accessKeyNode = null;

    if (browserStackLoginNode != null) {
      usernameNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login.username"), browserStackLoginNode);
      accessKeyNode = UiSettingsNodeHelper.findNodeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browserstack-login.access-key"), browserStackLoginNode);
    }

    JBPanel<?> userNameAccessKeyPanel = createUsernameAccessKeyPanel(usernameNode, accessKeyNode);

    JBPanel<?> credentialsPanel = UiSettingsUIUtil.createConfigRoundedSubpanel(CONFIG_SUBPANEL_COLOR);
    credentialsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    credentialsPanel.setBackground(CONFIG_SUBPANEL_COLOR);
    credentialsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, credentialsPanel.getPreferredSize().height));

    UiSettingsUIUtil.addComponentWithVerticalStrut(credentialsPanel, label);
    credentialsPanel.add(userNameAccessKeyPanel);
    return credentialsPanel;
  }

  public static JBPanel<?> createUsernameAccessKeyPanel(Node usernameNode, Node accessKeyNode) {
    Disposable disposable = Disposer.newDisposable();
    TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);
    JComponent username = UiSettingsFieldUtil.configFieldSized(usernameNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.browserstack-login.username"), CONFIG_SUBPANEL_COLOR,
                                                               VALIDATOR, ValidationRule.NOT_EMPTY);
    JComponent accessKey = UiSettingsFieldUtil.configFieldSized(accessKeyNode, TestlumConfigurationUiLabelsBundle.message("ui-settings.browserstack-login.access-key"), CONFIG_SUBPANEL_COLOR,
                                                                VALIDATOR, ValidationRule.NOT_EMPTY);
    JBPanel<?> userNameAccessKey = PanelCreator.createHorizontalRow(username, accessKey);
    userNameAccessKey.setBackground(CONFIG_SUBPANEL_COLOR);
    userNameAccessKey.setOpaque(false);
    userNameAccessKey.setAlignmentX(Component.LEFT_ALIGNMENT);

    userNameAccessKey.putClientProperty(UiSettingsConstants.BROWSERSTACK_USERNAME_PANEL_PROPERTY_KEY, username);
    userNameAccessKey.putClientProperty(UiSettingsConstants.BROWSERSTACK_ACCESS_KEY_PANEL_PROPERTY_KEY, accessKey);
    return userNameAccessKey;
  }
}
