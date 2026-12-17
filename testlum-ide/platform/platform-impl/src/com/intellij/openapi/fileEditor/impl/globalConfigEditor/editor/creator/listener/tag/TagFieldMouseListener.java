// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.ui.awt.RelativePoint;

import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static com.intellij.openapi.fileEditor.impl.shared.popups.PopupUtil.createInfoBalloon;

public final class TagFieldMouseListener extends MouseAdapter {

  private final JTextComponent tagTextField;
  private final GlobalConfigFileHelper fileHelper;
  private Balloon balloon = null;

  public TagFieldMouseListener(JTextComponent tagTextField, DynamicRowContext rowContext) {
    this.tagTextField = tagTextField;
    this.fileHelper = rowContext.fileHelper();
  }

  @Override
  public void mouseEntered(MouseEvent e) {
    if ("true".equals(tagTextField.getClientProperty("JConfigFieldChanged"))) {
      if (balloon == null || balloon.isDisposed()) {
        // Related to ticket [TBE-2604]
        String originalTag = (String) tagTextField.getClientProperty("originalTag");
        balloon = createInfoBalloon(getTagChangedMessage(originalTag));
      }
      Point topCenterPoint = new Point(tagTextField.getWidth() / 2, 0);
      balloon.show(new RelativePoint(tagTextField, topCenterPoint), Balloon.Position.above);
    }
  }

  private String getTagChangedMessage(final String originalTag) {
    return String.format(GlobalConfigConstants.AFFECT_SCENARIOS_FORMAT,
                         fileHelper.countAllScenariosWithTag(originalTag));
  }

  @Override
  public void mouseExited(MouseEvent e) {
    if (balloon != null) {
      balloon.hide();
    }
  }

}
