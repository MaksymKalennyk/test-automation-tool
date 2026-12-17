// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

import org.w3c.dom.Element;
import org.w3c.dom.Node;

import java.util.List;

public interface ConditionalTableParamBuilder {

  boolean shouldHandle(boolean isHeader, boolean isQueryParam);

  void handleInsertion(Node elementToBeInserted, Node parentNode, List<Node> tableParams, Node parent);
}
