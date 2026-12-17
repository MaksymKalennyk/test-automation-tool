// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class FileSubscriber {

  private static final FileSubscriber INSTANCE = new FileSubscriber();

  private final Map<Path, List<Consumer<Path>>> listenersByFile = new ConcurrentHashMap<>();
  private final Set<Path> subscribedPaths = ConcurrentHashMap.newKeySet();
  private final Map<Document, List<DocumentListener>> documentListenerMap = new ConcurrentHashMap<>();

  private FileSubscriber() {
  }

  public static FileSubscriber getInstance() {
    return INSTANCE;
  }

  public synchronized void subscribe(Path filePath, Consumer<Path> listener) {
    listenersByFile.computeIfAbsent(filePath, k -> {
      subscribeToFileChanges(k);
      return new ArrayList<>();
    }).add(listener);
  }

  private void subscribeToFileChanges(Path filePath) {
    if (subscribedPaths.contains(filePath)) return;
    subscribedPaths.add(filePath);

    Document document = FileUtils.getDocumentFromPath(filePath);
    if (document != null) {
      List<DocumentListener> oldDocumentListeners = documentListenerMap.get(document);
      if(oldDocumentListeners != null) {
        oldDocumentListeners.stream().filter(Objects::nonNull).forEach(document::removeDocumentListener);
      }
      DocumentListener listener = new DocumentListener() {
        private boolean isSaving = false;
        @Override
        public void documentChanged(@NotNull DocumentEvent event) {
          if (isSaving) return;
          ApplicationManager.getApplication().invokeLater(() -> {
            try {
              isSaving = true;
              ApplicationManager.getApplication().runWriteAction(() -> {
                FileDocumentManager.getInstance().saveDocument(document);
              });
              notifyListeners(filePath);
            }
            finally {
              isSaving = false;
            }
          });
        }
      };
      document.addDocumentListener(listener);
      if(documentListenerMap.get(document) == null){
        documentListenerMap.put(document, new ArrayList<>());
      }
      documentListenerMap.get(document).add(listener);
    }
  }

  private void notifyListeners(Path filePath) {
    List<Consumer<Path>> listeners = listenersByFile.get(filePath);
    if (listeners != null) {
      for (Consumer<Path> listener : listeners) {
        listener.accept(filePath);
      }
    }
  }

  public synchronized void unsubscribe(Path filePath, Consumer<Path> listener) {
    List<Consumer<Path>> listeners = listenersByFile.get(filePath);
    if (listeners != null) {
      listeners.remove(listener);
      if (listeners.isEmpty()) {
        unsubscribeFromFileChanges(filePath);
        listenersByFile.remove(filePath);
      }
    }
  }

  private void unsubscribeFromFileChanges(Path filePath) {
    subscribedPaths.remove(filePath);
  }

  public void clearFileListeners(){
    documentListenerMap.forEach((document, listeners) -> {
      listeners.forEach(document::removeDocumentListener);
    });
    listenersByFile.clear();
    subscribedPaths.clear();
    documentListenerMap.clear();
  }
}
