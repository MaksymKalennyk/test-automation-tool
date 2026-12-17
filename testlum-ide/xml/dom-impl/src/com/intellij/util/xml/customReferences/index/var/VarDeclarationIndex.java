// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index.var;

import com.intellij.ide.highlighter.XmlFileType;
import com.intellij.openapi.fileEditor.impl.shared.constants.FolderName;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.indexing.*;
import com.intellij.util.io.DataExternalizer;
import com.intellij.util.io.EnumeratorStringDescriptor;
import com.intellij.util.io.KeyDescriptor;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VarDeclarationIndex extends FileBasedIndexExtension<String, VarDeclarationInfo> {

  public static final ID<String, VarDeclarationInfo> NAME = ID.create("Var.declarations");

  /**
   * Matches a <var name="identifier"/> declaration tag
   */
  private static final Pattern VAR_PATTERN =
    Pattern.compile("<(?:var|ai)\\b[^>]*?\\bname=\"([^\"]+)\"", Pattern.DOTALL);;

  @Override
  public ID<String, VarDeclarationInfo> getName() {
    return NAME;
  }

  @Override
  public int getVersion() {
    return 4;
  }

  @Override
  public FileBasedIndex.InputFilter getInputFilter() {
    return new DefaultFileTypeSpecificInputFilter(XmlFileType.INSTANCE);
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
  public DataExternalizer<VarDeclarationInfo> getValueExternalizer() {
    return VarDeclarationInfoExternalizer.INSTANCE;
  }

  @Override
  public DataIndexer<String, VarDeclarationInfo, FileContent> getIndexer() {
    return inputData -> {
      VirtualFile virtualFile = inputData.getFile();
      if (!matchesScenarioPath(virtualFile)) {
        return Collections.emptyMap();
      }
      Map<String, VarDeclarationInfo> result = new HashMap<>();
      String content = inputData.getContentAsText().toString();
      Matcher matcher = VAR_PATTERN.matcher(content);
      while (matcher.find()) {
        String identifier = matcher.group(1);
        result.put(identifier, new VarDeclarationInfo(identifier));
      }
      return result;
    };
  }

  private static boolean matchesScenarioPath(final VirtualFile file) {
    return file.getPath().contains(getScenariosRootFolder())
           && file.getName().endsWith(FileUtils.XML_FILE_EXTENSION);
  }

  private static String getScenariosRootFolder() {
    String resourcePath = ActiveProjectHolder.getResourcePath();
    String scenariosFolder = FolderName.getRelativeScenariosFolderPath();
    return resourcePath != null ? resourcePath + scenariosFolder : scenariosFolder;
  }
}