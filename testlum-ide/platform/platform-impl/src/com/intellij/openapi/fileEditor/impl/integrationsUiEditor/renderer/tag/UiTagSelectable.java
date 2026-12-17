// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.order.XmlTagOrderStrategy;

import javax.swing.*;

public interface UiTagSelectable {

  String getUiLabel();

  String getIntegrationXmlName();

  String getConfigXmlName();

  String[] getScenarioTagNames();

  Icon getIcon();

  XmlTagOrderStrategy getStrategy();

  String getDefaultAliasPrefix();
}
