// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownSection;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.DropdownToggleButton;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.table.JBTable;

import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil.getPathToComponent;

public class FocusRestoreHelper {

  private final AttributesPanel attributesPanel;
  private final LinkedList<FocusAttributeItem> focusItemHistory = new LinkedList<>();
  private static final int REPAINT_ATTRIBUTE_TIMER_TIMEOUT = 50;

  private static final String ARRAY_OPEN_BRACKET = "[";
  private static final String ARRAY_CLOSE_BRACKET = "]";
  private static final String Y_COORDINATE_OPEN_PARENTHESIS = "(";
  private static final String Y_COORDINATE_CLOSE_PARENTHESIS = ")";

  public FocusRestoreHelper(AttributesPanel attributesPanel) {
    this.attributesPanel = attributesPanel;
  }

  MouseAdapter createListenerOnAttributeFocus(Container container) {
    return new MouseAdapter() {
      @Override
      public void mousePressed(MouseEvent e) {
        pushFocusItem(e.getComponent(), container);
      }

      @Override
      public void mouseClicked(MouseEvent e) {
        pushFocusItem(e.getComponent(), container);
      }
    };
  }

  private void pushFocusItem(Component targetComponent, Container container) {
    StringBuilder pathToComponent = getPathToComponent(targetComponent, container);
    UIPathBuilder.enrichPathWithTableData(targetComponent, pathToComponent);
    JScrollPane scrollPane = getTopmostScrollPane(targetComponent);
    Point point = scrollPane.getViewport().getViewPosition();
    focusItemHistory.push(new FocusAttributeItem(pathToComponent.toString(), point, getPanelsData(container)));
  }

  private JBScrollPane getTopmostScrollPane(Component targetComponent) {
    JBScrollPane topmostScrollPane = null;
    Component current = targetComponent;
    while (current != null) {
      if (current instanceof JBScrollPane) {
        topmostScrollPane = (JBScrollPane) current;
      }
      current = current.getParent();
    }
    return topmostScrollPane;
  }

  private HashMap<String, Boolean> getPanelsData(Container container) {
    HashMap<String, Boolean> panelsState = new HashMap<>();
    collectDropdownSections(container)
      .forEach(d -> {
        for(Component component : d.getComponents()) {
          if(component instanceof DropdownToggleButton toggleButton) {
            panelsState.put(getPathToComponent(d, container).toString(), toggleButton.isSelected());
          }
        }
      });
    return panelsState;
  }

  private List<DropdownSection> collectDropdownSections(Container panel){
    List<DropdownSection> dropdownSections = new ArrayList<>();
    for (Component component : panel.getComponents()) {
      if (component instanceof DropdownSection dropdownSection) {
        dropdownSections.add(dropdownSection);
      } else if (component instanceof Container) {
        dropdownSections.addAll(collectDropdownSections((Container) component));
      }
    }
    return dropdownSections;
  }

  void restoreFocusState(JPanel attributesPanel) {
    FocusAttributeItem focusItem = focusItemHistory.peekFirst();
    if (focusItem != null) {
      SwingUtilities.invokeLater(() -> {
        Component owner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getPermanentFocusOwner();
        if (owner != null && SwingUtilities.isDescendingFrom(owner, attributesPanel)) {
          return;
        }
        String[] indicesToAttribute = UIPathBuilder.parsePathToAttribute(focusItem.pathToAttribute);
        Container parentContainer = attributesPanel;
        int arrIndex;
        for (arrIndex = 0; arrIndex < indicesToAttribute.length - 1; arrIndex++) {
          int indexOfComponent = Integer.parseInt(indicesToAttribute[arrIndex]);
          if(parentContainer.getComponentCount() == 0){
            parentContainer = parentContainer.getParent();
            break;
          }
          if (parentContainer.getComponentCount() <= indexOfComponent) {
            break;
          }
          parentContainer = (Container)parentContainer.getComponent(indexOfComponent);
        }
        int indexOfTargetComponent = Integer.parseInt(indicesToAttribute[arrIndex]);
        if(parentContainer.getComponentCount() > indexOfTargetComponent) {
          Component targetComponent = parentContainer.getComponent(indexOfTargetComponent);
          proceedFocus(targetComponent, focusItem);
          proceedPanelToggling(attributesPanel, focusItem);
        }
      });
    }
  }

