// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelEvent;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.VariableAutocompleteTableConfigurer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.ElasticSearchRenderer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.GraphqlRenderer;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.SendgridRenderer;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Supplier;


public class HttpDataTableBuilder {

  private static final List<ConditionalTableParamBuilder> tableBuilders =
    List.of(new QueryParamTableBuilder(), new HeaderParamTableBuilder());

  /**
   * Create a configurable table for editing XML data
   *
   * @param dataItems                  List of existing data items
   * @param parentNode                 Parent XML node to modify
   * @param fileEditor                 XML file editor
   * @param tableConfigurationSupplier supplier with configuration class
   * @return JBTable configured with specified parameters
   */
  public static JBTable createConfigurableTable(List<Node> dataItems,
                                                Node parentNode,
                                                XmlPreviewFileEditor fileEditor,
                                                Supplier<? extends TableConfiguration> tableConfigurationSupplier) {
    TableConfiguration configuration = tableConfigurationSupplier.get();
    JBTable dataTable = new JBTable();
    List<Node> tableItems = new ArrayList<>(dataItems);
    DefaultTableModel model = createTableModel(tableItems, configuration);
    model.addTableModelListener(e -> {
      handleRequestTableModelChange(fileEditor, parentNode, e, tableItems,
                                    model, configuration);
    });
    setupTableDataListeners(dataTable, model, fileEditor, parentNode);
    setupWindowFocusLostListener(dataTable);
    return dataTable;
  }

  private static void setupTableDataListeners(JBTable dataTable, DefaultTableModel model,
                                              XmlPreviewFileEditor fileEditor, Node parentNode) {
    dataTable.setModel(model);
    dataTable.setDefaultRenderer(Object.class, (table, value, isSelected, hasFocus, row, column) ->
      new JTextField(value != null ? value.toString() : "")
    );
    addMouseListener(dataTable);
    VariableAutocompleteTableConfigurer.applyAutocompleteEditor(
      fileEditor,
      rowIndex -> parentNode,
      dataTable,
      List.of(TestlumAttributeNamesBundle.message("attribute.key"),TestlumAttributeNamesBundle.message("attribute.value"))
    );

    model.addTableModelListener(e -> {
      if (e.getType() != TableModelEvent.INSERT &&
          e.getLastRow() == ((DefaultTableModel)e.getSource()).getRowCount() - 1) {
        String changedValue = (String)((DefaultTableModel)e.getSource()).getValueAt(e.getLastRow(), e.getColumn());
        if (!changedValue.isEmpty()) {
          ((DefaultTableModel)e.getSource()).addRow(new Object[]{"", ""});
        }
      }
    });
  }

  private static DefaultTableModel createTableModel(List<Node> tableItems, TableConfiguration configuration) {
    DefaultTableModel tableModel = new DefaultTableModel(
      new String[]{
        configuration.getKeyColumnName(),
        configuration.getValueColumnName()
      },
      0
    );

    tableItems.forEach(tableData -> tableModel.addRow(new Object[]{
      XMLUtil.getNodeAttributeValue(tableData, configuration.getXmlKeyAttributeName()),
      XMLUtil.getNodeAttributeValue(tableData, configuration.getXmlValueAttributeName())
    }));

    tableModel.addRow(new Object[]{"", ""});

    return tableModel;
  }

