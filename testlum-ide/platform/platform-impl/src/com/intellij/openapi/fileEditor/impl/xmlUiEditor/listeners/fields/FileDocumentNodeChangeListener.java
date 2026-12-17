// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.fields;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.text.TextEditorComponent;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.TagUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.AttributesPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.text.Strings;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.util.Alarm;
import com.intellij.util.messages.MessageBusConnection;
import org.w3c.dom.Node;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public class FileDocumentNodeChangeListener implements DocumentListener {
  private final VirtualFile file;
  private final FileEditor editor;
  private final DefaultMutableTreeNode uiTreeNode;
  private final Node node;
  private final Consumer<String> consumer;
  private final Alarm pooledAlarm;
  private final long timeoutMs;

  public FileDocumentNodeChangeListener(VirtualFile file,
                                        FileEditor editor,
                                        DefaultMutableTreeNode uiTreeNode,
                                        Node node,
                                        Consumer<String> consumer,
                                        Alarm pooledAlarm,
                                        long timeoutMs) {
    this.file = file;
    this.editor = editor;
    this.uiTreeNode = uiTreeNode;
    this.node = node;
    this.consumer = consumer;
    this.pooledAlarm = pooledAlarm;
    this.timeoutMs = timeoutMs;
  }

  @Override
  public void documentChanged(DocumentEvent event) {
    consumer.accept(event.getDocument().getText());
    ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument());
    pooledAlarm.cancelAllRequests();
    pooledAlarm.addRequest(() -> ScenarioXmlValidator.getInstance().validate(node.getOwnerDocument()), timeoutMs);
  }

}
