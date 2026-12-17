// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.HttpDataTableBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.TableConfiguration;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SendgridRenderer extends AbstractHttpRenderer {

  private static final String SENDGRID_HTTP_METHODS_PATTERN = "GET|get|POST|post|PUT|put|DELETE|delete|PATCH|patch";

  private static final String SENDGRID_METHODS_WITHOUT_BODY = "GET|DELETE|get|delete";

  private static final String ALL_BODY_CONTENT_TYPES = "from|raw|param|multipart";

  private static final String[] SENDGRID_DROPDOWN_HTTP_METHODS = new String[]{"GET", "POST", "PUT", "DELETE", "PATCH"};

  private JPanel queryParamPanel;

  @Override
  String getHttpMethodsWithoutBody() {
    return SENDGRID_METHODS_WITHOUT_BODY;
  }

  @Override
  String[] getDropdownMethods() {
    return SENDGRID_DROPDOWN_HTTP_METHODS;
  }

  @Override
  String getAllBodyContentTypes() {
    return ALL_BODY_CONTENT_TYPES;
  }

  @Override
  Supplier<TableConfiguration> getTableConfigSupplier() {
    return () -> new TableConfiguration(TestlumNodeNamesBundle.message("node.header"), "name", "data", SendgridRenderer.class);
  }

  @Override
  String getHttpMethodsPattern() {
    return SENDGRID_HTTP_METHODS_PATTERN;
  }

  @Override
  protected JPanel createRequestPanel(Node currentHttpMethod) {
    JPanel requestPanel = super.createRequestPanel(currentHttpMethod);
    requestPanel.add(addQueryParamsSection(currentHttpMethod));
    moveBodySectionToEnd(requestPanel);
    return requestPanel;
  }

  @Override
  protected JBTable createDataTable(List<Node> dataItems,
                                    Node parentNode,
                                    XmlPreviewFileEditor fileEditor,
                                    Supplier<? extends TableConfiguration> tableContext) {
    return HttpDataTableBuilder.createConfigurableTable(dataItems, parentNode, fileEditor, tableContext);
  }


  private DropdownSection addQueryParamsSection(Node body) {
    queryParamPanel = BasicComponentFactory.transparent(new BorderLayout());
    DropdownSection queryParamDropDownSection =
      new DropdownSection(TestlumComponentNamesBundle.message("queryParams.label"), queryParamPanel);
    updateQueryParamsTable((Element)body);
    return queryParamDropDownSection;
  }

  private void updateQueryParamsTable(Element xmlTreeNode) {
    queryParamPanel.removeAll();
    List<Node> queryParamsNodes = new ArrayList<>();
    List<Element> childNodes = XMLUtil.getChildElements(xmlTreeNode);
    for (Node node : childNodes) {
      if (TestlumNodeNamesBundle.message("node.queryParam").equals(node.getNodeName())) {
        queryParamsNodes.add(node);
      }
    }
    JBTable queryParamsTable = createDataTable(
      queryParamsNodes,
      xmlTreeNode,
      fileEditor,
      () -> new TableConfiguration(
        TestlumNodeNamesBundle.message("node.queryParam"),
        "key",
        "value",
        "Key",
        "Value",
        SendgridRenderer.class
      )
    );
    queryParamPanel.add(new JBScrollPane(queryParamsTable), BorderLayout.CENTER);
  }
}