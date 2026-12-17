// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.index;

import com.intellij.ide.highlighter.XmlFileType;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.indexing.*;
import com.intellij.util.io.DataExternalizer;
import com.intellij.util.io.EnumeratorStringDescriptor;
import com.intellij.util.io.KeyDescriptor;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.core.XmlDeclarationDescriptor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class XmlDeclarationIndex extends FileBasedIndexExtension<String, DeclarationInfo> {

  public static final ID<String, DeclarationInfo> NAME = ID.create("XmlCrossRef.declarations");

  public static String compositeKeyWithTag(String typeId, String tagName, String identifier) {
    return typeId + ":" + tagName + ":" + identifier;
  }

  @Override
  public ID<String, DeclarationInfo> getName() {
    return NAME;
  }

  @Override
  public int getVersion() {
    return 23;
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
  public DataExternalizer<DeclarationInfo> getValueExternalizer() {
    return DeclarationInfoExternalizer.INSTANCE;
  }

  @Override
  public DataIndexer<String, DeclarationInfo, FileContent> getIndexer() {
    return inputData -> {
      Map<String, DeclarationInfo> result = new HashMap<>();
      VirtualFile virtualFile = inputData.getFile();
      for (XmlCrossReferenceType type : XmlCrossReferenceType.allTypes()) {
        if (!matchesDeclarationPath(virtualFile, type)) {
          continue;
        }
        String content = inputData.getContentAsText().toString();
        XmlDeclarationDescriptor descriptor = type.getDeclarationDescriptor();
        String attrName = descriptor.getIdentifierAttribute();
        for (String tagName : descriptor.getTagNames()) {
          extractDeclarationsFromIndex(type, tagName, attrName, content, result);
        }
      }
      return result;
    };
  }

  private void extractDeclarationsFromIndex(final XmlCrossReferenceType type, final String tagName, final String attrName,
                                            final String content, final Map<String, DeclarationInfo> result) {
    Pattern pattern = Pattern.compile("<" + Pattern.quote(tagName) + "\\s[^>]*"
                                      + Pattern.quote(attrName) + "=\"([^\"]+)\"[^>]*/?>", Pattern.DOTALL);
    Matcher matcher = pattern.matcher(content);
    while (matcher.find()) {
      String identifier = matcher.group(1);
      String key = compositeKeyWithTag(type.getTypeId(), tagName, identifier);
      result.put(key, new DeclarationInfo(
        type.getTypeId(), identifier, tagName, attrName
      ));
    }
  }

  private static boolean matchesDeclarationPath(final VirtualFile file, final XmlCrossReferenceType type) {
    String path = file.getPath();
    return path.contains(type.getDeclarationDescriptor().getDirectoryPath()) && file.getName().endsWith(".xml");
  }
}
