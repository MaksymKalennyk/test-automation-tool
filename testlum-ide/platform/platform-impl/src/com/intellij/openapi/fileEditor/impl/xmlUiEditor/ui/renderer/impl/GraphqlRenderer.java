// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model.Tag;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.BasicComponentFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledComboBox;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.PanelFactory;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.HttpDataTableBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig.TableConfiguration;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public class GraphqlRenderer extends AbstractHttpRenderer {

  private static final String ALL_HTTP_METHODS_PATTERN = "get|post";
  private static final String HTTP_METHODS_WITHOUT_BODY = "GET|get";
  private static final String ALL_BODY_CONTENT_TYPES = "from|raw";
  private static final String[] DROPDOWN_FOR_HTTP_METHODS = new String[] {"GET", "POST"};

  private LabeledTextField getDataField;
  private LabeledTextField getNameField;

  @Override
  public Tag<?> getTag() {
    return TagHolder.getTags().get("graphql");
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
    return () -> new TableConfiguration(
      TestlumNodeNamesBundle.message("node.header"),
      "name",
      "data",
      GraphqlRenderer.class
    );
  }

  @Override
  protected ComboBox<String> createMethodDropdown(final Node httpMethod) {
    Node httpMethodParent = httpMethod.getParentNode();
    ComboBox<String> methodDropdown = BasicComponentFactory.sizedComboBox(getDropdownMethods(), 120);
    String method = httpMethod.getNodeName().toUpperCase(Locale.getDefault());
    methodDropdown.setSelectedItem(method);
    methodDropdown.addActionListener(
      new GraphqlMethodDropdownListener(method, httpMethodParent, fileEditor)
    );
    return methodDropdown;
  }

  @Override
  protected JPanel createRequestPanel(final Node httpMethod) {
    JPanel panel = super.createRequestPanel(httpMethod);

    String method = httpMethod.getNodeName().toUpperCase(Locale.ROOT);
    if ("GET".equals(method)) {
      addGetFieldsIfNeeded(panel, httpMethod);
    } else {
      removeGetFieldsIfPresent(panel, false);
    }
    return panel;
  }

  @Override
  protected JPanel createBodyContentPanel(final Node body) {
    JPanel wrapper = super.createBodyContentPanel(body);
    if (wrapper != null && wrapper.getComponentCount() > 0 && wrapper.getComponent(0) instanceof JPanel options) {
      String multipartText = TestlumComponentNamesBundle.message("multipart.label");
      String paramText = TestlumComponentNamesBundle.message("param.label");
      Component[] comps = options.getComponents();
      for (Component component : comps) {
        if (component instanceof AbstractButton) {
          String text = ((AbstractButton) component).getText();
          if (multipartText.equals(text) || paramText.equals(text)) {
            options.remove(component);
          }
        }
      }
      options.revalidate();
      options.repaint();
    }
    return wrapper;
  }

  private void addGetFieldsIfNeeded(final JPanel panel, final Node httpMethod) {
    removeGetFieldsIfPresent(panel, false);

    Node paramNode = XMLUtil.getExistingNode(httpMethod, TestlumNodeNamesBundle.message("node.param"));

    getDataField = PanelFactory.createLabeledTextFieldWithAttribute(
      TestlumComponentNamesBundle.message("field.data"),
      paramNode,
      TestlumAttributeNamesBundle.message("attribute.data"),
      true,
      fileEditor
    );
    UIFieldUtil.addFieldValidation(getDataField,
                                   TestlumComponentNamesBundle.message("field.data").toLowerCase(),
                                   TagHolder.getTags().get("param"));

    getNameField = PanelFactory.createLabeledTextFieldWithAttribute(
      TestlumComponentNamesBundle.message("name.label"),
      paramNode,
      TestlumAttributeNamesBundle.message("attribute.name"),
      true,
      fileEditor
    );
    UIFieldUtil.addFieldValidation(getNameField,
                                   TestlumComponentNamesBundle.message("name.label").toLowerCase(),
                                   TagHolder.getTags().get("param"));

    int headersIndex = findChildIndex(panel, requestHeaders);
    if (headersIndex < 0){
      headersIndex = panel.getComponentCount();
    }
    panel.add(getDataField, headersIndex);
    panel.add(getNameField, headersIndex + 1);

    panel.revalidate();
    panel.repaint();
  }

  private void removeGetFieldsIfPresent(final JPanel panel, final boolean alsoRemoveParamNode) {
    if (getDataField != null && getDataField.getParent() == panel){
      panel.remove(getDataField);
    }
    if (getNameField != null && getNameField.getParent() == panel) {
      panel.remove(getNameField);
    }
    getDataField = null;
    getNameField = null;

    if (alsoRemoveParamNode && currentHttpMethod != null) {
      Node param = XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.param"), currentHttpMethod, false);
      if (param != null) {
        XMLUtil.removeNodeFromParent(param);
      }
    }

    panel.revalidate();
    panel.repaint();
  }

  private static int findChildIndex(final JPanel container, final JComponent child) {
    Component[] comps = container.getComponents();
    for (int i = 0; i < comps.length; i++) if (comps[i] == child) return i;
    return -1;
  }

  @Override
  protected JPanel createResponsePanel(final Node response) {
    JPanel panel = super.createResponsePanel(response);

    LabeledComboBox mode = PanelFactory.createComboBoxForAttributeNode(
      TestlumComponentNamesBundle.message("mode.label"),
      List.of(TestlumAttributeNamesBundle.message("attribute.strict"),
              TestlumAttributeNamesBundle.message("attribute.lenient")),
      response,
      TestlumAttributeNamesBundle.message("attribute.mode"),
      fileEditor
    );
    int headersIndex = findChildIndex(panel, responseHeaders);
    if (headersIndex >= 0){
      panel.add(mode, headersIndex);
    } else {
      panel.add(mode);
    }

    panel.revalidate();
    panel.repaint();
    return panel;
  }

  @Override
  protected JBTable createDataTable(final List<Node> dataItems,
                                    final Node parentNode,
                                    final XmlPreviewFileEditor fileEditor,
                                    final Supplier<? extends TableConfiguration> cfg) {
    return HttpDataTableBuilder.createConfigurableTable(dataItems, parentNode, fileEditor, getTableConfigSupplier());
  }

  private final class GraphqlMethodDropdownListener extends MethodDropdownListener {

    GraphqlMethodDropdownListener(final String initialState, final Node parent,
                                  final XmlPreviewFileEditor fileEditor) {
      super(initialState, parent, fileEditor, false);
    }

    @Override
    public void actionPerformed(final ActionEvent event) {
      super.actionPerformed(event);

      if (currentHttpMethod == null || requestPanel == null) return;
      String method = currentHttpMethod.getNodeName().toUpperCase(Locale.ROOT);
      if ("GET".equals(method)) {
        addGetFieldsIfNeeded(requestPanel, currentHttpMethod);
      } else {
        removeGetFieldsIfPresent(requestPanel, true);
      }
    }
  }
}