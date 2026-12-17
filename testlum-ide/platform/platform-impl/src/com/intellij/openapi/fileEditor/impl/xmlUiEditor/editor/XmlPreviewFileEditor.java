// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor;

import com.intellij.openapi.editor.event.DocumentEvent;
import com.intellij.openapi.editor.event.DocumentListener;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.TagCatalogueWindow;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.numerator.NodeNumerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.AttributesPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.XmlPreviewTree;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorIdsHolder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.UserDataHolderBase;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumIdeBundle;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.*;

import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Map;

public class XmlPreviewFileEditor extends UserDataHolderBase implements FileEditor {

  private final Project project;
  private final VirtualFile file;
  private final com.intellij.openapi.editor.Document document;

  private final TagCatalogueWindow palettePanel;
  private final AttributesPanel attributesPanel;

  private final ParsingService parsingService;
  private final DocumentWriteService documentWriteService;
  private final UiNodeMapping mapping = new UiNodeMapping();
  private final UpdateScheduler scheduler = new UpdateScheduler(this);
  private final SplitterService splitterService;
  private final TreeViewService treeViewService;
  private final ListenerRegister myListenerRegister = new ListenerRegister();
  private final XmlPreviewFileEditorState fileEditorState = new XmlPreviewFileEditorState(false);
  private final MessageBusSubscriptionService messageBusSubscriptionService;
  private static final TestlumLogger LOG = TestlumLogger.of(XmlPreviewFileEditor.class);

  private JComponent component;
  private boolean isDisposed;

  public XmlPreviewFileEditor(final Project project, final VirtualFile file) {
    this.project = project;
    this.file = file;
    this.document = FileDocumentManager.getInstance().getDocument(file);

    parsingService = new ParsingService(file);
    palettePanel = new TagCatalogueWindow(project);
    attributesPanel = new AttributesPanel(this);
    this.documentWriteService = new DocumentWriteService(project, file);
    this.messageBusSubscriptionService = new MessageBusSubscriptionService(this);

    splitterService = new SplitterService(this, palettePanel, attributesPanel);
    this.component = splitterService.buildAndAttach();

    treeViewService = new TreeViewService(
      this,
      splitterService,
      splitterService.getAttributesToolWindow(),
      attributesPanel,
      mapping
    );

    if (document != null) {
      document.addDocumentListener(new ReparseContentDocumentListener(), this);
      palettePanel.refreshPalette();
    }

    setupListeners(project, file);
    scheduler.addResizeListener(splitterService.getOuterSplitter().getInnerComponent(), this::safeUpdatePreview);
    Disposer.register(project, this);
  }

  private void setupListeners(final Project project, final VirtualFile file) {
    Runnable postIndexingUiUpdate = () -> {
      LOG.debug()
        .with("filePath", file.getPath())
        .log("Post indexing update run");
      parseDOMDocument();
      LocatorIdsHolder.getInstance().getLocatorSuggestions();
      ScenarioXmlValidator.getInstance().validate(getDOMDocument());
      if (parsingService.getDom() != null) {
        UIUtils.executeSafelyInEDTSynchronously(this::updateXmlPreviewPanel);
      }
    };

    myListenerRegister.setup(project, file, this::writeDOMDocument, postIndexingUiUpdate, this);
    messageBusSubscriptionService.subscribeOnCustomMessageBusEvents(
      postIndexingUiUpdate, List.of(MessageBusSubscriptionService.MessageBusEvents.MULTIPART_FILE_CHANGED));
    messageBusSubscriptionService.subscribeOnXmlUiEditorFlush(this);
    messageBusSubscriptionService.subscribeOnScenarioXmlValidationCompleted(this);
    messageBusSubscriptionService.subscribeOnCsvColumnRenamed(this);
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
    return false;
  }

  @Override
  public VirtualFile getFile() {
    return file;
  }

  @Override
  public boolean isValid() {
    return file.isValid();
  }


  /**
   * Parsing and updating as per method logic will be called only if {@link XmlPreviewFileEditorState#isUiDirty} is false
   */
  @Override
  public void selectNotify() {
    LOG.debug()
      .with("filePath", file.getPath())
      .log("selectNotify called");
    scheduler.setUiBuilderActive(true);
    if (component != null && !fileEditorState.isUiDirty()) {
      parseDOMDocument();
      updateXmlPreviewPanel();
      splitterService.restoreToolWindowsState();
      component.revalidate();
      component.repaint();
      getAttributesPanel().restoreFocusStateOnEditorSelected();
    }
  }


