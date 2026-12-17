// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.scenario.NavigateCommand;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.util.Optional;

public class WebNavigateRenderer extends DefaultTagRenderer {

  private static final String PATH_LABEL = TestlumComponentNamesBundle.message("path.label");
  private static final String ASTERISK = "*";

  @Override
  protected void createAttributeFields(JPanel panel, Element xmlTreeNode) {
    super.createAttributeFields(panel, xmlTreeNode);
    super.addAllOptionalAttributeFieldsToDropDownSection(panel);

    removePathFieldFromOptionalAttributes(panel);
    Optional<LabeledComboBox> comboBox = PanelFactory.findComponentByClass(panel, LabeledComboBox.class);
    comboBox.ifPresent(box -> configureNavigateComboBox(box.getSelectedItem().toString(), panel, xmlTreeNode, fileEditor));
    if (comboBox.isEmpty()) {
      return;
    }
    UIFieldUtil.addChangeListener(comboBox.get(), xmlTreeNode, e -> {
      configureNavigateComboBox(e, panel, xmlTreeNode, fileEditor);
    }, fileEditor.getAttributesPanel().getListenersHolder());
  }

  private void configureNavigateComboBox(String selectedItem, JPanel panel, Node node, XmlPreviewFileEditor fileEditor) {
    boolean isToOptionChosen = NavigateCommand.TO.value().equals(selectedItem);

    if (isToOptionChosen) {
      LabeledTextField textField =
        PanelFactory.createLabeledTextFieldWithAttribute(PATH_LABEL, node, fileEditor);
      UIFieldUtil.addFieldValidation(textField, TestlumNodeNamesBundle.message("node.path"), getTag());
      textField.markLabelAsRequired();
      panel.add(textField, 2);
      XMLUtil.setAttribute(node, TestlumNodeNamesBundle.message("node.path"), XMLUtil.getNodeAttributeValue(node, "path"));
      textField.setText(XMLUtil.getNodeAttributeValue(node,  TestlumNodeNamesBundle.message("node.path")));
    } else {
      XMLUtil.removeAttribute(node, TestlumNodeNamesBundle.message("node.path"));
      PanelFactory.findLabeledComponentByLabel(panel, LabeledTextField.class, PATH_LABEL + ASTERISK, LabeledTextField::getLabelText)
        .ifPresent(panel::remove);
    }
    XMLUtil.setAttribute(node, TestlumNodeNamesBundle.message("node.command"), selectedItem);
    scheduleUIRefresh(panel);
  }

  private static void removePathFieldFromOptionalAttributes(JPanel panel) {
    Optional<RoundedPanel> optionalAttributePanel = PanelFactory.findComponentByClass(panel, RoundedPanel.class);
    if (optionalAttributePanel.isEmpty()) return;

    Optional<DropdownSection> optionalDropdownSection =
      PanelFactory.findComponentByClass(optionalAttributePanel.get(), DropdownSection.class);
    if (optionalDropdownSection.isEmpty()) return;

    Optional<JPanel> optionalContentPanel = PanelFactory.findComponentByClass(optionalDropdownSection.get(), JPanel.class);
    if (optionalContentPanel.isEmpty()) return;

    JPanel contentPanel = optionalContentPanel.get();

    Optional<LabeledTextField> pathTextField = PanelFactory
      .findLabeledComponentByLabel(contentPanel, LabeledTextField.class,
                                   TestlumComponentNamesBundle.message("path.label"), LabeledTextField::getLabelText);
    pathTextField.ifPresent(contentPanel::remove);
  }
}
