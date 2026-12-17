// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util.multipartFile;

import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiFile;
import com.intellij.psi.xml.XmlFile;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class MultipartFileXmlUtil {

  private static final String MULTIPART_TAG = TestlumNodeNamesBundle.message("node.multipart");
  private static final String FILE_TAG = TestlumNodeNamesBundle.message("node.file");
  private static final String FILE_NAME_ATTR = TestlumAttributeNamesBundle.message("attribute.fileName");

  /**
   * For each given file, find its owning scenario.xml and collect every <file/> tag whose
   * fileName matches that file's name.
   */
  public static List<XmlTag> collectFileTagUsages(final List<PsiFile> files) {
    List<XmlTag> result = new ArrayList<>();
    for (PsiFile file : files) {
      PsiFile scenarioXml = MultipartFileReferenceUtil.findScenarioXmlUpwards(file);
      if (!(scenarioXml instanceof XmlFile xmlFile)) {
        continue;
      }
      result.addAll(findFileTagsByName(xmlFile, file.getName()));
    }
    return result;
  }

  /**
   * All <file/> tags (under <multipart/>) in the given scenario whose fileName equals the name.
   */
  public static List<XmlTag> findFileTagsByName(final XmlFile scenarioXml, final String fileName) {
    List<XmlTag> matchedTags = new ArrayList<>();
    XmlTag root = scenarioXml.getRootTag();
    if (root == null) {
      return matchedTags;
    }
    collectRecursively(root, fileName, matchedTags);
    return matchedTags;
  }

  private static void collectRecursively(final XmlTag tag, final String fileName, final List<XmlTag> out) {
    if (checkFileNameAttr(tag, fileName)) {
      out.add(tag);
    }
    for (XmlTag child : tag.getSubTags()) {
      collectRecursively(child, fileName, out);
    }
  }

  private static boolean checkFileNameAttr(final XmlTag tag, final String fileName) {
    return FILE_TAG.equals(tag.getName()) && tag.getParentTag() != null
           && MULTIPART_TAG.equals(tag.getParentTag().getName())
           && fileName.equals(tag.getAttributeValue(FILE_NAME_ATTR));
  }

  /**
   * Remove the matching <file/> tags from XML. If a <multipart/> becomes empty after
   * removing its <file/> children, the empty <multipart/> is removed too.
   */
  public static void removeFileTags(final boolean removeXmlTags, final List<XmlTag> fileTagsToDelete) {
    if (!removeXmlTags || fileTagsToDelete.isEmpty()) {
      return;
    }
    Set<XmlTag> multiPartTags = new LinkedHashSet<>();
    for (XmlTag fileTag : fileTagsToDelete) {
      if (!fileTag.isValid()) {
        continue;
      }
      XmlTag multipart = fileTag.getParentTag();
      if (multipart != null) {
        multiPartTags.add(multipart);
      }
      fileTag.delete();
    }
    for (XmlTag multipart : multiPartTags) {
      if (multipart.isValid() && multipart.getSubTags().length == 0) {
        multipart.delete();
      }
    }
  }
}