  private static void addMouseListener(JBTable dataTable) {
    dataTable.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int row = dataTable.rowAtPoint(e.getPoint());
        int column = dataTable.columnAtPoint(e.getPoint());
        if(dataTable.isCellEditable(row, column)) {
          dataTable.editCellAt(row, column);
          Component editor = dataTable.getEditorComponent();
          if(editor != null){
            editor.requestFocus();
          }
        }
      }
    });
  }

  private static void handleRequestTableModelChange(XmlPreviewFileEditor fileEditor,
                                                    Node parentNode,
                                                    TableModelEvent e,
                                                    List<Node> tableParams,
                                                    DefaultTableModel model,
                                                    TableConfiguration configuration) {
    int row = e.getFirstRow();
    boolean isNewRow = row >= tableParams.size();
    boolean isRemoving = e.getType() == TableModelEvent.DELETE;
    Element dataNode;
    if (isRemoving) return;
    String key = (String)model.getValueAt(row, 0);
    String value = (String)model.getValueAt(row, 1);
    if(processRowIfBlank(key, value, tableParams, isNewRow, e)) {
      return;
    }
    boolean isSendgridRenderer = configuration.getRenderedClass().equals(SendgridRenderer.class);
    boolean isElasticRenderer = configuration.getRenderedClass().equals(ElasticSearchRenderer.class);
    boolean isGraphqlRenderer = configuration.getRenderedClass().equals(GraphqlRenderer.class);
    dataNode = fileEditor.getDOMDocument().createElement(configuration.getNodeName());
    if (isSendgridRenderer) {
      handleSendgridTableUpdate(dataNode, tableParams, parentNode, configuration, key, value, row, isNewRow);
    }
    else if (isElasticRenderer) {
      handleElasticTableUpdate(dataNode, tableParams, parentNode, configuration, key, value, row, isNewRow);
    } else if (isGraphqlRenderer) {
      handleGraphqlTableUpdate(dataNode, tableParams, parentNode, configuration, key, value, row, isNewRow);
    }
    else {
      handleGeneralTableUpdate(dataNode, tableParams, parentNode, configuration, key, value, row, isNewRow);
    }
    if (isTableEmpty(model)) {
      Node elementToRemove = XMLUtil.findNodeByName(configuration.getNodeName(), parentNode, false);
      if (elementToRemove != null) {
        XMLUtil.removeNodeFromParent(elementToRemove);
      }
    }
  }

  private static boolean processRowIfBlank(String key, String value, List<Node> tableParams, boolean isNewRow, TableModelEvent e) {
    int row = e.getFirstRow();
    if(key.isEmpty() && value.isEmpty()){
      if(!isNewRow){
        Element dataNode = (Element)tableParams.get(row);
        tableParams.remove(dataNode);
        XMLUtil.removeNodeFromParent(dataNode);
      }
      return true;
    }
    return false;
  }

  private static void handleElasticTableUpdate(Element dataNode,
                                               List<Node> tableParams,
                                               Node parentNode,
                                               TableConfiguration configuration,
                                               String key,
                                               String value,
                                               int row,
                                               boolean isNewRow) {
    boolean isHeader = TestlumNodeNamesBundle.message("node.header").equals(dataNode.getNodeName());
    boolean isParam = TestlumNodeNamesBundle.message("node.param").equals(dataNode.getNodeName());
    Node foundParent = tableParams.isEmpty() ? parentNode : tableParams.get(0).getParentNode();
    if (isNewRow) {
      new ElasticTableBuilder().handleInsertion(dataNode, isHeader, isParam, tableParams, parentNode, foundParent);
    }
    else {
      dataNode = (Element)tableParams.get(row);
    }
    setNodeAttributes(dataNode, configuration, key, value);
  }

  private static void handleGraphqlTableUpdate(Element dataNode,
                                               List<Node> tableParams,
                                               Node parentNode,
                                               TableConfiguration configuration,
                                               String key,
                                               String value,
                                               int row,
                                               boolean isNewRow) {
    Node foundParent = tableParams.isEmpty() ? parentNode : tableParams.get(0).getParentNode();
    if (isNewRow) {
      new GraphqlTableBuilder().handleInsertion(dataNode, tableParams, parentNode, foundParent);
    }
    else {
      dataNode = (Element)tableParams.get(row);
    }
    setNodeAttributes(dataNode, configuration, key, value);
  }

  private static void handleGeneralTableUpdate(Element dataNode,
                                               List<Node> tableParams,
                                               Node parentNode,
                                               TableConfiguration configuration,
                                               String key,
                                               String value,
                                               int row,
                                               boolean isNewRow) {
    if (isNewRow) {
      Node foundParent = tableParams.isEmpty() ? parentNode : tableParams.get(0).getParentNode();
      new HeaderParamTableBuilder().handleInsertion(dataNode, parentNode, tableParams, foundParent);
    }
    else {
      dataNode = (Element)tableParams.get(row);
    }
    setNodeAttributes(dataNode, configuration, key, value);
  }

  private static void handleSendgridTableUpdate(Element dataNode,
                                                List<Node> tableParams,
                                                Node parentNode,
                                                TableConfiguration configuration,
                                                String key,
                                                String value,
                                                int row,
                                                boolean isNewRow) {
    boolean isHeader = TestlumNodeNamesBundle.message("node.header").equals(dataNode.getNodeName());
    boolean isQueryParam = TestlumNodeNamesBundle.message("node.queryParam").equals(dataNode.getNodeName());
    Node parent = tableParams.isEmpty() ? parentNode : tableParams.get(0).getParentNode();
    if (isNewRow) {
      Node finalDataNode = dataNode;
      tableBuilders.stream()
        .filter(builder -> builder.shouldHandle(isHeader, isQueryParam))
        .findFirst()
        .ifPresent(builder -> builder.handleInsertion(finalDataNode, parentNode, tableParams, parent));
    }
    else {
      dataNode = (Element)tableParams.get(row);
    }
    setNodeAttributes(dataNode, configuration, key, value);
  }

  private static void setNodeAttributes(Element node, TableConfiguration configuration, String key, String value) {
    node.setAttribute(configuration.getXmlKeyAttributeName(), key);
    node.setAttribute(configuration.getXmlValueAttributeName(), value);
    ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());
  }

  private static boolean isTableEmpty(DefaultTableModel model) {
    for (int i = 0; i < model.getRowCount(); i++) {
      String key = (String)model.getValueAt(i, 0);
      String value = (String)model.getValueAt(i, 1);
      if ((key != null && !key.trim().isEmpty()) || (value != null && !value.trim().isEmpty())) {
        return false;
      }
    }
    return true;
  }

  private static void setupWindowFocusLostListener(JBTable dataTable) {
    SwingUtilities.invokeLater(() -> {
      Window window = SwingUtilities.getWindowAncestor(dataTable);
      if (window != null) {
        window.addWindowFocusListener(new WindowAdapter() {
          @Override
          public void windowLostFocus(WindowEvent e) {
            if (dataTable.isEditing()) {
              dataTable.getCellEditor().stopCellEditing();
            }
          }
        });
      }
    });
  }
}
