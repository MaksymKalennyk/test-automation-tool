// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.util.xml.customReferences.util;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTrackerPsiUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceService;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.psi.xml.XmlAttribute;
import com.intellij.psi.xml.XmlAttributeValue;
import com.intellij.psi.xml.XmlTag;
import com.intellij.testlum.impl.TestlumAttributeNamesBundle;
import com.intellij.util.xml.customReferences.core.XmlCrossReferenceType;
import com.intellij.util.xml.customReferences.index.XmlDeclarationIndexUtil;
import com.intellij.util.xml.customReferences.index.locator.LocatorIndexLookup;
import com.intellij.util.xml.customReferences.service.CrossReferenceSearchScope;
import org.w3c.dom.Node;

import java.nio.file.Path;

public final class CrossReferencePsiUtil {

  public static PsiElement resolveDeclaration(final CrossReferenceType typeId, final String identifier, final Project project) {
    if (identifier == null) {
      return null;
    }
    if (CrossReferenceType.LOCATOR == typeId) {
      return LocatorIndexLookup.resolveCompoundLocator(project, identifier);
    }
    XmlCrossReferenceType type = findType(typeId);
    if (type == null) {
      return null;
    }
    return XmlDeclarationIndexUtil.findDeclaration(project, type, identifier);
  }

  public static PsiElement resolveDeclaration(final CrossReferenceType typeId, final String identifier,
                                              final String scenarioTagName, final Project project) {
    if (CrossReferenceType.LOCATOR == typeId) {
      return LocatorIndexLookup.resolveCompoundLocator(project, identifier);
    }
    XmlCrossReferenceType type = findType(typeId);
    if (type == null) {
      return null;
    }
    XmlAttributeValue direct = XmlDeclarationIndexUtil.findDeclaration(project, type, scenarioTagName, identifier);
    if (direct != null) {
      return direct;
    }
    String configXmlName = CrossReferenceXmlUtil.getConfigXmlName(scenarioTagName);
    if (configXmlName != null) {
      return XmlDeclarationIndexUtil.findDeclaration(project, type, configXmlName, identifier);
    }
    return XmlDeclarationIndexUtil.findDeclaration(project, type, identifier);
  }

  public static XmlCrossReferenceType findType(final CrossReferenceType typeId) {
    for (XmlCrossReferenceType type : XmlCrossReferenceType.allTypes()) {
      if (type.getTypeId().equals(typeId.getTypeId())) {
        return type;
      }
    }
    return null;
  }

  public static PsiElement resolveDeclarationByConfigTag(final CrossReferenceType typeId, final String configXmlName,
                                                         final String identifier, final Project project) {
    if (CrossReferenceType.LOCATOR.equals(typeId)) {
      return LocatorIndexLookup.resolveCompoundLocator(project, identifier);
    }
    XmlCrossReferenceType type = findType(typeId);
    if (type == null) {
      return null;
    }
    return XmlDeclarationIndexUtil.findDeclaration(project, type, configXmlName, identifier);
  }

  public static XmlAttributeValue resolveDeclarationByNode(final CrossReferenceType typeId, final Node domNode,
                                                           final VirtualFile file, final Project project) {
    return ReadAction.compute(() -> {
      XmlTag psiTag = LinkTrackerPsiUtil.findPsiTagForDomNode(file, domNode, project);
      if (psiTag == null) {
        return null;
      }
      String attrName = typeId == CrossReferenceType.LOCATOR
                        ? TestlumAttributeNamesBundle.message("locatorId.attribute")
                        : TestlumAttributeNamesBundle.message("attribute.alias");
      XmlAttribute attr = psiTag.getAttribute(attrName);
      if (attr == null) {
        return null;
      }
      String currentValue = attr.getValue();
      if (currentValue == null || currentValue.isEmpty()) {
        return null;
      }
      return attr.getValueElement();
    });
  }

  public static GlobalSearchScope getUsageScope(final CrossReferenceType typeId, final Project project) {
    return switch (typeId) {
      case INTEGRATION -> CrossReferenceSearchScope.integrationUsagesScope(project);
      case LOCATOR -> CrossReferenceSearchScope.locatorUsagesScope(project);
      default -> GlobalSearchScope.projectScope(project);
    };
  }

  public static CrossReferenceService.UsageInfo toUsageInfo(final PsiElement element, final String relativeTo, final Project project) {
    PsiFile psiFile = element.getContainingFile();
    if (psiFile == null || psiFile.getVirtualFile() == null) {
      return null;
    }
    VirtualFile virtualFile = psiFile.getVirtualFile();
    Path fullPath = virtualFile.toNioPath();
    String displayPath = CrossReferenceFileUtil.computeDisplayPath(virtualFile, relativeTo);
    Document document = PsiDocumentManager.getInstance(project).getDocument(psiFile);
    int line = 0;
    String lineText = "";
    if (document != null) {
      line = document.getLineNumber(element.getTextOffset()) + 1;
      int lineStart = document.getLineStartOffset(line - 1);
      int lineEnd = document.getLineEndOffset(line - 1);
      lineText = document.getText(new TextRange(lineStart, lineEnd)).trim();
    }
    return new CrossReferenceService.UsageInfo(fullPath, displayPath, line, lineText);
  }

}
