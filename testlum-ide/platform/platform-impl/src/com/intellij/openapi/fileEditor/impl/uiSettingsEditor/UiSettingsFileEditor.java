// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.service.UiSettingsService;
import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiSettingsContext;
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
import com.intellij.util.ui.AsyncProcessIcon;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Element;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;

import static com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant.UiSettingsConstants.UI_EDITOR_LOADING_MESSAGE;

public class UiSettingsFileEditor implements FileEditor {

  private final UiSettingsContext context;
  private final UiSettingsService uiService;
  private final ParsingService parsingService;
  private final DocumentWriteService documentWriteService;
  private final JBScrollPane editorScrollPanel;
  private final UpdateScheduler scheduler = new UpdateScheduler(this);

  private boolean isInitialized = false;

  public UiSettingsFileEditor(final Project project, final VirtualFile file) {
    context = new UiSettingsContext(project, file);
    documentWriteService = new DocumentWriteService(project, file);
    parsingService = new ParsingService(file);
    parseDOMDocument();
    this.editorScrollPanel = new JBScrollPane();
    uiService = new UiSettingsService(context, editorScrollPanel, parsingService, this);
    uiService.getMainScrollPane().getViewport().setView(createLoadingPanel());
    waitForIndexingAndInitUi();
  }

  private void waitForIndexingAndInitUi() {
    DumbService.getInstance(context.getProject()).runWhenSmart(() -> {
      ApplicationManager.getApplication().invokeLater(() -> {
        if (Disposer.isDisposed(this)) {
          return;
        }
        context.setUiDocument(FileDocumentManager.getInstance().getDocument(context.getVirtualFile()));
        parseDOMDocument();
        updateUiPanel();
        setupListeners();
        isInitialized = true;
      }, ModalityState.any());
    });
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
    if (parsingService.getDom() == null) {
      parseDOMDocument();
    }
    updateUiPanel();
  }

  @Override
  public void deselectNotify() {
    if (!isInitialized) {
      return;
    }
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
    } catch (Exception ex) {
      parsingService.parse("");
    }
  }

  public void writeDOMDocument() {
    if (!isInitialized) {
      return;
    }
    try {
      documentWriteService.writeDom(parsingService.getDom(), getUiDocument());
    } catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  public RestoredPanelStateHolder getRestoredPanelStateHolder() {
    return context.getRestoredPanelStateHolder();
  }

  private Document getUiDocument() {
    return context.getUiDocument();
  }

  private void setupListeners() {
    if (context.getUiDocument() != null) {
      context.getUiDocument().addDocumentListener(new ReparseContentDocumentListener(), this);
    }
    Runnable postIndexingUiUpdate = () -> {
      this.context.setUiDocument(FileDocumentManager.getInstance().getDocument(context.getVirtualFile()));
      parseDOMDocument();
      if (parsingService.getDom() != null) {
        UIUtils.executeSafelyInEDTSynchronously(() -> {
          if (isInitialized) {
            updateUiPanel();
          }
        });
      }
    };
    IDEFocusListener.register(context.getProject(),
                              () -> PanelStateRestorer.savePanelFocusState(uiService.getMainScrollPane(), getRestoredPanelStateHolder()), this);
    new ListenerRegister().setup(context.getProject(), context.getVirtualFile(), this::writeDOMDocument, postIndexingUiUpdate, this);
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

  public void repaintUi() {
    getComponent().revalidate();
    getComponent().repaint();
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
        if (!scheduler.isDisposed() && event.isWholeTextReplaced() && !scheduler.isInternalDocumentUpdate()) {
          scheduler.schedule(UiSettingsFileEditor.this::safeUpdatePreview, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
      scheduler.setInternalDocumentUpdate(false);
    }
  }
}
