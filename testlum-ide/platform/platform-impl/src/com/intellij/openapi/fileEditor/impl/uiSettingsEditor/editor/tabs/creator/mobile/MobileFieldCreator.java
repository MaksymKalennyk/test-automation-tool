// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.mobile;

import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser.BrowserFieldCreator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields.TextFieldNodeChangeDocumentListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.ui.components.JBPanel;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.CONFIG_PANELS_COLOR;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.ALIAS_VALUE_KEY;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.UI_PANEL_DEVICE_LIST_VALUE;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.UI_PANEL_TYPE_KEY;

public final class MobileFieldCreator {

  public static JComponent createAliasField(final Node aliasNode, final JBPanel<?> deviceListPanel, final TextFieldValidator validator, final Node deviceNode) {
    JTextComponent field = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("config.alias"), aliasNode.getTextContent())
      .withValidation(validator, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS, ValidationRule.ALIAS_UNIQUE)
      .build();
    field.putClientProperty(ALIAS_VALUE_KEY, aliasNode.getTextContent());
    field.putClientProperty(TextFieldValidator.ALIAS_UNIQUE_VALIDATION_PREDICATE_KEY,
                            (Predicate<String>)text -> isAliasUnique(text, deviceListPanel));
    field.getDocument().addDocumentListener(
      getAliasFieldChangeListener(aliasNode, deviceListPanel, field, deviceNode));
    SwingUtilities.invokeLater(() -> revalidateAliasFields(deviceListPanel));
    JComponent wrapper = UiUtil.createFixedSizeWrapper(field, 250, 50);
    wrapper.setBackground(CONFIG_PANELS_COLOR);
    return wrapper;
  }

  public static void revalidateAliasFields(final JBPanel<?> deviceListPanel) {
    getDeviceAliasFields(deviceListPanel).forEach(ValidatorUtil::revalidateComponent);
  }

  private static TextFieldNodeChangeDocumentListener getAliasFieldChangeListener(final Node aliasNode, final JBPanel<?> deviceListPanel,
                                                                                 final JTextComponent field, final Node deviceNode) {
    return new TextFieldNodeChangeDocumentListener(field, aliasNode, text -> {
      field.putClientProperty(ALIAS_VALUE_KEY, text);
      BrowserFieldCreator.setAliasValueInRestoreStateMap(aliasNode, deviceListPanel, text, deviceNode);
      aliasNode.setTextContent(text);
      revalidateAliasFields(deviceListPanel);
    });
  }

  private static boolean isAliasUnique(final String text, final JBPanel<?> deviceListPanel) {
    if (StringUtils.isBlank(text)) {
      return true;
    }
    String normalizedAlias = text.trim();
    long sameAliasesCount = getDeviceAliasFields(deviceListPanel).stream()
      .map(JTextComponent::getText)
      .filter(Objects::nonNull)
      .map(String::trim)
      .filter(normalizedAlias::equals)
      .count();
    return sameAliasesCount <= 1;
  }

  private static List<JTextComponent> getDeviceAliasFields(final JBPanel<?> deviceListPanel) {
    JComponent deviceList = UIUtils.findParentWithClientProperty(deviceListPanel, UI_PANEL_TYPE_KEY, UI_PANEL_DEVICE_LIST_VALUE);
    if (deviceList == null) {
      deviceList = deviceListPanel;
    }
    return UIUtils.findComponentsWithProperty(deviceList, ALIAS_VALUE_KEY).stream()
      .filter(JTextComponent.class::isInstance)
      .map(JTextComponent.class::cast)
      .toList();
  }
}
