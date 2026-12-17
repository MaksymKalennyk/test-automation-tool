// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.producer;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.dnd.XmlTreeTransferHandler;
import org.w3c.dom.Element;

import java.util.Optional;

/**
 * Is responsible for creation of a default XML structure for a tag which is populated in
 * {@link XmlTreeTransferHandler#convertTagToUiNode} during DnD operation
 * and added to proper scenario file as a result
 */
public interface TagStructureProducer {

  String DEFAULT_ALIAS = "DEFAULT";

  String produceDefaultTagStructure(Element xmlNode, Optional<String> defaultIntegrationAlias);
}
