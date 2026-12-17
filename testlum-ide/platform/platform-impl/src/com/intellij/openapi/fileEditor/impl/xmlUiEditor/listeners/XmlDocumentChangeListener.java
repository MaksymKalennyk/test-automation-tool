// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

public class XmlDocumentChangeListener {

  private final VirtualFile xmlFile;
  private final Runnable onFileChanged;
  private final Disposable disposable;

  public XmlDocumentChangeListener(VirtualFile xmlFile, Runnable onFileChanged, Disposable disposable) {
    this.xmlFile = xmlFile;
    this.onFileChanged = onFileChanged;
    this.disposable = disposable;
  }

  public void startListening() {
    Document document = FileDocumentManager.getInstance().getDocument(xmlFile);
    if (document != null) {
      document.addDocumentListener(new DocumentListener() {
        @Override
        public void documentChanged(@NotNull DocumentEvent event) {
          onFileChanged.run();
        }
      }, disposable);
    }
  }
}
