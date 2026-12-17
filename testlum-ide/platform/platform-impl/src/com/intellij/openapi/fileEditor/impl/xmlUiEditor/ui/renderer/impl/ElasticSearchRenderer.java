// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.HttpDataTableBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.TableConfiguration;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.WarningDataTableBuilder;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ElasticSearchRenderer extends AbstractHttpRenderer {

  private static final String ELASTIC_METHODS_WO_BODY = "GET|get|DELETE|delete|HEAD|head";

  private static final String ELASTIC_METHOD_PATTERN = "get|post|put|delete|head";

  private static final String[] DROPDOWN_METHODS_FOR_ELASTIC_REQUEST = new String[]{"GET", "POST", "PUT", "DELETE", "HEAD"};

  private static final String ALL_BODY_CONTENT_TYPES = "from|raw|param|multipart";

  private JPanel paramPanel;

  private JPanel warningPanel;

  @Override
  String getHttpMethodsWithoutBody() {
    return ELASTIC_METHODS_WO_BODY;
  }

  @Override
  String getHttpMethodsPattern() {
    return ELASTIC_METHOD_PATTERN;
  }

  @Override
  String[] getDropdownMethods() {
    return DROPDOWN_METHODS_FOR_ELASTIC_REQUEST;
  }

  @Override
  String getAllBodyContentTypes() {
    return ALL_BODY_CONTENT_TYPES;
  }

  @Override
  Supplier<TableConfiguration> getTableConfigSupplier() {
    return () -> new TableConfiguration(TestlumNodeNamesBundle.message("node.header"), "name", "data", ElasticSearchRenderer.class);
  }

  @Override
  protected JPanel createRequestPanel(Node currentHttpMethod) {
    JPanel requestPanel = super.createRequestPanel(currentHttpMethod);
    requestPanel.add(addParamsSection(currentHttpMethod));
    return requestPanel;
  }

  @Override
  protected JPanel createResponsePanel(Node response) {
    JPanel responsePanel = super.createResponsePanel(response);
    responsePanel.add(addWarningsSection(response));
    moveBodySectionToEnd(requestPanel);
    return responsePanel;
  }

  private DropdownSection addWarningsSection(Node responseNode) {
    warningPanel = BasicComponentFactory.transparent(new BorderLayout());
    DropdownSection warningDropDownSection =
      new DropdownSection(TestlumComponentNamesBundle.message("warnings.label"), warningPanel);
    updateWarningsTable((Element)responseNode);
    return warningDropDownSection;
  }

  @Override
  protected JBTable createDataTable(List<Node> dataItems,
                                    Node parentNode,
                                    XmlPreviewFileEditor fileEditor,
                                    Supplier<? extends TableConfiguration> tableContext) {
    return HttpDataTableBuilder.createConfigurableTable(dataItems, parentNode, fileEditor, tableContext);
  }

  private DropdownSection addParamsSection(Node body) {
    paramPanel = BasicComponentFactory.transparent(new BorderLayout());
    DropdownSection paramsDropDownSection = new DropdownSection(TestlumComponentNamesBundle.message("params.label"), paramPanel);
    updateParamsTable((Element)body);
    return paramsDropDownSection;
  }

  private void updateParamsTable(Element xmlTreeNode) {
    paramPanel.removeAll();
    List<Node> paramsNodes = new ArrayList<>();
    List<Element> childNodes = XMLUtil.getChildElements(xmlTreeNode);
    for (Node node : childNodes) {
      if (TestlumNodeNamesBundle.message("node.param").equals(node.getNodeName())) {
        paramsNodes.add(node);
      }
    }
    JBTable paramsTable = createDataTable(paramsNodes, xmlTreeNode, fileEditor,
                                          () -> new TableConfiguration("param",
                                                                       "name",
                                                                       "data",
                                                                       ElasticSearchRenderer.class));
    paramPanel.add(new JBScrollPane(paramsTable), BorderLayout.CENTER);
  }

  private void updateWarningsTable(Element xmlTreeNode) {
    warningPanel.removeAll();
    List<Node> warningNodes = new ArrayList<>();
    List<Element> childNodes = XMLUtil.getChildElements(xmlTreeNode);
    for (Node node : childNodes) {
      if (TestlumNodeNamesBundle.message("node.warning").equals(node.getNodeName())) {
        warningNodes.add(node);
      }
    }
    JBTable warningsTable = WarningDataTableBuilder.createWarningTable(warningNodes, xmlTreeNode, fileEditor);

    TableCellEditor tableCellEditor = warningsTable.getColumnModel().getColumn(0).getCellEditor();
    if (tableCellEditor == null){
      tableCellEditor = warningsTable.getDefaultEditor(String.class);
    }
    if (tableCellEditor instanceof DefaultCellEditor) {
      ((DefaultCellEditor) tableCellEditor).setClickCountToStart(1);
    }
    warningsTable.setSurrendersFocusOnKeystroke(true);

    warningPanel.add(new JBScrollPane(warningsTable), BorderLayout.CENTER);
  }
}

