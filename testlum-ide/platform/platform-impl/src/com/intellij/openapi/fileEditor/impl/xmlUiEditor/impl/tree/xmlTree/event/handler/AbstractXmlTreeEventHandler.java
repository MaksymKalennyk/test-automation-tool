// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.handler;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.command.CommandProcessor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.bodyManager.BodyNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.fileManager.expectedManager.ExpectedNodeValueManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.event.XmlPreviewTreeEvent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.treeNodeSuccessExecution.XmlTreeNodeSuccessStateHolder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

public abstract class AbstractXmlTreeEventHandler implements XmlTreeEventHandler {

  @Override
  public void processXmlTreeEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor) {
    Document document = fileEditor.getDOMDocument();
    Element rootXmlNode = document.getDocumentElement();
    resetNodeNumeration(rootXmlNode, fileEditor);
    processEvent(event, fileEditor);
    ExpectedNodeValueManager.getInstance().updateNodesValues(rootXmlNode);
    BodyNodeValueManager.getInstance().updateNodesValues(rootXmlNode);
    ApplicationManager.getApplication().invokeLater(() -> commitToDocument(fileEditor));
    validateDomDocument(document);
  }

  public abstract void processEvent(XmlPreviewTreeEvent event, XmlPreviewFileEditor fileEditor);

  private void resetNodeNumeration(Element rootXmlNode, XmlPreviewFileEditor fileEditor) {
    NodeNumerator.numerateNodes(rootXmlNode, fileEditor);
    XmlTreeNodeSuccessStateHolder.getSuccessfulStepNumbersState().clear();
  }

  private void validateDomDocument(Document document) {
    ScenarioXmlValidator.getInstance().reset(document, false);
    ScenarioXmlValidator.getInstance().validate(document);
  }
}
