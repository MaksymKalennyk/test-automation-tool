// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.TagCatalogueWindow;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.attributesPanel.AttributesPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.SplitterBuilder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.toolWindow.EmbeddedToolWindow;
import com.intellij.openapi.ui.ThreeComponentsSplitter;
import com.intellij.openapi.util.Disposer;

import javax.swing.*;
import java.awt.*;

import static com.intellij.openapi.wm.ToolWindowAnchor.LEFT;
import static com.intellij.openapi.wm.ToolWindowAnchor.RIGHT;

public final class SplitterService {
  private final XmlPreviewFileEditor fileEditor;
  private final TagCatalogueWindow palettePanel;
  private final AttributesPanel attributesPanel;

  private ThreeComponentsSplitter outerSplitter;
  private ThreeComponentsSplitter vertSplitter;
  private EmbeddedToolWindow attributesToolWindow;
  private EmbeddedToolWindow paletteToolWindow;

  public SplitterService(XmlPreviewFileEditor fileEditor,
                         TagCatalogueWindow palettePanel,
                         AttributesPanel attributesPanel) {
    this.fileEditor = fileEditor;
    this.palettePanel = palettePanel;
    this.attributesPanel = attributesPanel;
  }

  public JComponent buildAndAttach() {
    Disposable splitterDisposable = Disposer.newDisposable();
    Disposable vertSplitterDisposable = Disposer.newDisposable();

    vertSplitter = new ThreeComponentsSplitter(true, vertSplitterDisposable);
    outerSplitter = SplitterBuilder
      .horizontal(splitterDisposable)
      .withInnerComponent(vertSplitter)
      .withFixedFirstSize(275)
      .build();

    JPanel panel = new JPanel(new BorderLayout());
    vertSplitter.setInnerComponent(panel);
    attachPanelsToSplitter(outerSplitter);
    return outerSplitter;
  }

  public void setInnerComponent(JComponent comp) {
    ((ThreeComponentsSplitter) (outerSplitter.getInnerComponent())).setInnerComponent(comp);
  }

  public ThreeComponentsSplitter getOuterSplitter() {
    return outerSplitter;
  }

  public ThreeComponentsSplitter getVertSplitter() {
    return vertSplitter;
  }

  public EmbeddedToolWindow getAttributesToolWindow() {
    return attributesToolWindow;
  }

  public EmbeddedToolWindow getPaletteToolWindow() {
    return paletteToolWindow;
  }

  public void restoreToolWindowsState() {
    attributesToolWindow.restoreState();
    paletteToolWindow.restoreState();
  }

  private void attachPanelsToSplitter(final ThreeComponentsSplitter splitter) {
    paletteToolWindow = new EmbeddedToolWindow(fileEditor, palettePanel, "Palette", LEFT, splitter, AllIcons.Toolwindows.ToolWindowPalette, 273);
    attributesToolWindow = new EmbeddedToolWindow(fileEditor, attributesPanel, "Attributes", RIGHT, splitter, AllIcons.General.Layout, 450);
    attributesToolWindow.setInitialState();
    paletteToolWindow.openToolWindow();
  }
}