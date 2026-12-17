// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalCofigXmlUtil;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.ui.MessageType;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.awt.RelativePoint;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;

public final class TagFieldDocumentListener extends DocumentAdapter {

  private final JTextComponent tagTextField;
  private final Node tagNameNode;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;

  public TagFieldDocumentListener(final JTextComponent tagTextField, final Node tagNameNode,
                                  final DynamicRowContext rowContext) {
    this.tagTextField = tagTextField;
    // Related to ticket [TBE-2458]
    this.tagNameNode = tagNameNode;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
  }

  @Override
  protected void textChanged(@NotNull DocumentEvent e) {
    Border border = UiUtil.createCompoundInfoBorderForConfigField();
    tagTextField.setBorder(border);
    tagTextField.putClientProperty("Validator_OriginalBorder", border);

    // Related to ticket TBE-2973
    boolean isNewValueValid = newTagValid();
    if (tagTextField.getClientProperty("JConfigFieldChanged") == null && isNewValueValid) {
      showTagChangedBalloon();
    }
    // Related to ticket [TBE-2973]
    tagTextField.putClientProperty("JConfigFieldChanged", isNewValueValid ? "true" : "invalid");
  }

  private void showTagChangedBalloon() {
    Point topCenterPoint = new Point(tagTextField.getWidth() / 2, 0);
    JBPopupFactory.getInstance()
      .createHtmlTextBalloonBuilder(getTagChangedMessage(), MessageType.CONFIG_INFO, null)
      .setHideOnKeyOutside(false)
      .setHideOnClickOutside(true)
      .setHideOnAction(false)
      .setFadeoutTime(2000)
      .createBalloon()
      .show(new RelativePoint(tagTextField, topCenterPoint), Balloon.Position.above);
  }

  private String getTagChangedMessage() {
    return String.format(GlobalConfigConstants.AFFECT_SCENARIOS_FORMAT,
                         fileHelper.countAllScenariosWithTag(tagNameNode.getTextContent()));
  }

  private boolean newTagValid() {
    return ValidationRule.NOT_EMPTY.getValidationFunction().apply(tagTextField.getText())
           && GlobalCofigXmlUtil.isTagNameUnique(tagNameNode, tagTextField, parsingService);
  }
}
