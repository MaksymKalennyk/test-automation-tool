// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.project.Project;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class ParamHttpComponentCreator extends AbstractHttpComponentCreator {

  public ParamHttpComponentCreator(Node node, XmlPreviewFileEditor fileEditor, Project project) {
    super(node, project, fileEditor);
  }

  @Override
  protected JPanel createControlPanel() {
    JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JLabel typeLabel = BasicComponentFactory.label(TestlumComponentNamesBundle.message("param.add.label"));
    controlPanel.add(typeLabel);
    createAddButtonWithListener();
    controlPanel.add(typeLabel);
    controlPanel.add(addButton);
    return controlPanel;
  }

  @Override
  protected void initializeFormFields() {
    List<Element> multipartChildNodes = XMLUtil.getChildElements(parentNode);
    for (Element childNode : multipartChildNodes) {
      RowData rowData = extractParamRowData(childNode);
      addNewFormRow(childNode, rowData, true);
    }
    updateUIComponents();
  }

  private RowData extractParamRowData(Element childNode) {
    String name = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.name"));
    String data = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.data"));
    String contentType = getElementAttributeValue(childNode, TestlumAttributeNamesBundle.message("attribute.contentType"));
    RowData rowData = new RowData();
    rowData.setName(name);
    rowData.setData(data);
    rowData.setContentType(contentType);
    return rowData;
  }

  @Override
  protected void addNewFormRow(Node childNode, RowData rowData, boolean fromXml) {
    rowPanelWrapper = PanelFactory.createHttpParamRowPanelWrapper();
    JPanel formRowPanel;
    if (rowData == null) {
      rowData = new RowData();
    }
    formRowPanel = createFormRowPanel(childNode, rowPanelWrapper, rowData, fromXml);
    rowPanelWrapper.add(formRowPanel, BorderLayout.CENTER);
    paramPanels.add(rowPanelWrapper);
    formPanel.add(rowPanelWrapper);
    updateUIComponents();
    if (this.fileEditor != null) {
      ScenarioXmlValidator.getInstance().validate(this.fileEditor.getDOMDocument());
    }
  }

  private JPanel createFormRowPanel(Node childNode,
                                    JPanel parentWrapper,
                                    RowData rowData,
                                    boolean fromXml) {
    JPanel formRowPanel = PanelFactory.createHttpParamBodyRowPanel();
    JLabel typeIndicator = BasicComponentFactory.label(TestlumComponentNamesBundle.message("parameter.label"));
    formRowPanel.add(typeIndicator);

    Node currentNode;
    if (!fromXml) {
      currentNode = XMLUtil.createChildAtIndex(parentNode, TestlumNodeNamesBundle.message("node.param"), parentWrapper.getComponentCount());
      XMLUtil.insertToParent(currentNode, (Element)parentNode, parentWrapper.getComponentCount());
    }
    else {
      currentNode = childNode;
    }
    LabeledTextField nameField = createTextComponentWithListener(TestlumComponentNamesBundle.message("name.label"),
                                                                 TestlumAttributeNamesBundle.message("attribute.name"),
                                                                 currentNode);
    formRowPanel.add(nameField);
    LabeledTextField dataField = createTextComponentWithListener(TestlumComponentNamesBundle.message("field.data"),
                                                                 TestlumAttributeNamesBundle.message("attribute.data"),
                                                                 currentNode);
    formRowPanel.add(dataField);
    createRemoveButtonWithListener(parentWrapper, currentNode);
    formRowPanel.add(removeButton);
    return formRowPanel;
  }
}
