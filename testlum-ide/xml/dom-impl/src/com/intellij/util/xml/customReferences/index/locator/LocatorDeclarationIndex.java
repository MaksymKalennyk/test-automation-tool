// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.locator;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.indexing.*;
import com.intellij.util.io.DataExternalizer;
import com.intellij.util.io.EnumeratorStringDescriptor;
import com.intellij.util.io.KeyDescriptor;
import com.intellij.util.xml.customReferences.util.CustomIndexUtil;

import java.util.*;
import java.util.regex.Matcher;

public final class LocatorDeclarationIndex extends FileBasedIndexExtension<String, LocatorIndexEntry> {

  public static final ID<String, LocatorIndexEntry> NAME = ID.create("XmlCrossRef.locatorDeclarations");
  private static final String PAGES_DIR = "pages";
  private static final String COMPONENT_DIR = "component";

  public static String declKey(String dirType, String fileName, String locatorId) {
    return LocatorDeclarationIndexUtil.DECL_KEY_PREFIX + dirType + ":" + fileName + ":" + locatorId;
  }

  public static String includeKey(String pageFileName) {
    return LocatorDeclarationIndexUtil.INCLUDE_KEY_PREFIX + pageFileName;
  }

  @Override
  public ID<String, LocatorIndexEntry> getName() {
    return NAME;
  }

  /**
   * IMPORTANT: You have to update version number of any changes with index
   */
  @Override
  public int getVersion() {
    return 35;
  }

  @Override
  public FileBasedIndex.InputFilter getInputFilter() {
    return file -> file.getName().endsWith(FileUtils.XML_FILE_EXTENSION);
  }

  @Override
  public boolean dependsOnFileContent() {
    return true;
  }

  @Override
  public KeyDescriptor<String> getKeyDescriptor() {
    return EnumeratorStringDescriptor.INSTANCE;
  }

  @Override
  public DataExternalizer<LocatorIndexEntry> getValueExternalizer() {
    return LocatorIndexEntryExternalizer.INSTANCE;
  }

  @Override
  public DataIndexer<String, LocatorIndexEntry, FileContent> getIndexer() {
    return inputData -> {
      Map<String, LocatorIndexEntry> result = new HashMap<>();
      VirtualFile file = inputData.getFile();
      String path = file.getPath();
      String content = inputData.getContentAsText().toString();
      String fileNameWithoutExt = CustomIndexUtil.getFileNameWithoutExtension(file);
      boolean isPageFile = path.contains(CustomIndexUtil.PAGES_DIR);
      boolean isComponentFile = path.contains(CustomIndexUtil.COMPONENT_DIR);
      if (!isPageFile && !isComponentFile) {
        return result;
      }
      collectIndexFromFile(isPageFile, content, fileNameWithoutExt, result);
      if (isPageFile) {
        collectIndexFromIncludeFile(content, fileNameWithoutExt, result);
      }
      return result;
    };
  }

  private void collectIndexFromFile(final boolean isPageFile, final String content, final String fileNameNoExt,
                                    final Map<String, LocatorIndexEntry> result) {
    String dirType = isPageFile ? PAGES_DIR : COMPONENT_DIR;
    Matcher locatorMatcher = CustomIndexUtil.LOCATOR_PATTERN.matcher(content);
    while (locatorMatcher.find()) {
      String locatorId = locatorMatcher.group(1);
      String key = declKey(dirType, fileNameNoExt, locatorId);
      result.put(key, new LocatorIndexEntry(LocatorIndexEntry.Type.DECLARATION, locatorId, fileNameNoExt, null, dirType));
    }
  }

  private void collectIndexFromIncludeFile(final String content, final String fileNameNoExt,
                                           final Map<String, LocatorIndexEntry> result) {
    Matcher includeMatcher = CustomIndexUtil.INCLUDE_PATTERN.matcher(content);
    int idx = 0;
    while (includeMatcher.find()) {
      String componentFileName = includeMatcher.group(1);
      String componentName = componentFileName.endsWith(".xml")
                             ? componentFileName.substring(0, componentFileName.length() - 4)
                             : componentFileName;
      String key = includeKey(fileNameNoExt) + ":" + idx;
      result.put(key, new LocatorIndexEntry(LocatorIndexEntry.Type.INCLUDE, null, fileNameNoExt, componentName, PAGES_DIR));
      idx++;
    }
  }
}