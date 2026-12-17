// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor.metadata;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.listener.VariationColumnNameTracker;
import com.intellij.openapi.grid.editor.metadata.handler.AddColumnHandler;
import com.intellij.openapi.grid.editor.metadata.handler.DocumentChangedActionHandler;
import com.intellij.openapi.grid.editor.metadata.handler.RemoveColumnHandler;
import com.intellij.openapi.grid.editor.metadata.handler.RenameColumnHandler;
import com.intellij.openapi.grid.util.CsvMetadataUtil;
import com.intellij.openapi.grid.util.CsvUtils;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFileManager;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;

public class CsvMetadataService implements Disposable {

  private final Document document;
  private final BooleanSupplier isDataEditedFromUi;
  private final String filePath;
  private String[] oldHeaderColumns;
  private boolean isDisposed;

  private final Map<BiPredicate<Integer, Integer>, DocumentChangedActionHandler> actionHandlers = Map.of(
    (oldColsLength, newColsLength) -> Objects.equals(oldColsLength, newColsLength), new RenameColumnHandler(),
    (oldColsLength, newColsLength) -> newColsLength > oldColsLength, new AddColumnHandler(),
    (oldColsLength, newColsLength) -> newColsLength < oldColsLength, new RemoveColumnHandler()
  );

  public CsvMetadataService(Document document, String filePath, BooleanSupplier isDataEditedFromUi) {
    this.document = document;
    this.filePath = filePath;
    this.isDataEditedFromUi = isDataEditedFromUi;
  }

  public void initDocumentListener() {
    if (this.document != null) {
      this.oldHeaderColumns = CsvUtils.parseLine(CsvUtils.getHeaderLine(this.document));
      this.document.addDocumentListener(new DocumentChangedListener(), this);
    }
  }

  private void compareHeaders(String[] oldCols, String[] newCols) {
    if (oldCols == null) {
      oldCols = new String[0];
    }
    if (newCols == null || newCols.length == 0) {
      executeComponentDataClearing();
      return;
    }
    int oldColsLength = oldCols.length;
    int newColsLength = newCols.length;
    Optional<DocumentChangedActionHandler> handler = actionHandlers.entrySet().stream()
      .filter(t -> t.getKey().test(oldColsLength, newColsLength))
      .findFirst()
      .map(Map.Entry::getValue);
    if (handler.isPresent()) {
      handler.get().handle(oldCols, newCols, filePath);
    }
  }

  public void executeComponentDataClearing() {
    if (filePath != null) {
      CsvMetadataUtil.executeCsvMetadataWriterAction(
        (writer, path) -> writer.clearComponentData(filePath), filePath);
      Project project = ActiveProjectHolder.getActiveProject();
      Optional.ofNullable(VirtualFileManager.getInstance().findFileByNioPath(Path.of(filePath)))
          .ifPresent(file -> VariationColumnNameTracker.getInstance(project)
            .onFileCleared(file));
    }
  }

  public void executeFileRenaming(String newFilePath) {
    if (filePath != null) {
      CsvMetadataUtil.executeCsvMetadataWriterAction(
        (writer, path) -> writer.renameFileComponent(filePath, newFilePath), filePath);
      Project project = ActiveProjectHolder.getActiveProject();
      Optional.ofNullable(VirtualFileManager.getInstance().findFileByNioPath(Path.of(filePath)))
        .ifPresent(file -> VariationColumnNameTracker.getInstance(project)
          .onFileRenamed(file, newFilePath));
    }
  }

  @Override
  public void dispose() {
    isDisposed = true;
  }

  public boolean isDisposed() {
    return isDisposed;
  }

  private class DocumentChangedListener implements DocumentListener {

    private boolean headerWillBeAffected = false;

    @Override
    public void beforeDocumentChange(@NotNull DocumentEvent event) {
      collectChangedData(event);
    }

    @Override
    public void documentChanged(@NotNull DocumentEvent event) {
      if (!isDataEditedFromUi.getAsBoolean() && this.headerWillBeAffected) {
        Document doc = event.getDocument();
        String[] newColumns = CsvUtils.parseLine(CsvUtils.getHeaderLine(doc));
        compareHeaders(oldHeaderColumns, newColumns);
        oldHeaderColumns = newColumns;
      }
    }

    private void collectChangedData(@NotNull DocumentEvent event) {
      Document doc = event.getDocument();
      if (doc.getLineCount() == 0) {
        this.headerWillBeAffected = true;
        return;
      }
      int firstLineEndOffset = doc.getLineEndOffset(0);
      int changeStartOffset = event.getOffset();
      if (changeStartOffset <= firstLineEndOffset) {
        this.headerWillBeAffected = true;
        oldHeaderColumns = CsvUtils.parseLine(CsvUtils.getHeaderLine(doc));
      } else {
        this.headerWillBeAffected = false;
      }
    }
  }
}