  private void proceedFocus(Component targetComponent, FocusAttributeItem focusItem) {
    Point focusPoint = focusItem.focusPoint;
    if (targetComponent instanceof JTextComponent textField) {
      textField.setCaretPosition(textField.getText().length());
    } else if (focusItem.pathToAttribute.contains(ARRAY_OPEN_BRACKET)) {
      processTableFocus(targetComponent, focusItem);
    } else if (SwingUtilities.getAncestorOfClass(DropdownSection.class, targetComponent) != null) {
      focusPoint = handleDropdownFocus(targetComponent, focusItem);
    }
    targetComponent.requestFocusInWindow();
    setScrollPoint((JComponent)targetComponent, focusPoint);
  }

  private void processTableFocus(Component targetComponent, FocusAttributeItem focusItem) {
    JBTable table = getJBTable(targetComponent);
    if(table != null) {
      int row = UIPathBuilder.extractRowFromPath(focusItem);
      int column = UIPathBuilder.extractColumnFromPath(focusItem);
      SwingUtilities.invokeLater(() -> focusOnCell(table, row, column));
      setScrollPointForTable(targetComponent, focusItem.pathToAttribute);
    }
  }

  private JBTable getJBTable(Component component) {
    if(component instanceof JTableHeader){
      return (JBTable)((JTableHeader)component).getTable();
    }
    if (component instanceof JBTable table) {
      return table;
    } else if (component instanceof Container container) {
      for (Component child : container.getComponents()) {
        JBTable table = getJBTable(child);
        if (table != null) {
          return table;
        }
      }
    }
    return null;
  }

  private void focusOnCell(JBTable table, int rowIndex, int columnIndex) {
    table.requestFocus();
    table.setRowSelectionInterval(rowIndex, rowIndex);
    table.setColumnSelectionInterval(columnIndex, columnIndex);
    TableCellEditor cellEditor = table.getCellEditor(rowIndex, columnIndex);
    if (cellEditor != null) {
      Component editorComponent = cellEditor.getTableCellEditorComponent(table, table.getValueAt(rowIndex, columnIndex), true, rowIndex, columnIndex);
      if (editorComponent instanceof JTextField textField) {
        textField.grabFocus();
        table.editCellAt(rowIndex, columnIndex);
        textField.requestFocusInWindow();
      }
    }
    table.repaint();
  }

  private static void setScrollPointForTable(Component targetComponent, String pathToAttribute) {
    int yCoordinate = Integer.parseInt(pathToAttribute.substring(
      pathToAttribute.indexOf(Y_COORDINATE_OPEN_PARENTHESIS) + 1,
      pathToAttribute.indexOf(Y_COORDINATE_CLOSE_PARENTHESIS)
    ));
    JBScrollPane scrollPane = (JBScrollPane)SwingUtilities.getAncestorOfClass(JBScrollPane.class, targetComponent);
    if(scrollPane != null) {
      scrollPane.getViewport().getView().setLocation(new Point(0, yCoordinate));
    }
  }

  private Point handleDropdownFocus(Component targetComponent, FocusAttributeItem focusItem) {
    if(!(targetComponent instanceof DropdownToggleButton)) {
      while (!(targetComponent instanceof DropdownSection)) {
        targetComponent = targetComponent.getParent();
      }
      return focusItemHistory.get(focusItemHistory.size() - 1).focusPoint();
    }
    return focusItem.focusPoint;
  }

  private void setScrollPoint(JComponent component, Point focusPoint) {
    Timer timer = new Timer(REPAINT_ATTRIBUTE_TIMER_TIMEOUT, e -> {
      if (component.isShowing() && component.isDisplayable() && component.getHeight() > 0) {
        if (attributesPanel.getComponentCount() != 0) {
          JBScrollPane scrollPane = (JBScrollPane)attributesPanel.getComponent(0);
          scrollPane.getViewport().setViewPosition(focusPoint);
        }
        ((Timer)e.getSource()).stop();
      }
    });
    timer.setRepeats(true);
    timer.start();
  }

