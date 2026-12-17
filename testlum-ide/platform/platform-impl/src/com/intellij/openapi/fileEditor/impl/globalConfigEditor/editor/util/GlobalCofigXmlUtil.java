// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.stream.IntStream;

public final class GlobalCofigXmlUtil {

  public static boolean isTagNameUnique(Node tagNameNode, JTextComponent tagNameTextField, ParsingService parsingService) {
    String newValue = tagNameTextField.getText();
    return XMLUtil.findNodesByName(
        TestlumConfigurationTagNamesBundle.message("global.config.tag"),
        parsingService.getDom().getDocumentElement(),
        true
      ).stream()
      .map(tagElement -> tagElement.getAttributes()
        .getNamedItem(TestlumConfigurationTagNamesBundle.message("global.config.name")))
      .filter(nameAttr -> nameAttr != null && nameAttr != tagNameNode)
      .noneMatch(nameAttr -> nameAttr.getTextContent().equals(newValue));
  }
}
