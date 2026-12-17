// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.editor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.XmlPreviewStartBuildListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.CsvParsingErrorPanel;
import com.intellij.openapi.grid.editor.listener.CsvFileChangeListener;
import com.intellij.openapi.grid.editor.mainPanel.CustomJBTableCreator;
import com.intellij.openapi.grid.editor.mainPanel.MainCsvEditorPanel;
import com.intellij.openapi.grid.editor.metadata.CsvMetadataService;
import com.intellij.openapi.grid.parser.CsvFileReader;
import com.intellij.openapi.grid.parser.CsvFileWriter;
import com.intellij.openapi.grid.entity.CsvCell;
import com.intellij.openapi.grid.entity.CsvTable;
import com.intellij.openapi.grid.state.CsvColumnsStateService;
import com.intellij.openapi.grid.ui.CustomJBTable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.UserDataHolderBase;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.JBFont;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class CsvPreviewFileEditor extends UserDataHolderBase implements FileEditor {
  
  private final Project project;
  private final CsvColumnsStateService csvColumnsStateService;
  private final VirtualFile file;
  private final Document document;
  private final CsvMetadataService metadataService;
  private JBScrollPane component;
  private CsvTable csvTable;
  private CustomJBTable jbTable;
  private boolean isWriting = false;
  private boolean isValidDocument = true;
  private String parsingErrorMessage = null;
  private volatile boolean isFileBeingDeleted = false;
  private boolean isDisposed;

  public CsvPreviewFileEditor(final Project project, final VirtualFile file) {
    this.project = project;
    this.file = file;
    this.document = FileDocumentManager.getInstance().getDocument(file);
    this.metadataService = new CsvMetadataService(document, file.getPath(), () -> jbTable != null && jbTable.isTableModified());
    this.csvColumnsStateService = project.getService(CsvColumnsStateService.class);
    this.component = new JBScrollPane();
    this.component.setBackground(JBColor.background().darker());
    this.component.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
    createEditorLoader();
    attachEditorListeners();
    this.metadataService.initDocumentListener();
    Disposer.register(project, metadataService);
    Disposer.register(project, this);
  }

  private void createEditorLoader() {
    JLabel loadingLabel = new JLabel("Loading CSV data...", SwingConstants.CENTER);
    loadingLabel.setForeground(JBColor.GRAY);
    loadingLabel.setFont(JBFont.h3().asItalic());
    component.getViewport().setView(loadingLabel);
  }

  private void attachEditorListeners() {
    attachPostIndexingUpdateListener();
    IDEFocusListener.register(project, this::writeToCsvFile, this);
    XmlPreviewFileEditorListener.register(project, file, this::writeToCsvFile, this);
    XmlPreviewStartBuildListener.register(project, this::writeToCsvFile, this);
    TerminalCommandExecutionListener.register(project, this::writeToCsvFile, this);
    CsvFileChangeListener.register(file, this, getFileDeletionCallback(), getFileRenamingConsumer());
  }

  private void attachPostIndexingUpdateListener() {
    StartupManager.getInstance(project).runWhenProjectIsInitialized(
      () -> new ProjectPostIndexingListener(project, () -> {
        parseCsvFile(file);
        if (csvTable != null) {
          updateUiComponent();
        }
      }, this));
  }

  private void parseCsvFile(VirtualFile file) {
    try {
      List<List<CsvCell>> parsedCsvData = CsvFileReader.readCsvFromVirtualFile(file);
      isValidDocument = true;
      parsingErrorMessage = null;
      csvTable = new CsvTable(parsedCsvData);
    } catch (IOException e) {
      isValidDocument = false;
      parsingErrorMessage = "Cannot read the file " + file.getName() + ": " + e.getMessage();
      csvTable = null;
    } catch (IndexOutOfBoundsException e) {
      isValidDocument = false;
      parsingErrorMessage = e.getMessage();
      csvTable = null;
    } catch (Exception e) {
      isValidDocument = false;
      parsingErrorMessage = "Unexpected error during CSV parsing: " + e.getMessage();
      csvTable = null;
    }
    updateUiComponent();
  }

  private void updateUiComponent() {
    if (isValidDocument && csvTable != null) {
      jbTable = CustomJBTableCreator.createTableWithCsvData(csvTable, this);
      this.component.getViewport().setView(new MainCsvEditorPanel(jbTable));
    } else {
      CsvParsingErrorPanel errorPanel = new CsvParsingErrorPanel(parsingErrorMessage);
      JPanel mainErrorPanel = new JPanel(new BorderLayout());
      mainErrorPanel.add(errorPanel, BorderLayout.CENTER);
      component.getViewport().setView(mainErrorPanel);
    }
    updateComponent();
  }

  @Override
  public void selectNotify() {
    ApplicationManager.getApplication().runWriteAction(() -> {
      FileDocumentManager.getInstance().saveDocument(document);
    });
    parseCsvFile(file);
    updateComponent();
  }

  @Override
  public void deselectNotify() {
    if (!isFileBeingDeleted) {
      if (jbTable.isEditing()) {
        jbTable.getCellEditor().stopCellEditing();
      }
    }
    writeToCsvFile();
  }

  public void writeToCsvFile() {
    if (isWriting) {
      return;
    }
    if (jbTable != null && csvTable != null) {
      if (jbTable.isTableModified() && !isFileBeingDeleted) {
        isWriting = true;
        try {
          jbTable.stopEditing();
          CsvFileWriter.writeToCsv(csvTable.getCsvData(), file);
        } finally {
          isWriting = false;
        }
      }
      jbTable.setTableModified(false);
    }
  }

  private void updateComponent() {
    component.revalidate();
    component.repaint();
  }

  private Runnable getFileDeletionCallback() {
    return () -> {
      isFileBeingDeleted = true;
      metadataService.executeComponentDataClearing();
      this.csvColumnsStateService.removeFileWithColumnEntries(file.getName());
    };
  }

  private Consumer<String> getFileRenamingConsumer() {
    return newFilePath -> {
      String oldFileName = file.getName();
      metadataService.executeFileRenaming(newFilePath);
      String newFileName = FileUtils.extractFileNameFromPath(newFilePath);
      this.csvColumnsStateService.renameFileWithColumnEntries(oldFileName, newFileName);
    };
  }

  @Override
  public @NotNull JComponent getComponent() {
    return component;
  }

  @Override
  public @Nullable JComponent getPreferredFocusedComponent() {
    return component;
  }

  @Override
  public @NotNull String getName() {
    return TestlumIdeBundle.message("tab.title.editor");
  }

  @Override
  public void setState(@NotNull FileEditorState state) {
  }

  @Override
  public boolean isModified() {
    return jbTable.isTableModified();
  }

  @Override
  public VirtualFile getFile() {
    return file;
  }

  @Override
  public boolean isValid() {
    return file.isValid();
  }

  @Override
  public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {
  }

  @Override
  public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {
  }

  @Override
  public void dispose() {
    if (component != null) {
      component.removeAll();
    }
    isDisposed = true;
  }

  public boolean isDisposed() {
    return this.isDisposed;
  }

  public Project getProject() {
    return project;
  }

  public CsvTable getCsvTable() {
    return csvTable;
  }

}