  private void proceedPanelToggling(JPanel attributesPanel, FocusAttributeItem focusItem) {
    for(DropdownSection dropdownSectionNew : collectDropdownSections(attributesPanel)){
      if (dropdownSectionNew.getExpandableHeader().isSelected()) {
        focusItem.panelsState.put(getPathToComponent(dropdownSectionNew, attributesPanel).toString(), true);
      }
      boolean isSelected = focusItem.panelsState.getOrDefault(
        getPathToComponent(dropdownSectionNew, attributesPanel).toString(), false);
      dropdownSectionNew.updateContent(isSelected);
      Arrays.stream(dropdownSectionNew.getComponents()).filter(c -> c instanceof DropdownToggleButton).findFirst()
        .ifPresent(b -> {
          SwingUtilities.invokeLater(() -> {
            ((DropdownToggleButton)b).setSelected(isSelected);
            if (b.getParent() instanceof DropdownSection dropdownSection) {
              dropdownSection.updateContent(isSelected);
            }
          });
      });
    }
  }

  public void clearFocusHistory() {
    focusItemHistory.clear();
  }

  private static class UIPathBuilder {

    private static void enrichPathWithTableData(Component targetComponent, StringBuilder pathToComponent) {
      if(isTableCell(targetComponent)) {
        appendTableCellData(targetComponent, pathToComponent);
        appendYCoordinate(targetComponent, pathToComponent);
      }
    }

    private static boolean isTableCell(Component targetComponent) {
      if (targetComponent instanceof JBTable table) {
        return table.isEditing() &&
               table.getEditingRow() == table.getSelectedRow() &&
               table.getEditingColumn() == table.getSelectedColumn();
      }
      return false;
    }

    private static void appendTableCellData(Component targetComponent, StringBuilder pathToComponent) {
      JBTable table = (JBTable) targetComponent;
      pathToComponent.append(ARRAY_OPEN_BRACKET)
        .append(table.getEditingRow())
        .append(ARRAY_CLOSE_BRACKET)
        .append(ARRAY_OPEN_BRACKET)
        .append(table.getEditingColumn())
        .append(ARRAY_CLOSE_BRACKET);
    }

    private static void appendYCoordinate(Component targetComponent, StringBuilder pathToComponent) {
      JBScrollPane scrollPane = (JBScrollPane) SwingUtilities.getAncestorOfClass(JBScrollPane.class, targetComponent);
      if (scrollPane != null) {
        int yCoordinate = scrollPane.getViewport().getView().getLocation().y;
        pathToComponent.append(Y_COORDINATE_OPEN_PARENTHESIS)
          .append(yCoordinate)
          .append(Y_COORDINATE_CLOSE_PARENTHESIS);
      }
    }

    private static String[] parsePathToAttribute(String pathToAttribute) {
      String[] indicesToAttribute = pathToAttribute.split(",");
      String lastAttribute = indicesToAttribute[indicesToAttribute.length - 1];
      if (lastAttribute.contains(ARRAY_OPEN_BRACKET) && lastAttribute.contains(ARRAY_CLOSE_BRACKET)) {
        indicesToAttribute[indicesToAttribute.length - 1] = lastAttribute
          .substring(0, lastAttribute.indexOf(ARRAY_OPEN_BRACKET));
      }
      return indicesToAttribute;
    }

    private static int extractColumnFromPath(FocusAttributeItem focusItem) {
      return Integer.parseInt(focusItem.pathToAttribute.substring(focusItem.pathToAttribute.lastIndexOf(ARRAY_OPEN_BRACKET) + 1,
                                                                  focusItem.pathToAttribute.lastIndexOf(ARRAY_CLOSE_BRACKET)));
    }

    private static int extractRowFromPath(FocusAttributeItem focusItem) {
      return Integer.parseInt(focusItem.pathToAttribute.substring(focusItem.pathToAttribute.indexOf(ARRAY_OPEN_BRACKET) + 1,
                                                                  focusItem.pathToAttribute.indexOf(ARRAY_CLOSE_BRACKET)));
    }
  }

  private record FocusAttributeItem(String pathToAttribute, Point focusPoint, HashMap<String, Boolean> panelsState) {}
}
