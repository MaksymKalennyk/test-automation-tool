// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.env;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.ui.DocumentAdapter;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.util.List;
import java.util.Optional;

public final class EnvThreadsFieldDocumentListener extends DocumentAdapter {

  private static final String ENV_NODE_NAME = TestlumConfigurationTagNamesBundle.message("global.config.env");
  private static final String FOLDER_ATTR_NAME = TestlumConfigurationTagNamesBundle.message("global.config.env.folder");
  private static final String THREAD_ATTR_NAME = TestlumConfigurationTagNamesBundle.message("global.config.env.threads");

  private final JTextComponent threadsField;
  private final Node threadsNode;
  private final Node envNode;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;

  public EnvThreadsFieldDocumentListener(final JTextComponent threadsField, final Node threadsNode,
                                         final Node envNode, final DynamicRowContext rowContext) {
    this.threadsField = threadsField;
    this.threadsNode = threadsNode;
    this.envNode = envNode;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
  }

  @Override
  protected void textChanged(@NotNull DocumentEvent e) {
    String text = threadsField.getText();
    // Related to ticket [TBE-2957]
    String folderName = envNode.getAttributes().getNamedItem(FOLDER_ATTR_NAME).getTextContent();
    Node currentEnvNode = findLiveEnvNode(folderName).orElse(envNode);
    Node currentThreadsNode = currentEnvNode.getAttributes().getNamedItem(THREAD_ATTR_NAME);
    if (currentThreadsNode == null && StringUtils.isNotBlank(text)) {
      addThreadsAttribute(text, currentEnvNode);
    } else if (currentThreadsNode != null) {
      currentThreadsNode.setTextContent(text);
    }
    if (threadsNode != null) {
      threadsNode.setTextContent(text);
    }
    // Related to ticket [TBE-2957]
    fileHelper.saveConfigDocument();
  }

  private  Optional<Node> findLiveEnvNode(final String folderName) {
    Document liveDocument = parsingService.getDom();
    if (liveDocument == null || liveDocument.getDocumentElement() == null) {
      return Optional.empty();
    }
    List<Node> envNodes = XMLUtil.findNodesByName(ENV_NODE_NAME, liveDocument.getDocumentElement(), true);
    return envNodes
      .stream()
      .filter(node -> {
        Node folderNameNode = node.getAttributes().getNamedItem(FOLDER_ATTR_NAME);
        return folderNameNode != null && folderNameNode.getTextContent().equals(folderName);
      }).findFirst();
  }

  private void addThreadsAttribute(final String text, final Node currentEnvNode) {
    Document liveDocument = parsingService.getDom();
    if (liveDocument == null) {
      System.err.println("Threads node cannot be created because dom is null");
      return;
    }
    Attr newAttr = liveDocument.createAttribute(THREAD_ATTR_NAME);
    newAttr.setTextContent(text);
    ((Element)currentEnvNode).setAttributeNode(newAttr);
  }
}
