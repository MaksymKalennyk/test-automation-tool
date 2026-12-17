// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.text.TextEditorProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ScenarioXmlFormatter;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.PanelListenersHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.AggregatedSuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProviderHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.constant.UIConstant;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.options.FontSize;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.MessageDialogBuilder;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class PanelFactory {

  public static JPanel createRoundedPanel(String labelText) {
    JPanel panel = new RoundedPanel(new VerticalFlowLayout(10, 20), 10, UIConstant.Colors.SECONDARY_BACKGROUND_COLOR);
    JLabel label = new JLabel(labelText);
    label.setFont(label.getFont().deriveFont(Font.BOLD, FontSize.LARGE.getSize()));
    panel.add(label);
    return panel;
  }

  public static LabeledComboBox createComboBox(String label, List<String> options, Node xmlNode) {
    LabeledComboBox comboBox = new LabeledComboBox(label);
    comboBox.setModel(new DefaultComboBoxModel<>(ArrayUtil.toStringArray(options)));
    comboBox.setSelectedItem(XMLUtil.findSubTagByNameOrGetFirstChild(xmlNode, options));
    return comboBox;
  }

  public static LabeledComboBox createComboBox(String label, List<String> options, Node xmlNode, boolean required) {
    LabeledComboBox comboBox = createComboBox(label, options, xmlNode);
    if (required) {
      comboBox.markLabelAsRequired();
    }
    return comboBox;
  }

  public static LabeledComboBox createComboBoxForAttributeNode(String label, List<String> options, Node xmlNode, String attributeName,
                                                               XmlPreviewFileEditor fileEditor) {
    LabeledComboBox comboBox = new LabeledComboBox(label);
    comboBox.setModel(new DefaultComboBoxModel<>(ArrayUtil.toStringArray(options)));
    String selectedItem = XMLUtil.getNodeAttributeValue(xmlNode, attributeName);
    selectedItem = StringUtil.isEmpty(selectedItem) ? options.get(0) : selectedItem;
    comboBox.setSelectedItem(selectedItem);
    XMLUtil.setAttribute(xmlNode, attributeName, selectedItem);
    UIFieldUtil.addChangeListener(comboBox, xmlNode, e -> {
      XMLUtil.setAttribute(xmlNode, attributeName, e);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return comboBox;
  }

  //todo: after the task with optional fields,
  // we will know all the required fields and then
  // add an additional boolean argument to the method that will mark the field *
  // createLabeledTextField(String label, Node xmlNode, boolean isRequired)
  public static LabeledTextField createLabeledTextField(String label, Node xmlNode, XmlPreviewFileEditor fileEditor) {
    LabeledTextField textField = new LabeledTextField(label);
    textField.setText(xmlNode.getTextContent());
    PanelListenersHolder holder = fileEditor.getAttributesPanel().getListenersHolder();
    UIFieldUtil.addChangeListener(textField, xmlNode, xmlNode::setTextContent, holder);
    return textField;
  }

  public static AutocompleteLabeledTextField createAutocompleteLabeledTextField(String label, Node xmlNode, XmlPreviewFileEditor fileEditor) {
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    AutocompleteLabeledTextField textField = new AutocompleteLabeledTextField(label, provider);
    textField.setText(xmlNode.getTextContent());
    PanelListenersHolder holder = fileEditor.getAttributesPanel().getListenersHolder();
    UIFieldUtil.addChangeListener(textField, xmlNode, xmlNode::setTextContent, holder);
    UIFieldUtil.addInjectedValuesValidation(provider, textField);
    return textField;
  }

  public static AutocompleteLabeledTextField createAutocompleteLabeledTextField(String label, Node xmlNode, XmlPreviewFileEditor fileEditor, boolean required) {
    AutocompleteLabeledTextField textField = createAutocompleteLabeledTextField(label, xmlNode, fileEditor);
    if (required) {
      textField.markLabelAsRequired();
    }
    return textField;
  }

  public static AutocompleteLabeledTextField createAutocompleteLabeledTextField(Tag<?> tag, XmlPreviewFileEditor fileEditor, Node node, String initialValue) {
    SuggestionProvider provider = createSuggestionProvider(fileEditor, node);

    AutocompleteLabeledTextField field = new AutocompleteLabeledTextField(
      UIFieldUtil.formatFieldName(node.getNodeName(), tag.isRequired()), provider
    );

    field.setText(initialValue);
    bindFieldToNode(field, node, fileEditor);
    applyValidationIfRequired(field, tag);
    UIFieldUtil.addInjectedValuesValidation(provider, field);

    return field;
  }

  public static JPanel createHttpBodyParamMainPanel() {
    JPanel mainPanel = new JPanel(new BorderLayout(50, 0));
    mainPanel.setBorder(JBUI.Borders.empty());
    return mainPanel;
  }

  public static LabeledTextField createLabeledTextFieldWithSizes(String fieldName, Dimension prefSize, Dimension maxSize) {
    LabeledTextField textField = new LabeledTextField(fieldName);
    textField.setName(fieldName);
    textField.setPreferredSize(prefSize);
    textField.setMaximumSize(maxSize);
    return textField;
  }

  public static JButton createStyledAddButton() {
    JButton addButton = new JButton(AllIcons.Testlum.Icons.Plus_icon);
    addButton.setContentAreaFilled(false);
    addButton.setBorderPainted(false);
    addButton.setFocusPainted(false);
    addButton.setOpaque(false);
    addButton.setAlignmentX(Component.LEFT_ALIGNMENT);
    addButton.setPreferredSize(new Dimension(addButton.getIcon().getIconWidth(), addButton.getIcon().getIconHeight()));
    return addButton;
  }

  public static JButton createStyledRemoveButton() {
    JButton removeButton = new JButton(AllIcons.Testlum.Icons.Minus_icon);
    removeButton.setPreferredSize(new Dimension(30, 30));
    removeButton.setBorderPainted(false);
    removeButton.setFocusPainted(false);
    return removeButton;
  }

  public static JPanel createHttpParamBodyRowPanel() {
    JPanel formRowPanel = new JPanel();
    formRowPanel.setBorder(BorderFactory.createEtchedBorder());
    formRowPanel.setLayout(new BoxLayout(formRowPanel, BoxLayout.X_AXIS));
    return formRowPanel;
  }

  public static JPanel createHttpParamRowPanelWrapper() {
    JPanel rowPanelWrapper = new JPanel(new BorderLayout());
    rowPanelWrapper.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    return rowPanelWrapper;
  }

  //todo REMOVE
  public static LabeledTextField createLabeledTextFieldWithAttribute(String label, Node xmlNode, XmlPreviewFileEditor fileEditor) {
    LabeledTextField textField = new LabeledTextField(label);
    String attributeNameLowerCase = label.toLowerCase(Locale.getDefault());
    textField.setText(XMLUtil.getNodeAttributeValue(xmlNode, attributeNameLowerCase));
    UIFieldUtil.addChangeListener(textField, xmlNode, injectedValue -> {
      ((Element)xmlNode).setAttribute(attributeNameLowerCase, injectedValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return textField;
  }

  public static LabeledTextField createLabeledTextFieldWithAttribute(String label, Node xmlNode, String attributeName, boolean required,
                                                                     XmlPreviewFileEditor fileEditor) {
    LabeledTextField textField = new LabeledTextField(label);
    if (required) {
      textField.markLabelAsRequired();
    }
    textField.setText(XMLUtil.getNodeAttributeValue(xmlNode, attributeName));
    UIFieldUtil.addChangeListener(textField, xmlNode, injectedValue -> {
      XMLUtil.setAttribute(xmlNode, attributeName, injectedValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    return textField;
  }

  public static LabeledTextField createAutocompleteLabeledTextFieldWithAttribute(String label, Node xmlNode, String attributeName, XmlPreviewFileEditor fileEditor, boolean required) {
    SuggestionProvider provider = AggregatedSuggestionProvider
      .createProvidersAggregation(fileEditor.getProject(),
                                  AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER)
      .initProviders(fileEditor);
    AutocompleteLabeledTextField textField = new AutocompleteLabeledTextField(label, provider);
    textField.putClientProperty("xmlNode", xmlNode);
    if (required) {
      textField.markLabelAsRequired();
    }
    textField.setText(XMLUtil.getNodeAttributeValue(xmlNode, attributeName));
    UIFieldUtil.addChangeListener(textField, xmlNode, injectedValue -> {
      XMLUtil.setAttribute(xmlNode, attributeName, injectedValue);
    }, fileEditor.getAttributesPanel().getListenersHolder());
    UIFieldUtil.addInjectedValuesValidation(provider, textField);
    return textField;
  }

  public static LabeledTextField createAutocompleteLabeledTextFieldWithAttribute(String label, Node xmlNode, String attributeName, XmlPreviewFileEditor fileEditor, boolean required, boolean enabled) {
    LabeledTextField textField = createAutocompleteLabeledTextFieldWithAttribute(label, xmlNode, attributeName, fileEditor, required);
    textField.setFocusable(enabled);
    textField.setEditable(enabled);
    return textField;
  }

  public static LabeledSpinner createSpinner(String labelName, Node currentNode, String attributeName, Consumer<Integer> spinnerChangeConsumer,
                                             XmlPreviewFileEditor fileEditor) {
    LabeledSpinner spinner = new LabeledSpinner(labelName);
    spinner.setPreferredSize(new Dimension(UIConstant.FIELD_WIDTH, UIConstant.FIELD_HEIGHT));
    String nodeValue = XMLUtil.getNodeAttributeValue(currentNode, attributeName);
    if (!nodeValue.isBlank()) {
      spinner.setValue(Integer.parseInt(nodeValue));
    }
    else {
      spinner.setValue(1);
      XMLUtil.setAttribute(currentNode, attributeName, String.valueOf(1));
    }
    UIFieldUtil.addChangeListener(spinner, currentNode, spinnerChangeConsumer, fileEditor.getAttributesPanel().getListenersHolder());
    return spinner;
  }

  public static LabeledSpinner createSpinner(String labelName, Node currentNode, String attributeName, XmlPreviewFileEditor fileEditor) {
    Consumer<Integer> spinnerChangeConsumer = newValue -> XMLUtil.setAttribute(currentNode, attributeName, String.valueOf(newValue));
    return createSpinner(labelName, currentNode, attributeName, spinnerChangeConsumer, fileEditor);
  }

  public static LabeledTextField createLabeledTextFieldWithAttribute(String label, Node xmlNode, String attributeName, boolean required,
                                                                     boolean enabled, XmlPreviewFileEditor fileEditor) {
    LabeledTextField textField = createLabeledTextFieldWithAttribute(label, xmlNode, attributeName, required, fileEditor);
    textField.setFocusable(enabled);
    textField.setEditable(enabled);
    return textField;
  }

  public static FileEditor createFileEditor(Node body, DefaultMutableTreeNode uiTreeNode, XmlPreviewFileEditor fileEditor, String fileType) {
    VirtualFile virtualFile = FileUtils.createVirtualFileForRawInput(fileEditor.getFile(), fileType, -1);
    FileEditor editor = TextEditorProvider.getInstance().createEditor(fileEditor.getProject(), virtualFile);
    UIFieldUtil.setText(virtualFile, ScenarioXmlFormatter.getCleanRawText(body.getTextContent()), fileEditor.getProject());
    UIFieldUtil.addChangeListener(virtualFile, editor, uiTreeNode, body, text -> body.setTextContent(text));
    return editor;
  }

  public static boolean showConfirmationDialog(Project project, String title, String message) {
    return MessageDialogBuilder.yesNo(title, message)
      .yesText("Yes")
      .noText("No")
      .asWarning()
      .ask(project);
  }

  public static <T extends JComponent> Optional<T> findComponentByClass(JPanel parent, Class<T> clazz) {
    return Arrays.stream(parent.getComponents())
      .filter(clazz::isInstance)
      .map(clazz::cast)
      .findFirst();
  }

  public static <T extends JComponent> Optional<T> findLabeledComponentByLabel(JPanel parent,
                                                                               Class<T> clazz,
                                                                               String labelText,
                                                                               Function<T, String> labelExtractor) {
    return Arrays.stream(parent.getComponents())
      .filter(clazz::isInstance)
      .map(clazz::cast)
      .filter(component -> labelText.equals(labelExtractor.apply(component)))
      .findFirst();
  }

  public static JPanel getOptionalPanelComponent(JPanel parentPanel) {
    Optional<RoundedPanel> attributePanel = findComponentByClass(parentPanel, RoundedPanel.class);
    if (attributePanel.isEmpty()) {
      return null;
    }
    Optional<DropdownSection> dropdownSection = findComponentByClass(attributePanel.get(), DropdownSection.class);
    if (dropdownSection.isEmpty()) {
      return null;
    }
    Optional<JPanel> contentPanel = findComponentByClass(dropdownSection.get(), JPanel.class);
    return contentPanel.orElse(null);
  }

  private static SuggestionProvider createSuggestionProvider(XmlPreviewFileEditor fileEditor, Node node) {
    return AggregatedSuggestionProvider
      .createProvidersAggregation(
        fileEditor.getProject(),
        SuggestionProviderHolder.getProviderKey(node.getNodeName()),
        AggregatedSuggestionProvider.Keys.VARIABLE_SUGGESTION_PROVIDER
      ).initProviders(fileEditor);
  }

  private static void applyValidationIfRequired(AutocompleteLabeledTextField field, Tag<?> tag) {
    if (ContainerUtil.exists(tag.getFieldAnnotations(), a -> a instanceof NonEmpty)) {
      field.markLabelAsRequired();
    }
    UIFieldUtil.addFieldValidation(field, tag.getFieldAnnotations());
  }

  private static void bindFieldToNode(AutocompleteLabeledTextField field, Node node, XmlPreviewFileEditor fileEditor) {
    UIFieldUtil.addChangeListener(field, node, node::setTextContent, fileEditor.getAttributesPanel().getListenersHolder());
  }
}
