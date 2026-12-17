// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ui.imageMask.dialog;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.imageMask.ui.ImageMaskDialogActionButton;
import com.intellij.ui.imageMask.ui.ZoomableMaskPanel;
import com.intellij.ui.imageMask.util.ImageExcludeXmlUtil;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import static com.intellij.ui.imageMask.util.ImageMaskConstants.*;

public class MaskEditorDialog extends DialogWrapper {

  private final ZoomableMaskPanel maskPanel;
  private final VirtualFile imageFile;

  public MaskEditorDialog(@Nullable Project project, VirtualFile imageFile, BufferedImage image) {
    super(project, true);
    this.imageFile = imageFile;
    this.maskPanel = new ZoomableMaskPanel(image, this);
    setDefaultLabels();
    setMasks(imageFile);
    init();
  }

  private void setMasks(VirtualFile imageFile) {
    maskPanel.setMasks(ImageExcludeXmlUtil.getScreenshotMaskRectangle(imageFile));
  }

  private void setDefaultLabels() {
    setTitle(EDIT_MASKS_DIALOG_TITLE);
    setOKButtonText(SAVE_DIALOG_BUTTON);
  }

  @Override
  protected @Nullable JComponent createCenterPanel() {
    JBScrollPane scrollPane = new JBScrollPane(maskPanel);
    scrollPane.setPreferredSize(new Dimension(DIALOG_DEFAULT_WIDTH, DIALOG_DEFAULT_HEIGHT));
    return scrollPane;
  }

  @Override
  protected JComponent createSouthPanel() {
    JComponent standardButtons = super.createSouthPanel();
    JPanel leftGroup = createUndoRedoButtonsGroup();
    return composeFooterPanel(leftGroup, standardButtons);
  }

  private JPanel createUndoRedoButtonsGroup() {
    JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    leftGroup.add(new ImageMaskDialogActionButton(AllIcons.Testlum.Icons.Undo, "Undo", maskPanel::undoAction, maskPanel::isUndoAllowed));
    leftGroup.add(new ImageMaskDialogActionButton(AllIcons.Testlum.Icons.Redo, "Redo", maskPanel::redoAction, maskPanel::isRedoAllowed));
    return leftGroup;
  }

  private JPanel composeFooterPanel(JPanel leftGroup, JComponent standardButtons) {
    JPanel footerPanel = new JPanel(new BorderLayout());
    footerPanel.setBorder(JBUI.Borders.empty(8, 12));

    footerPanel.add(leftGroup, BorderLayout.WEST);
    footerPanel.add(standardButtons, BorderLayout.EAST);
    return footerPanel;
  }

  @Override
  protected void doOKAction() {
    ImageExcludeXmlUtil.saveImageMasks(maskPanel.getMasks(), imageFile);
    super.doOKAction();
  }

}