  @Override
  public void deselectNotify() {
    LOG.debug()
      .with("filePath", file.getPath())
      .log("deselectNotify called");
    scheduler.setUiBuilderActive(false);
    scheduler.cancelAll();
    scheduler.setInternalDocumentUpdate(true);
    writeDOMDocument();
  }

  @Override
  public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {
  }

  @Override
  public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {
  }

  @Override
  public void dispose() {
    writeDOMDocument();
    if (component != null) component.removeAll();
    isDisposed = true;
  }

  public boolean isDisposed() {
    return isDisposed;
  }

  public Element getXmlNodeByUiNode(final DefaultMutableTreeNode uiNode) {
    return mapping.get(uiNode);
  }

  public Map<DefaultMutableTreeNode, Element> getUiNodeToDocumentNodeMap() {
    return mapping.raw();
  }

  public Element removeDocumentNodeByUiNode(final DefaultMutableTreeNode uiNode) {
    return mapping.remove(uiNode);
  }

  public void putUiNodeToXmlNode(final DefaultMutableTreeNode uiNode, final Element xmlNode) {
    mapping.put(uiNode, xmlNode);
  }

  public Document getDOMDocument() {
    return parsingService.getDom();
  }

  public XmlPreviewTree getXmlTree() {
    return treeViewService.getXmlTree();
  }

  public AttributesPanel getAttributesPanel() {
    return attributesPanel;
  }

  public Project getProject() {
    return project;
  }

  public XmlPreviewFileEditorState getFileEditorState() {
    return fileEditorState;
  }

  private void updateXmlPreviewPanel() {
    if (document == null || !file.isValid() || isDisposed()) {
      return;
    }
    treeViewService.updateTreePanel(parsingService.getDom(), parsingService.isValid(), parsingService.getErrorMessage());
    updateNodesNumeration();
    ScenarioXmlValidator.getInstance().validate(parsingService.getDom());
  }

  private void parseDOMDocument() {
    try {
      parsingService.parseIfChanged(document.getText(), document.getModificationStamp());
    } catch (Exception ex) {
      parsingService.parseIfChanged("", -1);
    }
  }

  /**
   * {@link XmlPreviewFileEditorState#clearDirtyState()} will mark state as not dirty
   *  after flushing to physical file to prevent UI inconsistency
   */
  public void writeDOMDocument() {
    try {
      documentWriteService.writeDom(parsingService.getDom(), this.document);
      fileEditorState.clearDirtyState();
    }
    catch (Exception ex) {
      ex.printStackTrace();
    }
  }

  public void disposeAttributesPanel(DefaultMutableTreeNode node) {
    treeViewService.disposeAttributesPanel(node);
  }

  private void safeUpdatePreview() {
    if (parsingService.getDom() != null && scheduler.isUiBuilderActive()) {
      UIUtils.executeSafelyInEDTSynchronously(this::updateXmlPreviewPanel);
    }
  }

  /**
   * This method sets *null* for {@link #parsingService#lastParsedStamp}
   * which will force reparsing of the document on next {@link #parseDOMDocument()}.
   * <p>
   * By reparsing the dom (even if it hasn't changed), we're allowing
   * {@link #treeViewService#updateTreePanel} to perform updating the UI
   * since the method has restriction {@code if (dom == lastRenderedDom) - no update}
   * <p>
   * Ticket related to the problem: <a href="https://jira.knubisoft.com/browse/TBE-3146">TBE-3146</a>
   */
  public void forceNextReparse() {
    parsingService.forceNextReparse();
  }

  public UpdateScheduler getScheduler() {
    return scheduler;
  }

  private void updateNodesNumeration() {
    if (parsingService.getDom() != null && parsingService.getDom().getDocumentElement() != null) {
      NodeNumerator.numerateNodes(parsingService.getDom().getDocumentElement(), this);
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
        LOG.debug()
          .with("schedulerDisposed", scheduler.isDisposed())
          .with("schedulerInternalUpdate", scheduler.isInternalDocumentUpdate())
          .log("ReparseContentDocumentListener called");
        if (!scheduler.isDisposed() && !scheduler.isInternalDocumentUpdate()) {
          scheduler.schedule(XmlPreviewFileEditor.this::safeUpdatePreview, UpdateScheduler.PARSING_CALL_TIMEOUT_MS);
        }
      } catch (Exception e) { e.printStackTrace(); }
      scheduler.setInternalDocumentUpdate(false);
    }
  }
}