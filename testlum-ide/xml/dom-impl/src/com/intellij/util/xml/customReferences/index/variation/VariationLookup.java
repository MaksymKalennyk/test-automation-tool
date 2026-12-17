// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.variation;

import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.util.xml.customReferences.index.variation.model.VariationColumn;
import com.intellij.util.xml.customReferences.util.var.VarScopeResolver;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Resolves <variations>file.csv</variations> datasets and their column declarations
 */
public final class VariationLookup {

  private static final String SETTINGS_TAG = TestlumNodeNamesBundle.message("node.settings");
  private static final String VARIATIONS_TAG = TestlumNodeNamesBundle.message("node.settings.variations");
  private static final String VARIATIONS_ATTR = TestlumAttributeNamesBundle.message("attribute.variations");


  private VariationLookup() {}

  /**
   * Retrieves all dataset names declared in the XML file
   */
  public static Set<String> getAllDeclaredDatasetNames(final XmlFile scenario) {
    XmlTag root = scenario.getRootTag();
    if (root == null) {
      return Set.of();
    }
    Set<String> datasetNames = new LinkedHashSet<>();
    String datasetFromSettings = getDeclaredDatasetNameFromSettings(scenario);
    if (datasetFromSettings != null) {
      datasetNames.add(datasetFromSettings);
    }
    collectDatasetNameFromAttributes(root, datasetNames);
    return datasetNames;
  }

  /**
   * Finds a column named *identifier* in the variation dataset
   */
  public static VariationColumn findColumn(final String datasetFileName, final String identifier) {
    VirtualFile csvFile = findVariationFile(datasetFileName);
    if (csvFile == null) {
      return null;
    }
    String header = readHeaderLine(csvFile);
    if (header == null) {
      return null;
    }
    int offset = 0;
    for (String rawToken : header.split(",", -1)) {
      String col = rawToken.trim();
      int tokenOffset = offset + rawToken.indexOf(col);
      if (col.equals(identifier)) {
        return new VariationColumn(csvFile, col, tokenOffset, col.length());
      }
      offset += rawToken.length() + 1;
    }
    return null;
  }

  /**
   * Returns all column names declared by the dataset
   */
  public static List<String> getAllColumnNames(final String datasetFileName) {
    VirtualFile csvFile = findVariationFile(datasetFileName);
    if (csvFile == null) {
      return List.of();
    }
    String headerLine = readHeaderLine(csvFile);
    if (headerLine == null) {
      return List.of();
    }
    List<String> columnNames = new ArrayList<>();
    for (String rawToken : headerLine.split(",", -1)) {
      String col = rawToken.trim();
      if (!col.isEmpty()) {
        columnNames.add(col);
      }
    }
    return columnNames;
  }

  /**
   * Reads the <variations/> dataset name declared in the given scenario, if any.
   */
  private static String getDeclaredDatasetNameFromSettings(final XmlFile scenario) {
    XmlTag root = scenario.getRootTag();
    if (root == null) {
      return null;
    }
    for (XmlTag settings : VarScopeResolver.findTagsByName(root, SETTINGS_TAG)) {
      XmlTag variations = settings.findFirstSubTag(VARIATIONS_TAG);
      if (variations != null) {
        String value = variations.getValue().getTrimmedText();
        if (!value.isBlank()) {
          return value;
        }
      }
    }
    return null;
  }


  private static void collectDatasetNameFromAttributes(final XmlTag tag, final Set<String> out) {
    String rawValue = tag.getAttributeValue(VARIATIONS_ATTR);
    if (rawValue != null && !rawValue.isBlank()) {
      for (String token : rawValue.split(",")) {
        String name = token.trim();
        if (!name.isEmpty()) {
          out.add(name);
        }
      }
    }
    for (XmlTag child : tag.getSubTags()) {
      collectDatasetNameFromAttributes(child, out);
    }
  }

  /**
   * Locates a variation CSV by the exact file name under /data/variations
   */
  private static VirtualFile findVariationFile(final String datasetFileName) {
    if (datasetFileName == null || datasetFileName.isBlank()) {
      return null;
    }
    String resourcePath = ActiveProjectHolder.getResourcePath();
    if (resourcePath == null) {
      return null;
    }
    VirtualFile root = VirtualFileManager.getInstance()
      .findFileByNioPath(Path.of(resourcePath, FolderName.DATA_FOLDER_NAME, FolderName.VARIATIONS_FOLDER_NAME));
    if (root == null || !root.isDirectory()) {
      return null;
    }
    return findVariationFileByName(root, datasetFileName.trim());
  }

  private static VirtualFile findVariationFileByName(final VirtualFile dir, final String name) {
    for (VirtualFile child : dir.getChildren()) {
      if (child.isDirectory()) {
        VirtualFile found = findVariationFileByName(child, name);
        if (found != null) {
          return found;
        }
      } else if (name.equals(child.getName())) {
        return child;
      }
    }
    return null;
  }

  /**
   * Reads the first line of the CSV via PSI/Document
   */
  private static String readHeaderLine(final VirtualFile csv) {
    Document document = FileDocumentManager.getInstance().getDocument(csv);
    if (document == null) {
      return null;
    }
    if (document.getLineCount() == 0) {
      return null;
    }
    int end = document.getLineEndOffset(0);
    int start = document.getLineStartOffset(0);
    return document.getText(new TextRange(start, end));
  }
}