// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

/**
 * A reusable table component for rendering and editing <header> elements inside an XML node.
 * Can handle both flat structures:
 * <header name="" value=""/>
 * and nested ones:
 * <headers>
 * <header name="" value=""/>
 * </headers>
 * <p>
 * Automatically syncs changes in the table to the DOM and supports dynamic row creation.
 */
public class HeaderTableComponent extends JBTable {

  // Tracks header nodes that are being edited or added
  private final List<Node> trackedHeaderNodes = new ArrayList<>();

  // Parent XML node where <header> or <headers> should be added
  private final Node xmlParentNode;

  // Reference to the XML editor for DOM operations
  private final XmlPreviewFileEditor fileEditor;

  // If true, wrap <header> elements in a <headers> tag
  private final boolean useHeadersWrapper;

  // Attribute names to display and bind (e.g., {"name", "value"} or {"name", "data"})
  private final String[] attributeNames;

  // Table model for dynamic row handling
  private DefaultTableModel model;

  /**
   * Creates a table component for editing <header> tags.
   *
   * @param initialHeaders    list of existing <header> nodes from XML
   * @param xmlParentNode     the parent DOM node to which new headers should be added
   * @param fileEditor        the file editor to access the DOM document
   * @param useHeadersWrapper true if <header> elements should be wrapped in a <headers> tag
   * @param attributeNames    attribute columns to display and track (e.g., "name", "data")
   */
  public HeaderTableComponent(List<Node> initialHeaders,
                              Node xmlParentNode,
                              XmlPreviewFileEditor fileEditor,
                              boolean useHeadersWrapper,
                              String[] attributeNames) {
    this.trackedHeaderNodes.addAll(initialHeaders);
    this.xmlParentNode = xmlParentNode;
    this.fileEditor = fileEditor;
    this.useHeadersWrapper = useHeadersWrapper;
    this.attributeNames = attributeNames;

    initializeTableModel(initialHeaders);
    configureTable();
    VariableAutocompleteTableConfigurer.applyAutocompleteEditor(
      fileEditor,
      rowIndex -> (rowIndex < trackedHeaderNodes.size() ? trackedHeaderNodes.get(rowIndex) : xmlParentNode),
      this,
      List.of(attributeNames[0],attributeNames[1])
    );
  }

  /**
   * Initializes the table model with data from existing headers,
   * and sets up table listeners for change detection and row auto-expansion.
   */
  private void initializeTableModel(List<Node> initialHeaders) {
    model = new DefaultTableModel(attributeNames, 0);

    // Populate table from existing <header> elements
    for (Node header : initialHeaders) {
      Object[] rowData = Arrays.stream(attributeNames)
        .map(attr -> XMLUtil.getNodeAttributeValue(header, attr))
        .toArray();
      model.addRow(rowData);
    }
    // Add initial empty row for convenience
    model.addRow(createEmptyRow());
    // Listen for changes in table model to sync with DOM
    model.addTableModelListener(this::handleModelChange);
    // Add a new row automatically when the last row is edited
    model.addTableModelListener(e -> {
      if (e.getType() != TableModelEvent.INSERT &&
          e.getLastRow() == model.getRowCount() - 1 &&
          hasNonEmptyCells(e.getLastRow())) {
        model.addRow(createEmptyRow());
      }
    });
    addMouseListener();
  }

  /**
   * Applies basic rendering setup for the table.
   */
  private void configureTable() {
    setModel(model);
    setDefaultRenderer(Object.class, (tbl, value, isSelected, hasFocus, row, column) ->
      new JTextField(value != null ? value.toString() : "")
    );
  }

