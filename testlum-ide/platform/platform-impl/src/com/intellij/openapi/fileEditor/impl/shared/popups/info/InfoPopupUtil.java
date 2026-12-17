// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.popups.info;

import com.intellij.openapi.fileEditor.impl.shared.popups.PopupUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.awt.RelativePoint;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class InfoPopupUtil {

  public static final String CONFIG_FIELD_CHANGED_KEY = "JConfigFieldChanged";
  public static final String INFO_BALLOON_KEY = "Active.InfoBalloon";

  public static void setOnFieldChangeInfoPopupListener(JTextComponent field, Supplier<String> message, Predicate<String> validator) {
    if (field == null) {
      return;
    }

    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        SwingUtilities.invokeLater(() -> {
          boolean isValid = validator.test(field.getText());
          if (!isValid) {
            hideInfoBalloon();
            return;
          }
          field.setOpaque(true);
          field.setBackground(field.getParent().getBackground());
          Border border = UiUtil.createCompoundInfoBorderForConfigField();
          field.setBorder(border);
          field.putClientProperty("Validator_OriginalBorder", border);
          if (field.getClientProperty(CONFIG_FIELD_CHANGED_KEY) == null) {
            Balloon newBalloon = createInfoBalloonAbove(field, message.get());
            field.putClientProperty(INFO_BALLOON_KEY, newBalloon);
            field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, "true");
          }
        });
      }

      private void hideInfoBalloon() {
        Balloon activeBalloon = (Balloon) field.getClientProperty(INFO_BALLOON_KEY);
        if (activeBalloon != null) {
          activeBalloon.hideImmediately();
          field.putClientProperty(INFO_BALLOON_KEY, null);
        }
        field.putClientProperty(CONFIG_FIELD_CHANGED_KEY, null);
      }
    });
  }

  private static Balloon createInfoBalloonAbove(JTextComponent field, String message) {
    Point topCenterPoint = getTopCenterFieldPoint(field);
    Balloon balloon = JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(message, MessageType.CONFIG_INFO, null)
      .setHideOnKeyOutside(false)
      .setHideOnClickOutside(true)
      .setHideOnAction(false)
      .setFadeoutTime(2000)
      .createBalloon();
    balloon.show(new RelativePoint(field, topCenterPoint), Balloon.Position.above);
    return balloon;
  }

  private static @NotNull Point getTopCenterFieldPoint(JTextComponent field) {
    return new Point(field.getWidth() / 2, 0);
  }
}
