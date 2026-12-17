// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.listener.env;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.util.containers.ContainerUtil;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.swing.text.JTextComponent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public final class EnvFieldFocusListener implements FocusListener {

  private final JTextComponent folderField;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;
  private final Node folderNode;
  private final AtomicReference<String> originalValue = new AtomicReference<>();
  private final TextFieldValidator validator;

  public EnvFieldFocusListener(final JTextComponent folderField, final Node folderNode,
                               final TextFieldValidator validator, final DynamicRowContext rowContext) {
    this.folderField = folderField;
    this.folderNode = folderNode;
    this.originalValue.set(folderNode.getTextContent());
    this.validator = validator;
    this.parsingService = rowContext.parsingService();
    this.fileHelper = rowContext.fileHelper();
  }

  @Override
  public void focusGained(FocusEvent e) {
    // Related to ticket [TBE-3015]
    findFreshFolderNode(originalValue.get())
      .ifPresentOrElse(envFolderNode -> originalValue.set(envFolderNode.getTextContent()),
                       () -> originalValue.set(folderNode.getTextContent()));
  }

  @Override
  public void focusLost(FocusEvent e) {
    // Related to ticket [TBE-3015], [TBE-2726] and [TBE-2406]
    boolean isInvalidFolderName = !ValidationRule.FOLDER_NAME.getValidationFunction().apply(folderField.getText());
    boolean hasValidationErrors = ContainerUtil.exists(validator.getInvalidFields(), f -> f.equals(folderField));
    String actualNodeValue = originalValue.get();
    if (isInvalidFolderName || hasValidationErrors) {
      findFreshFolderNode(actualNodeValue).ifPresent(envFolderNode -> envFolderNode.setTextContent(actualNodeValue));
      folderField.setText(actualNodeValue);
      fileHelper.saveConfigDocument();
      return;
    }
    String newEnvFolderValue = folderField.getText();
    if (!originalValue.get().equals(newEnvFolderValue)) {
      if (!ContainerUtil.exists(validator.getInvalidFields(), f -> f.equals(folderField))) {
        Node currentFolderNode = findFreshFolderNode(actualNodeValue).orElse(folderNode);
        currentFolderNode.setTextContent(newEnvFolderValue);
        folderNode.setTextContent(newEnvFolderValue);
        if (!StringUtil.isEmptyOrSpaces(originalValue.get())) {
          fileHelper.renameEnvFolder(originalValue.get(), newEnvFolderValue);
        }
        originalValue.set(newEnvFolderValue);
        // Related to ticket [TBE-2957]
        fileHelper.saveConfigDocument();
      }
    }
    fileHelper.refreshEnvConfigs();
  }

  // Related to ticket [TBE-3015]
  private Optional<Node> findFreshFolderNode(final String folderValue) {
    if (parsingService.getDom() == null || parsingService.getDom().getDocumentElement() == null) {
      return Optional.empty();
    }
    Element actualDomStructure = parsingService.getDom().getDocumentElement();
    Node envParent = XMLUtil.findNodeByName(
      TestlumConfigurationTagNamesBundle.message("global.config.environments"),
      actualDomStructure,
      false);
    return XMLUtil.getChildElements(envParent)
      .stream()
      .map(element -> ((Node)element))
      .map(node -> node.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.env.folder")))
      .filter(node -> node.getTextContent().equals(folderValue))
      .findFirst();
  }

}
