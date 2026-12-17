// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.shared.event.PendingGlobalConfigChangesFlushListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.service.GlobalConfigEditorUiService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.shared.WriteMode;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.XmlParsingErrorPanel;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.IDEFocusListener;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumIdeBundle;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.util.messages.MessageBusConnection;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;
import java.util.List;


public class GlobalConfigEditor implements FileEditor {

  private final GlobalConfigContext context;
  private final GlobalConfigEditorUiService uiService;
  private final ParsingService parsingService;
  private final DocumentWriteService documentWriteService;
  private final UpdateScheduler scheduler = new UpdateScheduler(this);
  private final JBScrollPane editorScrollPanel;
  private boolean isInitialized = false;
  private final MessageBusConnection busConnection;
  private final MessageBusSubscriptionService subscriptionService;

  public GlobalConfigEditor(final Project project, final VirtualFile file) {
    context = new GlobalConfigContext(this, project, file);
    documentWriteService = new DocumentWriteService(project, file);
    parsingService = new ParsingService(file);
    busConnection = project.getMessageBus().connect(this);
    this.subscriptionService = new MessageBusSubscriptionService(this);
    parseDOMDocument();
    this.editorScrollPanel = new JBScrollPane();
    uiService = new GlobalConfigEditorUiService(context, editorScrollPanel, parsingService, documentWriteService);
    Disposer.register(project, this);
    waitForIndexingAndInitUi(project, file);
  }

  @Override
  public void selectNotify() {
    if (!isInitialized) {
      return;
    }
    if (getComponent() != null) {
      if (parsingService.getDom() == null) {
        parseDOMDocument();
      }
      scheduler.setUiBuilderActive(true);
      updateUiPanel();
    }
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
    return true;
  }

  @Override
  public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {

  }

  @Override
  public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {

  }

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
  public <T> void putUserData(@NotNull Key<T> key, @Nullable T value) {

  }

  @Override
  public VirtualFile getFile() {
    return context.getVirtualFile();
  }

  private void parseDOMDocument() {
    try {
      parsingService.parse(getUiDocument().getText());
    }
    catch (Exception ex) {
      parsingService.parse("");
    }
  }

  public RestoredPanelStateHolder getRestoredPanelStateHolder() {
    return context.getRestoredPanelStateHolder();
  }

  public void writeDOMDocument() {
    doWriteDocument(WriteMode.STANDARD);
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
    try {
      KeyboardFocusManager.getCurrentKeyboardFocusManager().clearGlobalFocusOwner();
      documentWriteService.writeDom(parsingService.getDom(), getUiDocument());
    } catch (Exception ex) {
      ex.printStackTrace();
    } finally {
      if (writeMode.isSuppressReparse()) {
        scheduler.setInternalDocumentUpdate(prev);
      }
    }
  }

  private Document getUiDocument() {
    return context.getUiDocument();
  }

  private void setupListeners() {
    if (getUiDocument() != null) {
      getUiDocument().addDocumentListener(new GlobalConfigEditor.ReparseContentDocumentListener(), this);
    }
    Runnable postIndexingUiUpdate = () -> {
      parseDOMDocument();
      if (parsingService.getDom() != null) {
        UIUtils.executeSafelyInEDTSynchronously(() -> {
          uiService.disposePanel();
          uiService.initView();
        });
      }
    };
    IDEFocusListener.register(context.getProject(), () -> PanelStateRestorer.savePanelFocusState(uiService.getMainScrollPane(), getRestoredPanelStateHolder()), this);
    new ListenerRegister().setup(context.getProject(), context.getVirtualFile(), this::writeDOMDocument, postIndexingUiUpdate, this);
    subscriptionService.subscribeOnCustomMessageBusEvents(
      postIndexingUiUpdate, List.of(MessageBusSubscriptionService.MessageBusEvents.ENV_CHANGED));
    busConnection.subscribe(PendingGlobalConfigChangesFlushListener.TOPIC, this::flushDomToTextSilently);
  }

  private void safeUpdatePreview() {
    if (parsingService.getDom() != null && scheduler.isUiBuilderActive()) {
      UIUtils.executeSafelyInEDTSynchronously(this::updateUiPanel);
    }
  }

  public void updateUiPanel() {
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

  public void repaintUi() {
    getComponent().revalidate();
    getComponent().repaint();
  }

  private void waitForIndexingAndInitUi(final Project project, final VirtualFile file) {
    DumbService.getInstance(project).runWhenSmart(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        Document uiDocument = FileDocumentManager.getInstance().getDocument(file);
        context.setUiDocument(uiDocument);
        parseDOMDocument();
        uiService.initView();
        setupListeners();
        isInitialized = true;
      }, ModalityState.any());
    });
  }

  public UpdateScheduler getScheduler() {
    return scheduler;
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
        if (!scheduler.isDisposed() && !scheduler.isInternalDocumentUpdate()) {
          scheduler.schedule(GlobalConfigEditor.this::safeUpdatePreview, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        }
      }
      catch (Exception e) {
        e.printStackTrace();
      }
      scheduler.setInternalDocumentUpdate(false);
    }
  }
}