  /**
   * Synchronizes the XML DOM when the table model changes.
   */
  private void handleModelChange(TableModelEvent e) {
    int row = e.getFirstRow();
    boolean isNewRow = row >= trackedHeaderNodes.size();
    boolean isRemoving = e.getType() == TableModelEvent.DELETE;

    if (isRemoving) return;

    boolean emptyRow = isRowEmpty(row);
    // If row was cleared, remove associated <header> from DOM
    if (emptyRow && !isNewRow) {
      Element toRemove = (Element)trackedHeaderNodes.get(row);
      XMLUtil.removeNodeFromParent(toRemove);
      trackedHeaderNodes.remove(row);
      removeEmptyHeadersWrapperIfNeeded();
      return;
    }

    if (emptyRow) return;
    // Determine where to insert the <header> (flat or inside <headers>)
    Node targetParent = useHeadersWrapper
                        ? getOrCreateHeadersWrapper()
                        : xmlParentNode;

    Element headerElement;
    if (isNewRow) {
      headerElement = fileEditor.getDOMDocument().createElement("header");
      if (targetParent.getParentNode().getNodeName().equals("graphql")) {
        if (targetParent.getNodeName().equals("get")) {
          handleGraphqlHeaderInsert(targetParent, "param", headerElement);
        } else {
          handleGraphqlHeaderInsert(targetParent, "body", headerElement);
        }
        trackedHeaderNodes.add(headerElement);
      } else {
        targetParent.appendChild(headerElement);
        trackedHeaderNodes.add(headerElement);
      }
    }
    else {
      headerElement = (Element)trackedHeaderNodes.get(row);
    }
    // Update header attributes from table values
    for (int i = 0; i < attributeNames.length; i++) {
      headerElement.setAttribute(attributeNames[i], (String)model.getValueAt(row, i));
    }
    // Cleanup DOM if all rows are empty
    if (isModelFullyEmpty()) {
      if (useHeadersWrapper) {
        removeEmptyHeadersWrapperIfNeeded();
      }
      else {
        trackedHeaderNodes.forEach(XMLUtil::removeNodeFromParent);
        trackedHeaderNodes.clear();
      }
    }
    ScenarioXmlValidator.getInstance().validate(fileEditor.getDOMDocument());
  }

  private static void handleGraphqlHeaderInsert(Node targetParent, String lastNodeName, Element headerElement) {
    boolean isInserted = false;

    NodeList childNodes = targetParent.getChildNodes();
    for (int i = 0; i < childNodes.getLength(); i++) {
      Node node = childNodes.item(i);
      if (node.getNodeName().equals(lastNodeName) && !isInserted) {
        targetParent.insertBefore(headerElement, node);
        isInserted = true;
      }
    }

    if (!isInserted) {
      targetParent.appendChild(headerElement);
    }
  }

  /**
   * Creates an empty row with the correct number of columns.
   */
  private Object[] createEmptyRow() {
    Object[] row = new Object[attributeNames.length];
    Arrays.fill(row, "");
    return row;
  }

  /**
   * Checks whether the row is fully empty (all columns blank).
   */
  private boolean isRowEmpty(int row) {
    for (int col = 0; col < attributeNames.length; col++) {
      String val = (String)model.getValueAt(row, col);
      if (val != null && !val.trim().isEmpty()) return false;
    }
    return true;
  }

  /**
   * Returns true if the row contains at least one non-empty cell.
   */
  private boolean hasNonEmptyCells(int row) {
    return !isRowEmpty(row);
  }

  /**
   * Checks if the entire table contains only empty rows.
   */
  private boolean isModelFullyEmpty() {
    for (int row = 0; row < model.getRowCount(); row++) {
      if (!isRowEmpty(row)) return false;
    }
    return true;
  }

  /**
   * Finds or creates a <headers> node inside the parent XML node.
   */
  private Node getOrCreateHeadersWrapper() {
    Node headersNode = XMLUtil.findNodeByName("headers", xmlParentNode, false);
    if (headersNode == null) {
      headersNode = fileEditor.getDOMDocument().createElement("headers");
      xmlParentNode.appendChild(headersNode);
    }
    return headersNode;
  }

  /**
   * Removes <headers> node from DOM if it no longer contains any <header> children.
   */
  private void removeEmptyHeadersWrapperIfNeeded() {
    if (!useHeadersWrapper) return;

    Node headersNode = XMLUtil.findNodeByName("headers", xmlParentNode, false);
    if (headersNode != null) {
      List<Node> children = XMLUtil.findNodesByName("header", headersNode, false);
      if (children.isEmpty()) {
        XMLUtil.removeNodeFromParent(headersNode);
      }
    }
  }

  private void addMouseListener() {
    addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int row = rowAtPoint(e.getPoint());
        int column = columnAtPoint(e.getPoint());
        if(isCellEditable(row, column)) {
          editCellAt(row, column);
          Component editor = getEditorComponent();
          if(editor != null){
            editor.requestFocus();
          }
        }
      }
    });
  }
}