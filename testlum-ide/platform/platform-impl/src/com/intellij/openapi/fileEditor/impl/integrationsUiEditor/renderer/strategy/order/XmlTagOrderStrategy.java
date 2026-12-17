// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlTagOrderStrategy {

  private final Map<String, Integer> tagWeights = new HashMap<>();

  public XmlTagOrderStrategy(List<String> orderedTags) {
    for (int i = 0; i < orderedTags.size(); i++) {
      tagWeights.put(orderedTags.get(i), i);
    }
  }

  public int getWeight(String tagName) {
    return tagWeights.getOrDefault(tagName, Integer.MAX_VALUE);
  }

}
