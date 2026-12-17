// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.IntegrationsUiService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.WriteMode;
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
import com.intellij.openapi.util.UserDataHolderBase;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.ui.AsyncProcessIcon;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.UI_EDITOR_LOADING_MESSAGE;

public class IntegrationsPreviewFileEditor extends UserDataHolderBase implements FileEditor {

  private final Project project;
  private final VirtualFile file;
  private final JBScrollPane editorScrollPanel;
  private Document uiDocument;
  private ParsingService parsingService;
  private final DocumentWriteService documentWriteService;
  private final UpdateScheduler scheduler = new UpdateScheduler(this);
  private final IntegrationsUiService uiService;
  private final RestoredPanelStateHolder restoredPanelStateHolder = new RestoredPanelStateHolder();
  private JBPanel<?> integrationsPanel;
  private boolean isInitialized = false;

  public IntegrationsPreviewFileEditor(Project project, VirtualFile file) {
    this.project = project;
    this.file = file;
    this.parsingService = new ParsingService(file);
    this.documentWriteService = new DocumentWriteService(project, file);
    parseDOMDocument();
    this.uiService = new IntegrationsUiService(this);
    this.editorScrollPanel = new JBScrollPane(createLoadingPanel());
    waitForIndexingAndInitUi();
  }

  private void waitForIndexingAndInitUi() {
    DumbService.getInstance(project).runWhenSmart(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        if (Disposer.isDisposed(this)) {
          return;
        }
        this.uiDocument = FileDocumentManager.getInstance().getDocument(file);
        parseDOMDocument();
        updateUiPanel();
        setupListeners(project, file, uiDocument);
        isInitialized = true;
      }, ModalityState.any());
    });
  }

  private void setupListeners(final Project project, final VirtualFile file, final Document uiDocument) {
    if (uiDocument != null) {
      uiDocument.addDocumentListener(new ReparseContentDocumentListener(), this);
    }
    Runnable postIndexingUiUpdate = () -> {
      if (Disposer.isDisposed(this) || scheduler.isSuppressPostIndexUpdate()) {
        return;
      }
      this.uiDocument = FileDocumentManager.getInstance().getDocument(file);
      parseDOMDocument();
      if (parsingService.getDom() != null) {
        UIUtils.executeSafelyInEDTSynchronously(() -> {
          if (isInitialized && !Disposer.isDisposed(this)) {
            updateUiPanel();
          }
        });
      }
    };

    IDEFocusListener.register(project, () -> PanelStateRestorer.savePanelFocusState(editorScrollPanel, restoredPanelStateHolder), this);
    new ListenerRegister().setup(project, file, this::writeDOMDocument, postIndexingUiUpdate, this);
  }

  private JComponent createLoadingPanel() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.add(new AsyncProcessIcon(UI_EDITOR_LOADING_MESSAGE), new GridBagConstraints());
    return panel;
  }

  @Override
  public void selectNotify() {
    if (!isInitialized) {
      return;
    }
    scheduler.setUiBuilderActive(true);
    scheduler.setInternalDocumentUpdate(true);
    try {
      writeDOMDocument();
    } finally {
      scheduler.setInternalDocumentUpdate(false);
    }
    parseDOMDocument();
    updateUiPanel();
  }

  private void updateUiPanel() {
    uiService.disposePanel();
    if (parsingService.isValid() && parsingService.getDom() != null) {
      this.integrationsPanel =  uiService.createEditorIntegrationsPanel(restoredPanelStateHolder);
      this.editorScrollPanel.getViewport().setView(integrationsPanel);
      PanelStateRestorer.restorePanelFocus(editorScrollPanel, restoredPanelStateHolder);
    } else {
      XmlParsingErrorPanel errorPanel = new XmlParsingErrorPanel(parsingService.getErrorMessage());
      this.editorScrollPanel.getViewport().setView(errorPanel);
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
    try {
      writeDOMDocument();
    } finally {
      scheduler.setInternalDocumentUpdate(false);
    }
    PanelStateRestorer.savePanelFocusState(editorScrollPanel, restoredPanelStateHolder);
  }

  private void parseDOMDocument() {
    try {
      parsingService.parse(getUiDocument().getText());
    }
    catch (Exception ex) {
      parsingService.parse("");
    }
  }

  /**
   * Before writing changes we process aliases to persist new values. <br>
   * This behavior is neccesary when XmlPreviewStartBuildListener fires write action during Execute action ('Run'). <br>
   * Without this we fire write event BEFORE focus lost and then we initiate changes with OLD values
   *
   * see {@link  com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.scenarion.XmlPreviewStartBuildListener}
   */
  public void writeDOMDocument() {
    doWriteDocument(WriteMode.STANDARD);
  }

  public void flushDocumentWithPsiUpdate() {
    doWriteDocument(WriteMode.PSI_UPDATE_FLUSH);
  }

  public void flushDomToTextSilently() {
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
    if (writeMode.isProcessPendingChange() && this.integrationsPanel != null) {
      IntegrationsXmlUtil.processAliasPendingChanges(this.integrationsPanel, this.file, this);
    }
    try {
      if (getDomDocument() != null && getFile().getLength() > 0) {
        documentWriteService.writeDom(getDomDocument(), getUiDocument());
      }
    } catch (Exception ex) {
      ex.printStackTrace();
    } finally {
      if (writeMode.isSuppressReparse()) {
        scheduler.setInternalDocumentUpdate(prev);
      }
    }
    if (writeMode.isUpdatePsi()) {
      project.getMessageBus()
        .syncPublisher(CrossReferenceChangeListener.TOPIC)
        .onCrossReferencesChanged(CrossReferenceType.INTEGRATION.getTypeId());
    }
  }

  public void repaintUi() {
    getComponent().revalidate();
    getComponent().repaint();
  }

  @Override
  public @NotNull JComponent getComponent() {
    return editorScrollPanel;
  }

  @Override
  public @Nullable JComponent getPreferredFocusedComponent() {
    return editorScrollPanel;
  }

  @Override
  public @Nls(capitalization = Nls.Capitalization.Title) @NotNull String getName() {
    return TestlumIdeBundle.message("tab.title.editor");
  }

  @Override
  public void setState(@NotNull FileEditorState state) { }

  @Override
  public boolean isModified() {
    return false;
  }

  @Override
  public boolean isValid() {
    return file.isValid();
  }

  @Override
  public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) { }

  @Override
  public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) { }

  @Override
  public void dispose() {
    if (editorScrollPanel != null) {
      editorScrollPanel.removeAll();
      editorScrollPanel.getViewport().removeAll();
    }
  }

  @Override
  public <T> @Nullable T getUserData(@NotNull Key<T> key) {
    return null;
  }

  @Override
  public <T> void putUserData(@NotNull Key<T> key, @Nullable T value) { }

  @Override
  public @NotNull VirtualFile getFile() {
    return file;
  }

  public Document getUiDocument() {
    return uiDocument;
  }

  public org.w3c.dom.Document getDomDocument() {
    return parsingService.getDom();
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
      if (!scheduler.isInternalDocumentUpdate()) {
        parseDOMDocument();
      }
      try {
        if (!scheduler.isDisposed() && event.isWholeTextReplaced() && !scheduler.isInternalDocumentUpdate()) {
          scheduler.schedule(IntegrationsPreviewFileEditor.this::safeUpdatePreview, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        }
      } catch (Exception e) { e.printStackTrace(); }
    }
  }
}
