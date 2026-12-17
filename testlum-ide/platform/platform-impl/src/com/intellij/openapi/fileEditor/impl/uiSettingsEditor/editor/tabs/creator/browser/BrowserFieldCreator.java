// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.browser;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.builder.ConfigFieldBuilder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiSettingsContext;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.tabs.creator.panel.DevicePanelCreator;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsNodeHelper;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.util.UiSettingsUIUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields.TextFieldNodeChangeDocumentListener;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.*;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.NOT_EMPTY_FIELD_ERROR_MESSAGE;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.OUTPUT_FOLDER_ATTRIBUTE_NAME;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.OUTPUT_FOLDER_UI_LABEL;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.SCREEN_RECORDING_ENABLED_ATTRIBUTE_NAME;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.SCREEN_RECORDING_NODE_NAME;
import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.SCREEN_RECORDING_UI_LABEL;

public final class BrowserFieldCreator {

  private static final List<String> browsersList = List.of("chrome", "safari", "firefox", "edge");

  public static JComponent createAliasField(final Node aliasNode, final JBPanel<?> browsersListPanel, final TextFieldValidator validator, Node browserNode) {
    JTextComponent field = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("config.alias"), aliasNode.getTextContent())
      .withValidation(validator, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS, ValidationRule.ALIAS_UNIQUE)
      .build();
    field.putClientProperty(ALIAS_VALUE_KEY, aliasNode.getTextContent());
    field.putClientProperty(TextFieldValidator.ALIAS_UNIQUE_VALIDATION_PREDICATE_KEY,
                            (Predicate<String>)text -> isAliasUnique(text, browsersListPanel));
    field.getDocument().addDocumentListener(
      new TextFieldNodeChangeDocumentListener(field, aliasNode, text -> {
        field.putClientProperty(ALIAS_VALUE_KEY, text);
        setAliasValueInRestoreStateMap(aliasNode, browsersListPanel, text, browserNode);
        aliasNode.setTextContent(text);
        revalidateAliasFields(browsersListPanel);
      })
    );
    SwingUtilities.invokeLater(() -> revalidateAliasFields(browsersListPanel));
    JComponent wrapper = UiUtil.createFixedSizeWrapper(field, 250, 50);
    wrapper.setBackground(CONFIG_PANELS_COLOR);
    return wrapper;
  }

  public static String getNewBrowserAlias(final JBPanel<?> browsersListPanel, final int browserNumber) {
    int nextBrowserNumber = browserNumber + 1;
    String aliasValue = DEFAULT_BROWSER_ALIAS_PREFIX.concat(String.valueOf(nextBrowserNumber));
    boolean isAliasPresent = ContainerUtil.exists(
      UIUtils.findComponentsWithProperty(browsersListPanel, ALIAS_VALUE_KEY),
      component -> aliasValue.equals(component.getClientProperty(ALIAS_VALUE_KEY)));
    if (!isAliasPresent) {
      return aliasValue;
    }
    return getNewBrowserAlias(browsersListPanel, nextBrowserNumber);
  }

  public static JComponent createWindowsSizeField(final Node browserNode, final TextFieldValidator validator) {
    Node windowSizeNode = UiSettingsNodeHelper.findAttribute(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.windows-size"), browserNode);
    String initialValue = windowSizeNode != null ? windowSizeNode.getTextContent() : StringUtils.EMPTY;
    JTextComponent textField = new ConfigFieldBuilder()
      .createField(TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.window-size"), initialValue)
      .withValidation(validator, ValidationRule.WINDOW_SIZE)
      .build();
    textField.getDocument().addDocumentListener(
      new TextFieldNodeChangeDocumentListener(textField, browserNode, text -> {
        Node foundWindowsSizeAttr = UiSettingsNodeHelper.findAttributeOrCreate(TestlumConfigurationTagNamesBundle.message("ui-settings.browser.windows-size"), browserNode, StringUtils.EMPTY);
        if (StringUtils.isEmpty(text)) {
          XMLUtil.removeAttribute(browserNode, TestlumConfigurationTagNamesBundle.message("ui-settings.browser.windows-size"));
        } else {
          foundWindowsSizeAttr.setTextContent(text);
        }
      }));
    JComponent wrapper = UiUtil.createFixedSizeWrapper(textField, 250, 50);
    wrapper.setBackground(CONFIG_PANELS_COLOR);
    return wrapper;
  }

  public static JComponent createOutputFolderFields(final Node browserInDockerNode) {
    Node screenRecordNode = XMLUtil.findNodeByName(SCREEN_RECORDING_NODE_NAME, browserInDockerNode, true);
    String fieldValue = getAttributeValue(screenRecordNode, OUTPUT_FOLDER_ATTRIBUTE_NAME);
    JTextComponent field = new ConfigFieldBuilder()
      .createField(OUTPUT_FOLDER_UI_LABEL, fieldValue)
      .build();
    field.getDocument().addDocumentListener(getOutputFolderDocumentListener(browserInDockerNode, field));
    return composeFieldPanelWrapper(field);
  }

  private static TextFieldNodeChangeDocumentListener getOutputFolderDocumentListener(final Node browserInDockerNode, final JTextComponent field) {
    return new TextFieldNodeChangeDocumentListener(field, browserInDockerNode, text -> {
      Node foundScreenRecordNode = UiSettingsNodeHelper.findNodeOrCreate(
        SCREEN_RECORDING_NODE_NAME, browserInDockerNode);
      if (foundScreenRecordNode instanceof Element screenRecordElement) {
        screenRecordElement.setAttribute(OUTPUT_FOLDER_ATTRIBUTE_NAME, text);
      }
    });
  }

  private static JComponent composeFieldPanelWrapper(final JTextComponent field) {
    JComponent wrapper = UiUtil.createFixedSizeWrapper(field, 250, 50);
    wrapper.setBackground(CONFIG_PANELS_COLOR);
    return wrapper;
  }

  private static String getAttributeValue(final Node screenRecordNode, final String outputFolderAttributeName) {
    return screenRecordNode instanceof Element screenElem ? screenElem.getAttribute(outputFolderAttributeName) : StringUtils.EMPTY;
  }

  public static void setOutputFolderValidator(final JToggleButton screenRecordingToggle,
                                              final JTextComponent outputFolderField,
                                              final TextFieldValidator validator) {
    if (screenRecordingToggle != null && outputFolderField != null) {
      validator.addCustomValidation(
        text -> !screenRecordingToggle.isSelected() || StringUtils.isNotBlank(text),
        NOT_EMPTY_FIELD_ERROR_MESSAGE, outputFolderField);
      screenRecordingToggle.addItemListener(ev -> ValidatorUtil.revalidateComponent(outputFolderField));
    }
  }

  public static JBPanel<?> createEnableScreenRecordingToggle(final Node browserInDockerNode, final JComponent outputFolderPanel) {
    JToggleButton button = createEnabledScreenRecordingButton(browserInDockerNode, outputFolderPanel);
    outputFolderPanel.setVisible(button.isSelected());
    JBPanel<?> buttonWithLabel = UiSettingsUIUtil.composePanelWithToggle(button);
    buttonWithLabel.add(new JBLabel(SCREEN_RECORDING_UI_LABEL));
    return buttonWithLabel;
  }

  private static JToggleButton createEnabledScreenRecordingButton(final Node browserInDockerNode, final JComponent outputFolderPanel) {
    boolean toggleValue = getScreenRecordingEnabledAttributeValue(browserInDockerNode);
    JToggleButton button = new ToggleSwitchButton(toggleValue);
    button.addActionListener(getEnabledScreenRecordingButtonListener(browserInDockerNode, outputFolderPanel, button));
    return button;
  }

  private static boolean getScreenRecordingEnabledAttributeValue(final Node browserInDockerNode) {
    Node screenRecordNode = XMLUtil.findNodeByName(SCREEN_RECORDING_NODE_NAME, browserInDockerNode, true);
    String fieldValue = getAttributeValue(screenRecordNode, SCREEN_RECORDING_ENABLED_ATTRIBUTE_NAME);
    return Boolean.parseBoolean(fieldValue);
  }

  private static ActionListener getEnabledScreenRecordingButtonListener(final Node browserInDockerNode, final JComponent outputFolderPanel,
                                                                        final JToggleButton button) {
    return e -> {
      button.setSelected(!button.isSelected());
      outputFolderPanel.setVisible(button.isSelected());
      Node foundScreenRecordNode = UiSettingsNodeHelper.findNodeOrCreate(SCREEN_RECORDING_NODE_NAME, browserInDockerNode);
      if (foundScreenRecordNode instanceof Element screenRecordElement) {
        if (button.isSelected()) {
          screenRecordElement.setAttribute(SCREEN_RECORDING_ENABLED_ATTRIBUTE_NAME, "true");
        } else {
          XMLUtil.removeNodeFromParent(foundScreenRecordNode);
        }
      }
    };
  }

  public static void setBrowserTabExpandedState(final JBPanel<?> browsersListPanel, final String aliasValue) {
    getUiSettingsContext(browsersListPanel).ifPresent(context -> {
      if (StringUtils.isNotBlank(aliasValue)) {
        context.getRestoredPanelStateHolder().setBrowserExpanded(aliasValue, true);
      }
    });
  }

  public static void setBrowserStateAsCollapse(final RestoredPanelStateHolder stateHolder, final JBPanel<?> browserPreviewPanel) {
    JComponent aliasComponent = UIUtils.findComponentPropertyRecursively(browserPreviewPanel, ALIAS_VALUE_KEY);
    if (aliasComponent != null) {
      String alias = (String)aliasComponent.getClientProperty(ALIAS_VALUE_KEY);
      if (stateHolder != null && StringUtils.isNotBlank(alias)) {
        stateHolder.setBrowserExpanded(alias, false);
      }
    }
  }

  public static void setAliasValueInRestoreStateMap(final Node aliasNode, final JBPanel<?> browsersListPanel, final String text, Node parentNode) {
    getUiSettingsContext(browsersListPanel).ifPresent(context -> {
      if (StringUtils.isNotBlank(text)) {
        context.getRestoredPanelStateHolder().setBrowserExpanded(aliasNode.getTextContent(), false);
        context.getRestoredPanelStateHolder().setBrowserExpanded(text, true);
      } else {
        context.getRestoredPanelStateHolder().setBrowserExpanded(aliasNode.getTextContent(), false);
        final String prefix = getAliasPrefix(parentNode);
        context.getRestoredPanelStateHolder().setBrowserExpanded(prefix + XMLUtil.findNodeIndex(parentNode.getParentNode(), parentNode), true);
      }
    });
  }

  private static String getAliasPrefix(Node parentNode) {
    if (browsersList.contains(parentNode.getNodeName())) {
      return EMPTY_BROWSER_ALIAS_PREFIX;
    }
    return UiSettingsNodeHelper.resolvePrefix(parentNode.getParentNode().getParentNode());
  }

  public static void revalidateAliasFields(final JBPanel<?> browsersListPanel) {
    getBrowserAliasFields(browsersListPanel).forEach(ValidatorUtil::revalidateComponent);
  }

  private static boolean isAliasUnique(final String text, final JBPanel<?> browsersListPanel) {
    if (StringUtils.isBlank(text)) {
      return true;
    }
    String normalizedAlias = text.trim();
    long sameAliasesCount = getBrowserAliasFields(browsersListPanel).stream()
      .map(JTextComponent::getText)
      .filter(Objects::nonNull)
      .map(String::trim)
      .filter(normalizedAlias::equals)
      .count();
    return sameAliasesCount <= 1;
  }

  private static List<JTextComponent> getBrowserAliasFields(final JBPanel<?> browsersListPanel) {
    return UIUtils.findComponentsWithProperty(browsersListPanel, ALIAS_VALUE_KEY).stream()
      .filter(JTextComponent.class::isInstance)
      .map(JTextComponent.class::cast)
      .toList();
  }

  private static Optional<UiSettingsContext> getUiSettingsContext(final JBPanel<?> browsersListPanel) {
    JComponent mainPanel = UIUtils.findParentWithClientProperty(browsersListPanel, UI_SETTINGS_CONTEXT_KEY);
    if (mainPanel == null) {
      return Optional.empty();
    }
    return Optional.of((UiSettingsContext)mainPanel.getClientProperty(UI_SETTINGS_CONTEXT_KEY));
  }
}
