// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.HttpDataTableBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.TableConfiguration;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Node;

import java.util.List;
import java.util.function.Supplier;

public class HttpRenderer extends AbstractHttpRenderer {

  private static final String ALL_HTTP_METHODS_PATTERN = "get|post|put|delete|patch|trace|options|head";

  private static final String HTTP_METHODS_WITHOUT_BODY = "GET|DELETE|OPTIONS|HEAD|get|delete|options|head";

  private static final String ALL_BODY_CONTENT_TYPES = "from|raw|param|multipart";

  private static final String[] DROPDOWN_FOR_HTTP_METHODS =
    new String[]{"GET", "POST", "PUT", "DELETE", "PATCH", "TRACE", "HEAD", "OPTIONS"};

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("http");
  }

  @Override
  String getHttpMethodsWithoutBody() {
    return HTTP_METHODS_WITHOUT_BODY;
  }

  @Override
  String getHttpMethodsPattern() {
    return ALL_HTTP_METHODS_PATTERN;
  }

  @Override
  String[] getDropdownMethods() {
    return DROPDOWN_FOR_HTTP_METHODS;
  }

  @Override
  String getAllBodyContentTypes() {
    return ALL_BODY_CONTENT_TYPES;
  }

  @Override
  Supplier<TableConfiguration> getTableConfigSupplier() {
    return () -> new TableConfiguration(TestlumNodeNamesBundle.message("node.header"), "name", "data", HttpRenderer.class);
  }

  @Override
  protected JBTable createDataTable(List<Node> dataItems,
                                    Node parentNode,
                                    XmlPreviewFileEditor fileEditor,
                                    Supplier<? extends TableConfiguration> tableConfigurationSupplier) {
    return HttpDataTableBuilder.createConfigurableTable(dataItems, parentNode, fileEditor, getTableConfigSupplier());
  }
}