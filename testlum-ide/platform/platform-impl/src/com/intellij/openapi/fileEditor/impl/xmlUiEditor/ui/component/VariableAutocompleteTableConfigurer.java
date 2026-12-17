package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.ui.table.JBTable;
import org.w3c.dom.Node;

import java.util.List;
import java.util.function.Function;

public class VariableAutocompleteTableConfigurer {

  public static void applyAutocompleteEditor(XmlPreviewFileEditor fileEditor,
                                             Function<Integer, Node> rowToNodeMapper,
                                             JBTable table,
                                             List<String> columnNames) {
    for (String columnName : columnNames) {
      int index = findColumnIndex(table, columnName);
      if (index != -1) {
        table.getColumnModel().getColumn(index)
          .setCellEditor(new VariableSuggestionTableCellEditor(columnName, fileEditor, rowToNodeMapper));
      }
    }
  }

  private static int findColumnIndex(JBTable table, String name) {
    for (int i = 0; i < table.getColumnCount(); i++) {
      if (table.getColumnName(i).equalsIgnoreCase(name)) {
        return i;
      }
    }
    return -1;
  }
}
