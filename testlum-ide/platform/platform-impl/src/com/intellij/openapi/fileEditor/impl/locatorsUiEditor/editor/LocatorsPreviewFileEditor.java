// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.shared.WriteMode;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.context.LocatorsEditorContext;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.LocatorsEditorUiService;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.restorer.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.locatorsUiEditor.util.LocatorsFileUtil;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceChangeListener;
import com.intellij.openapi.fileEditor.impl.shared.references.CrossReferenceType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.DocumentWriteService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ListenerRegister;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.UpdateScheduler;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.IDEFocusListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.XmlParsingErrorPanel;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.components.JBScrollPane;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.beans.PropertyChangeListener;

public class LocatorsPreviewFileEditor implements FileEditor {

  private LocatorsEditorContext context;
  private final LocatorsEditorUiService uiService;
  private final ParsingService parsingService;
  private final DocumentWriteService documentWriteService;
  private final UpdateScheduler scheduler = new UpdateScheduler(this);
  private boolean isInitialized = false;

  public LocatorsPreviewFileEditor(final Project project, final VirtualFile file) {
    this.parsingService = new ParsingService(file);
    this.documentWriteService = new DocumentWriteService(project, file);
    parseDOMDocument();
    this.uiService = new LocatorsEditorUiService(this, new JBScrollPane());
    this.uiService.createLoadingPanel();
    waitForIndexingAndInitUi(project, file);
  }

