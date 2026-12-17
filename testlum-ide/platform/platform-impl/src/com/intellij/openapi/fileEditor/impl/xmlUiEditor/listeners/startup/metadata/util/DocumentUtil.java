// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.util;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.command.WriteCommandAction;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.vfs.VfsUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.IOException;

import static java.nio.charset.StandardCharsets.UTF_8;
import static javax.xml.xpath.XPathConstants.NODE;
import static javax.xml.xpath.XPathConstants.NODESET;

public class DocumentUtil {

  private static final XPath X_PATH = XPathFactory.newInstance().newXPath();

  public static void saveDocument(final VirtualFile file) {
    Document document = ReadAction.compute(() -> FileDocumentManager.getInstance().getDocument(file));
    if (document == null) {
      return;
    }
    ApplicationManager.getApplication().invokeLater(() -> {
      ApplicationManager.getApplication().runWriteAction(() -> {
        FileDocumentManager.getInstance().saveDocument(document);
      });
    });
  }

  public static org.w3c.dom.Document parseDomDocument(final VirtualFile virtualFile, final Document fileDocument) {
    if (virtualFile == null || fileDocument == null) {
      return null;
    }

    try {
      return DOMUtil.parseStringIntoDocument(fileDocument.getText());
    } catch (Exception e) {
      return null;
    }
  }

  public static void writeDocument(final org.w3c.dom.Document domDocument, final VirtualFile virtualFile) {
    if (domDocument == null || !virtualFile.isValid()) {
      return;
    }
    String domString = DOMUtil.formatDocumentAsString(domDocument, false);
    if (domString == null || domString.isBlank()) {
      return;
    }
    ApplicationManager.getApplication().invokeLater(() -> writeToPhysicalFile(domString, virtualFile));
  }

  public static NodeList findNodeListByXpathExpression(final org.w3c.dom.Document domDocument, final String xpathExpression) {
    try {
      return (NodeList) X_PATH.evaluate(xpathExpression, domDocument, NODESET);
    }
    catch (final XPathExpressionException e) {
      return new NodeList() {
        @Override
        public Node item(int index) {
          return null;
        }

        @Override
        public int getLength() {
          return 0;
        }
      };
    }
  }

  public static Node findNodeByXpathExpression(final Node parentNode, final String xpathExpression) {
    try {
      return (Node) X_PATH.evaluate(xpathExpression, parentNode, NODE);
    }
    catch (XPathExpressionException e) {
      return null;
    }
  }

  private static void writeToPhysicalFile(final String content, final VirtualFile virtualFile) {
    WriteCommandAction.runWriteCommandAction(null, () -> {
      try {
        virtualFile.setBinaryContent(content.getBytes(UTF_8));
        VfsUtil.markDirtyAndRefresh(true, false, false, virtualFile);
      }
      catch (IOException e) {
        e.printStackTrace();
      }
    });
  }
}
