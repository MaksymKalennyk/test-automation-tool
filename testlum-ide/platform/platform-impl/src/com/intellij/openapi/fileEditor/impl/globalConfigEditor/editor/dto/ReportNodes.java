// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.dto;

import org.w3c.dom.Node;

public record ReportNodes(
  Node projectNameNode,
  Node onlyFailedNode,
  Node htmlEnabledNode,
  Node mongoHostNode,
  Node mongoPortNode,
  Node klovUrlNode,
  Node klovEnabledNode
) {}


