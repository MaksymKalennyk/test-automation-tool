// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.tag;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalCofigXmlUtil;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.List;

public final class TagFieldFocusListener implements FocusListener {

  private final JTextComponent tagTextField;
  // Related to ticket TBE-3024 (bugFix/TBE-3024_multi_tag_change)
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;
  private final Node previousTagNameNode;
  private final List<Integer> tagNameNodePath;
  private String committedTagName;

  public TagFieldFocusListener(JTextComponent tagTextField, Node previousTagNameNode,
                               DynamicRowContext rowContext) {
    this.tagTextField = tagTextField;
    this.previousTagNameNode = previousTagNameNode;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
    Node nodeForPath = previousTagNameNode instanceof Attr attr ? attr.getOwnerElement() : previousTagNameNode;
    this.tagNameNodePath = XmlNodePathBuilder.buildNodePath(nodeForPath);
    this.committedTagName = previousTagNameNode.getTextContent();
    tagTextField.putClientProperty("originalTag", previousTagNameNode.getTextContent());
  }

  @Override
  public void focusGained(FocusEvent e) {
    tagTextField.putClientProperty("originalTag", committedTagName);
  }

  @Override
  public void focusLost(FocusEvent e) {
    updateTagsForScenarios();
  }

  private void updateTagsForScenarios() {
    // Related to ticket TBE-3024 (bugFix/TBE-3024_multi_tag_change)
    String oldTag = committedTagName;
    String newTag = tagTextField.getText().trim();
    if (oldTag.equals(newTag)) {
      return;
    }
    Document currentDom = parsingService.getDom();
    Node actualTagNode = XmlNodePathBuilder.findNodeByPath(currentDom, tagNameNodePath);
    if (!(actualTagNode instanceof Element actualTagElement)) {
      return;
    }
    String nameAttributeKey = TestlumConfigurationTagNamesBundle.message("global.config.name");
    Attr nameAttr = actualTagElement.getAttributeNode(nameAttributeKey);
    if (nameAttr == null) {
      return;
    }
    boolean isValid = isTagValid(newTag, nameAttr);

    // Related to ticket TBE-2973
    if (!isValid) {
      return;
    }

    nameAttr.setTextContent(newTag);
    previousTagNameNode.setTextContent(newTag);
    actualTagElement.setAttribute(nameAttributeKey, newTag);
    // Related to ticket TBE-2973
    fileHelper.saveConfigDocument();

    fileHelper.replaceTagInScenarios(oldTag, newTag, fileHelper.findAllScenariosWithTag(oldTag));
    fileHelper.updateSettingsTagsHolder(oldTag, newTag);

    committedTagName = newTag;
    tagTextField.putClientProperty("originalTag", newTag);

    Border classic = UiUtil.createCompoundBorderForConfigField();
    tagTextField.putClientProperty("Validator_OriginalBorder", classic);
    tagTextField.setBorder(classic);
    tagTextField.putClientProperty("JConfigFieldChanged", "false");
    fileHelper.refreshScenarios();
  }

  private boolean isTagValid(final String newTag, final Attr nameAttr) {
    return ValidationRule.NOT_EMPTY.getValidationFunction().apply(newTag)
           && GlobalCofigXmlUtil.isTagNameUnique(nameAttr, tagTextField, parsingService);
  }
}
