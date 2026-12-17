// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.contextMenu.AddRowAfterHandler;
import com.intellij.openapi.grid.contextMenu.MenuDataHolder;
import com.intellij.openapi.grid.ui.ColumnContextData;
import com.intellij.openapi.project.Project;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.ArrayList;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.GeneralMetadataConstants.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv.CsvMetadataConstants.*;
import static com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv.CsvMetadataUtil.INDEX_ATTRIBUTE_EQUALITY;

@Service(Service.Level.PROJECT)
public final class CsvMetadataWriter {

  private final Project project;
  private final CsvMetadataHandler metadataHandler;

  public CsvMetadataWriter(Project project) {
    this.project = project;
    this.metadataHandler = ActiveProjectHolder.getActiveProject().getService(CsvMetadataHandler.class);
  }

  public void processColumnAddingWithGenerationData(String filePath,
                                                    MenuDataHolder menuDataHolder,
                                                    ColumnContextData columnContextData,
                                                    String generationType) {

    CsvMetadataUtil.getCsvDataNodeForPath(metadataHandler.getDomDocument(), filePath, true)
      .ifPresent(correctCsvDataNode -> {
        GenerationInfo info = CsvMetadataUtil
          .mapDataToGenerationInfo(filePath, menuDataHolder, columnContextData, generationType);
        addNewColumnMetadata(info, correctCsvDataNode);
        metadataHandler.writeDocument();
    });
  }

  private void addNewColumnMetadata(GenerationInfo generationInfo, Node csvDataNode) {
    boolean isIndexPresent = false;
    List<Node> columnNodes = CsvMetadataUtil.getColumnNodes(metadataHandler.getDomDocument(), generationInfo.filePath);
    if (!columnNodes.isEmpty()) {
      for (int i = 0; i < columnNodes.size(); i++) {
        Node columnNode = columnNodes.get(i);
        if (columnNodes instanceof Element elementNode &&
            INDEX_ATTRIBUTE_EQUALITY.test(elementNode, generationInfo.columnIndex + 1)) {
          updateColumnRecords(generationInfo, i, columnNode.getParentNode());
          isIndexPresent = true;
          break;
        }
      }

      if (!isIndexPresent) {
        processColumnIndexMovement(generationInfo.filePath, generationInfo.columnIndex + 1, 1);
        createNewColumnNode(generationInfo, csvDataNode);
      }
    } else {
      createNewColumnNode(generationInfo, csvDataNode);
    }
  }

  private void createNewColumnNode(GenerationInfo generationInfo, Node csvDataNode) {
    int newNodeIndex = generationInfo.columnIndex + 1;
    Node dataNode = XMLUtil.findNodeByName(CSV_METADATA_DATA_NODE_NAME, csvDataNode, false);
    CsvMetadataUtil.createNewColumnRecord(metadataHandler.getDomDocument(), generationInfo.withColumnIndex(newNodeIndex), dataNode);
  }

  public void processColumnAdding(String filePath, int columnIdx, String nextColumnName, boolean documentUpdate) {
    CsvMetadataUtil.getCsvDataNodeForPath(metadataHandler.getDomDocument(), filePath, false)
      .ifPresent(correctCsvDataNode -> {
        int shiftIndex = documentUpdate ? columnIdx : columnIdx + 1;
        processColumnIndexMovement(filePath, shiftIndex, 1);
        if (nextColumnName != null) {
          processColumnNameChanging(filePath, columnIdx + 1, nextColumnName);
        }
      });
    metadataHandler.writeDocument();
  }

  private void updateColumnRecords(GenerationInfo generationInfo, int shiftStartIndex, Node dataNode) {
    CsvMetadataUtil.createNewColumnRecord(metadataHandler.getDomDocument(), generationInfo, dataNode, shiftStartIndex);
    processColumnIndexMovement(generationInfo.filePath, generationInfo.columnIndex, 1);
  }

  private void processColumnIndexMovement(String filePath, int shiftStartIndex, int offset) {
    CsvMetadataUtil.getColumnNodes(metadataHandler.getDomDocument(), filePath)
      .stream()
      .map(Element.class::cast)
      .forEach(node -> {
        Node indexAttr = node.getAttributeNode(CSV_DATA_COLUMN_INDEX);
        try {
          int indexAttrValue = Integer.parseInt(indexAttr.getTextContent());
          if (indexAttrValue >= shiftStartIndex) {
            indexAttr.setTextContent(String.valueOf(indexAttrValue + offset));
          }
        }
        catch (NumberFormatException e) {
          System.err.printf("Invalid index attribute: '%s%n", indexAttr.getTextContent());
        }
      });
  }

  public void processColumnRemoving(String filePath, int columnIdx) {
    CsvMetadataUtil.getColumnNodes(metadataHandler.getDomDocument(), filePath)
      .stream()
      .map(Element.class::cast)
      .filter(node -> INDEX_ATTRIBUTE_EQUALITY.test(node, columnIdx))
      .findFirst()
      .ifPresent(node -> {
        Node componentNode = node.getParentNode().getParentNode();
        XMLUtil.removeNodeFromParent(node);
        if (componentNode.getChildNodes().getLength() == 0) {
          XMLUtil.removeNodeFromParent(componentNode);
        }
    });

    CsvMetadataUtil.getCsvDataNodeForPath(metadataHandler.getDomDocument(), filePath, false)
      .ifPresent(node -> processColumnIndexMovement(filePath, columnIdx, -1));

    metadataHandler.writeDocument();
  }

  public void processColumnNameChanging(String filePath, int columnIdx, String newName) {
    CsvMetadataUtil.getColumnNodes(metadataHandler.getDomDocument(), filePath)
      .stream()
      .map(Element.class::cast)
      .filter(node -> INDEX_ATTRIBUTE_EQUALITY.test(node, columnIdx))
      .findFirst()
      .ifPresent(node -> node.setAttribute(CSV_DATA_COLUMN_NAME, newName));
    metadataHandler.writeDocument();
  }

  public List<AddRowAfterHandler.ColumnGenerationType> fetchTableColumnsGenerationTypeData(String filePath) {
    List<AddRowAfterHandler.ColumnGenerationType> generationTypes = new ArrayList<>();
    CsvMetadataUtil.getColumnNodes(metadataHandler.getDomDocument(), filePath)
      .forEach(node -> CsvMetadataUtil.extractGenerationRecord((Element)node, generationTypes));
    return generationTypes;
  }

  public void clearComponentData(String filePath) {
    CsvMetadataUtil.clearComponentDataForFile(filePath, metadataHandler.getDomDocument());
    metadataHandler.writeDocument();
  }

  public void renameFileComponent(String filePath, String newFilePath) {
    CsvMetadataUtil.renameComponentDataForFile(filePath, newFilePath, metadataHandler.getDomDocument());
    metadataHandler.writeDocument();
  }

  public record GenerationInfo(String filePath, int columnIndex, String columnName, String columnType,
                                ColumnContextData columnContextData) {

    public GenerationInfo withColumnIndex(int newColumnIndex) {
      return new GenerationInfo(
        this.filePath,
        newColumnIndex,
        this.columnName,
        this.columnType,
        this.columnContextData
      );
    }

  }
}
