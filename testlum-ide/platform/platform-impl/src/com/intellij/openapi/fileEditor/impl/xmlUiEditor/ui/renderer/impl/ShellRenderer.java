// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.annotation.validation.NonEmpty;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.AbstractTagRenderer;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.util.text.Strings;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import java.awt.*;
import java.lang.annotation.Annotation;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

public class ShellRenderer extends AbstractTagRenderer {

  private static final String PANEL_TYPE_KEY = "type";
  private static final String SHELL_FILE_TAG_NAME = "shellFile";
  private static final String SHELL_COMMAND_TAG_NAME = "shellCommand";

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("shell");
  }

  @Override
  protected void createAttributeFields(JPanel panel, Element xmlTreeNode) {
    super.createAttributeFields(panel, xmlTreeNode);
    LabeledTextField fileField = findLabeledTextFieldByName(panel, "File*");
    if (fileField != null) {
      fileField.setEditable(false);
      fileField.setFocusable(false);
    }
  }

  private LabeledTextField findLabeledTextFieldByName(JPanel panel, String targetName) {
    return Arrays.stream(panel.getComponents())
      .filter(component -> component instanceof LabeledTextField)
      .map(component -> (LabeledTextField) component)
      .filter(field -> targetName.equals(field.getName()))
      .findFirst()
      .orElse(null);
  }

  @Override
  protected void createSubTagFields(JPanel panel, Element xmlTreeNode) {
    List<String> availableSubTags = ContainerUtil.map(getTag().getSubTagClasses(), Tag::getXmlTagName);

    JPanel buttonPanel = BasicComponentFactory.transparent();
    buttonPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
    buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

    ButtonGroup buttonGroup = BasicComponentFactory.buttonGroup();
    AtomicReference<StyledToggleButton> selectedButton = new AtomicReference<>(null);

    for (String option : availableSubTags) {
      StyledToggleButton toggleButton = new StyledToggleButton(StringUtil.capitalize(option));
      buttonGroup.add(toggleButton);
      buttonPanel.add(toggleButton);

      if (selectedButton.get() == null) {
        selectedButton.set(toggleButton);
        toggleButton.setSelected(true);
        toggleButton.applySelectedStyle();
      }

      toggleButton.addActionListener(e -> {
        for (Component comp : buttonPanel.getComponents()) {
          if (comp instanceof StyledToggleButton btn) {
            btn.applyDefaultStyle();
          }
        }
        toggleButton.applySelectedStyle();
        selectedButton.set(toggleButton);
      });
    }

    JButton addShellButton = BasicComponentFactory.button(AllIcons.Testlum.Icons.Plus_icon);
    applyIconButtonStyle(addShellButton);

    JPanel shellCommandPanel = BasicComponentFactory.transparent(new VerticalFlowLayout(0, 20));

    addShellButton.addActionListener(e -> {
      if (selectedButton.get() != null) {
        addShellElement(xmlTreeNode, shellCommandPanel, StringUtil.decapitalize(selectedButton.get().getText()), fileEditor);
      }
    });

    buttonPanel.add(addShellButton);
    panel.add(buttonPanel);

    List<Node> childNodes = XMLUtil.getElementNodes(xmlTreeNode);
    for (Node node : childNodes) {
      if (availableSubTags.contains(node.getNodeName())) {
        createLabeledTextFieldWithDeleteButton(node, shellCommandPanel, fileEditor);
      }
    }
    panel.add(shellCommandPanel);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);
  }

  private JPanel createLabeledTextFieldWithDeleteButton(Node node, JPanel panel, XmlPreviewFileEditor fileEditor) {
    JPanel fieldPanel = BasicComponentFactory.transparent(new BorderLayout());

    JPanel textFieldPanel = BasicComponentFactory.transparent(new BorderLayout());

    String fieldName = node.getNodeName().replaceAll("([a-z])([A-Z])", "$1 $2");
    fieldName = fieldName.substring(0, 1).toUpperCase(Locale.getDefault()) + fieldName.substring(1);
    LabeledTextField field = PanelFactory.createAutocompleteLabeledTextField(fieldName, node, fileEditor);
    UIFieldUtil.addFieldValidation(field, getTag().getFieldAnnotations());
    addShellFieldValidator(getTag(), field, node.getNodeName());
    field.markLabelAsRequired();

    textFieldPanel.add(field, BorderLayout.CENTER);

    JButton removeButton = BasicComponentFactory.button(AllIcons.Testlum.Icons.Minus_icon);
    removeButton.setPreferredSize(new Dimension(30, 30));
    removeButton.setBorderPainted(false);
    removeButton.setFocusPainted(false);
    removeButton.setContentAreaFilled(false);

    removeButton.addActionListener(e -> {
      XMLUtil.removeNodeFromParent(node);
      ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());
      panel.remove(fieldPanel);
      panel.revalidate();
      panel.repaint();
    });

    fieldPanel.putClientProperty(PANEL_TYPE_KEY, node.getNodeName());
    ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());
    fieldPanel.add(textFieldPanel, BorderLayout.CENTER);
    fieldPanel.add(removeButton, BorderLayout.EAST);
    addToPanelOrdered(fieldPanel, panel);

    return fieldPanel;
  }

  public void addToPanelOrdered(JPanel newPanel, JPanel parentPanel) {
    String newPanelType = (String) newPanel.getClientProperty(PANEL_TYPE_KEY);
    JPanel lastPanelWithSameType = null;
    for (Component component : parentPanel.getComponents()) {
      if (component instanceof JPanel jPanel) {
        String type = (String) jPanel.getClientProperty(PANEL_TYPE_KEY);
        if (type != null && type.equals(newPanelType)) {
          lastPanelWithSameType = jPanel;
        }
      }
    }
    if (lastPanelWithSameType != null) {
      parentPanel.add(newPanel, parentPanel.getComponentZOrder(lastPanelWithSameType) + 1);
    } else {
      if (SHELL_FILE_TAG_NAME.equals(newPanelType)) {
        parentPanel.add(newPanel, 0);
      } else if (SHELL_COMMAND_TAG_NAME.equals(newPanelType)) {
        parentPanel.add(newPanel);
      }
    }
    parentPanel.revalidate();
    parentPanel.repaint();
  }

  private void addShellElement(Element xmlTreeNode, JPanel panel, String type, XmlPreviewFileEditor fileEditor) {
    Node newNode = xmlTreeNode.getOwnerDocument().createElement(type);
    xmlTreeNode.appendChild(newNode);
    sortShellElements(xmlTreeNode);

    createLabeledTextFieldWithDeleteButton(newNode, panel, fileEditor);
    scheduleUIRefresh(panel);
  }

  private static void sortShellElements(Element xmlTreeNode) {
    NodeList children = xmlTreeNode.getChildNodes();
    List<Node> nodeList = new ArrayList<>();
    for (int i = 0; i < children.getLength(); i++) {
      nodeList.add(children.item(i));
    }
    nodeList.sort(Comparator.comparing(node -> node.getNodeName().equals(SHELL_FILE_TAG_NAME) ? 0 : 1));
    for (int i = 0; i < children.getLength(); i++) {
      xmlTreeNode.removeChild(children.item(i));
    }
    for (Node node : nodeList) {
      xmlTreeNode.appendChild(node);
    }
  }

  private void applyIconButtonStyle(JButton button) {
    button.setContentAreaFilled(false);
    button.setBorderPainted(false);
    button.setFocusPainted(false);
    button.setOpaque(false);
    button.setPreferredSize(new Dimension(30, 30));
  }

  protected void addShellFieldValidator(Tag<?> tag, LabeledTextField textField, String type) {
    Optional<Annotation> annotationOpt = tag.getSubTagClasses().stream().filter(s -> s.getName().equals(type))
      .findAny()
      .map(c -> Arrays.asList(c.getFieldAnnotations()))
      .stream().flatMap(List::stream)
      .filter(a -> a.annotationType().equals(NonEmpty.class))
      .findAny();

    annotationOpt.ifPresent(annotation -> {
      if (Strings.isEmptyOrSpaces(textField.getText())) {
        //FieldValidatorHolder.addFieldValidator(textField, annotation);
        UIFieldUtil.addFieldValidation(textField, new Annotation[]{annotation});
      } else {
        //FieldValidatorHolder.removeFieldValidator(textField, NonEmpty.class);
      }
      textField.setText(textField.getText().trim());
    });
  }
}