  private void waitForIndexingAndInitUi(final Project project, final VirtualFile file) {
    context = new LocatorsEditorContext(project, file);
    DumbService.getInstance(project).runWhenSmart(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        if (Disposer.isDisposed(this)) {
          return;
        }
        Document uiDocument = FileDocumentManager.getInstance().getDocument(file);
        context.setUiDocument(uiDocument);
        parseDOMDocument();
        scheduler.schedule(this::updateUiPanel, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        setupListeners();
        isInitialized = true;
      }, ModalityState.any());
    });
  }

  private void setupListeners() {
    if (context.getUiDocument() != null) {
      context.getUiDocument().addDocumentListener(new ReparseContentDocumentListener(), this);
    }
    Runnable postIndexingUiUpdate = () -> {
      if (Disposer.isDisposed(this) || scheduler.isSuppressPostIndexUpdate()) {
        return;
      }
      parseDOMDocument();
      if (parsingService.getDom() != null) {
        scheduler.schedule(this::updateUiPanel, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
      }
    };

    IDEFocusListener.register(context.getProject(), () -> PanelStateRestorer.savePanelFocusState(uiService.getMainScrollPane(), getRestoredPanelStateHolder()), this);
    new ListenerRegister().setup(context.getProject(), context.getVirtualFile(), this::writeDOMDocument, postIndexingUiUpdate, this);
  }

  public Project getProject() {
    return context.getProject();
  }

  public VirtualFile getVirtualFile() {
    return context.getVirtualFile();
  }

  public Document getUiDocument() {
    return context.getUiDocument();
  }

  public RestoredPanelStateHolder getRestoredPanelStateHolder() {
    return context.getRestoredPanelStateHolder();
  }

  public org.w3c.dom.Document getDomDocument() {
    return parsingService.getDom();
  }

  @Override
  public void selectNotify() {
    if (!isInitialized) {
      return;
    }
    if (parsingService.getDom() == null) {
      parseDOMDocument();
    }
    scheduler.setUiBuilderActive(true);
    scheduler.schedule(this::updateUiPanel, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
  }

  private void updateUiPanel() {
    uiService.disposePanel();
    if (parsingService.isValid() && parsingService.getDom() != null) {
      uiService.initView();
      PanelStateRestorer.restorePanelFocus(uiService.getMainScrollPane(), getRestoredPanelStateHolder());
    } else {
      XmlParsingErrorPanel errorPanel = new XmlParsingErrorPanel(parsingService.getErrorMessage());
      uiService.getMainScrollPane().getViewport().setView(errorPanel);
    }
    repaintUi();
  }

  @Override
  public void deselectNotify() {
    if (!isInitialized) {
      return;
    }
    scheduler.setUiBuilderActive(false);
    scheduler.setInternalDocumentUpdate(true);
    writeDOMDocument();
    PanelStateRestorer.savePanelFocusState(uiService.getMainScrollPane(), getRestoredPanelStateHolder());
  }

  private void parseDOMDocument() {
    try {
      parsingService.parse(getUiDocument().getText());
    } catch (Exception ex) {
      parsingService.parse("");
    }
  }

  /**
   * Before writing changes we process locator fields to persist new values before writing. <br>
   * This behavior is necessary when XmlPreviewStartBuildListener fires write action during Execute action ('Run'). <br>
   * Without this we fire write event BEFORE focus lost and then we initiate changes with OLD values.
   *
   * @see com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.XmlPreviewStartBuildListener
   */
  public void writeDOMDocument() {
    doWriteDocument(WriteMode.STANDARD);
  }

  public void flushDocumentWithPsiUpdate() {
    doWriteDocument(WriteMode.PSI_UPDATE_FLUSH);
  }

  public void flushDocumentSilently() {
    doWriteDocument(WriteMode.SILENT_FLUSH);
  }

  public void doWriteDocument(WriteMode writeMode) {
    if (!isInitialized) {
      return;
    }
    boolean prev = scheduler.isInternalDocumentUpdate();
    if (writeMode.isSuppressReparse()) {
      scheduler.setInternalDocumentUpdate(true);
    }
    try {
      if (writeMode.isProcessPendingChange() && uiService.getEntityPanelRenderer() != null) {
        uiService.getEntityPanelRenderer().processLocatorFieldsPendingChanges();
      }
      if (parsingService.getDom() != null && getFile().getLength() > 0 &&
          LocatorsFileUtil.isLocatorDocumentValid(parsingService.getDom())) {
        documentWriteService.writeDom(parsingService.getDom(), getUiDocument());
      }
    } catch (Exception ex) {
      ex.printStackTrace();
    } finally {
      if (writeMode.isSuppressReparse()) {
        scheduler.setInternalDocumentUpdate(prev);
      }
    }
    if (writeMode.isUpdatePsi()) {
      getProject().getMessageBus()
        .syncPublisher(CrossReferenceChangeListener.TOPIC)
        .onCrossReferencesChanged(CrossReferenceType.LOCATOR.getTypeId());
    }
  }

  public void repaintUi() {
    getComponent().revalidate();
    getComponent().repaint();
  }

  @Override
  public @NotNull JComponent getComponent() {
    return uiService.getMainScrollPane();
  }

  @Override
  public @Nullable JComponent getPreferredFocusedComponent() {
    return uiService.getMainScrollPane();
  }

  @Override
  public @Nls(capitalization = Nls.Capitalization.Title) @NotNull String getName() {
    return TestlumIdeBundle.message("tab.title.editor");
  }

  @Override
  public void setState(@NotNull FileEditorState state) {

  }

  @Override
  public boolean isModified() {
    return false;
  }

  @Override
  public boolean isValid() {
    return context.getVirtualFile().isValid();
  }

  @Override
  public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {

  }

  @Override
  public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {

  }

  @Override
  public void dispose() {
    if (uiService.getMainScrollPane() != null) {
      uiService.clearMainScrollPane();
    }
  }

  @Override
  public <T> @Nullable T getUserData(@NotNull Key<T> key) {
    return null;
  }

  @Override
  public <T> void putUserData(@NotNull Key<T> key, @Nullable T value) {

  }

  @NotNull
  @Override
  public VirtualFile getFile() {
    return context.getVirtualFile();
  }

  public UpdateScheduler getScheduler() {
    return scheduler;
  }

  private void safeUpdatePreview() {
    if (parsingService.getDom() != null && scheduler.isUiBuilderActive()) {
      UIUtils.executeSafelyInEDTSynchronously(this::updateUiPanel);
    }
  }

  private class ReparseContentDocumentListener implements DocumentListener {
    @Override
    public void beforeDocumentChange(@NotNull DocumentEvent event) {
      scheduler.cancelAll();
    }

    @Override
    public void documentChanged(@NotNull DocumentEvent event) {
      parseDOMDocument();
      try {
        if (!scheduler.isDisposed() && (!scheduler.isInternalDocumentUpdate() || scheduler.isPsiUpdate())) {
          scheduler.schedule(LocatorsPreviewFileEditor.this::safeUpdatePreview, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
      scheduler.setInternalDocumentUpdate(false);
    }
  }
}
