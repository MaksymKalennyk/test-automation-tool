// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.fileEditor.impl.shared.linkTracker.LinkTracker;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.psi.PsiDocumentManager;
import org.jetbrains.annotations.NotNull;
import com.intellij.openapi.editor.Document;

public final class DocumentWriteService {
  private final Project project;
  private final VirtualFile file;

  public DocumentWriteService(@NotNull Project project, @NotNull VirtualFile file) {
    this.project = project;
    this.file = file;
  }

  public void writeDom(org.w3c.dom.Document xmlDocument, Document treeDocument) {
    if (xmlDocument == null || !file.isValid() || treeDocument == null) {
      return;
    }
    String prettyXml = DOMUtil.getFormatterDocumentContent(xmlDocument);
    if (prettyXml == null) {
      return;
    }
    if (ApplicationManager.getApplication().isDispatchThread()) {
      writeToDocumentOrFile(prettyXml, treeDocument);
    } else {
      ApplicationManager.getApplication().invokeLater(() -> {
        writeToDocumentOrFile(prettyXml, treeDocument);
      });
    }
  }

  private void writeToDocumentOrFile(String prettyXml, Document treeDocument) {
    if (project.isDisposed()) {
      FileUtils.writeToPhysicalFile(prettyXml, file);
    } else {
      writeToDocument(prettyXml, treeDocument);
    }
  }

  private void writeToDocument(String content, Document document) {
    WriteCommandAction.runWriteCommandAction(project, () -> {
      if (content == null) {
        return;
      }
      String normalizedContent = content.replaceAll("\r\n", "\n");
      if (normalizedContent.contentEquals(document.getText())) {
        return;
      }
      document.setText(normalizedContent);
      PsiDocumentManager.getInstance(project).commitDocument(document);
    });
    LinkTracker.getInstance(project).reconcileAfterReparse(file);
  }
}

