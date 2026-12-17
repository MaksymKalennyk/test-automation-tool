// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.ui;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.RoundRectangle2D;

public abstract class OpaqueDialogWrapper extends DialogWrapper {

  private static final Color DIALOG_PANEL_BACKGROUND_COLOR = UIManager.getColor("Panel.background");

  protected OpaqueDialogWrapper(@Nullable Project project) {
    super(project);
  }

  protected OpaqueDialogWrapper(boolean canBeParent) {
    super(canBeParent);
  }

  protected OpaqueDialogWrapper(@Nullable Project project, boolean canBeParent, @NotNull IdeModalityType ideModalityType) {
    super(project, canBeParent, ideModalityType);
  }

  @Override
  protected void init() {
    setUndecorated(true);
    super.init();

    Window window = getWindow();
    window.setBackground(DIALOG_PANEL_BACKGROUND_COLOR);
    getRootPane().setOpaque(true);

    ComponentAdapter shapeUpdater = getCustomComponentAdapter(window);
    window.addComponentListener(shapeUpdater);
    window.setOpacity(0.95f);

    getRootPane().setBorder(new RoundedLineBorder(Color.GRAY, 1, 30));
  }

  private static @NotNull ComponentAdapter getCustomComponentAdapter(Window window) {
    final int arc = 30;
    return new ComponentAdapter() {
      private void updateShape() {
        if (window.getWidth() > 0 && window.getHeight() > 0) {
          SwingUtilities.invokeLater(() -> {
            window.setShape(new RoundRectangle2D.Double(0, 0, window.getWidth(), window.getHeight(), arc, arc));
          });
        }
      }

      @Override
      public void componentResized(ComponentEvent e) {
        updateShape();
      }

      @Override
      public void componentShown(ComponentEvent e) {
        updateShape();
      }
    };
  }

}
