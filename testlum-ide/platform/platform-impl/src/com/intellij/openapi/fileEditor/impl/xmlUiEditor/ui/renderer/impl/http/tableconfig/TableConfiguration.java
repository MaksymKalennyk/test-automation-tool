// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.renderer.impl.http.tableconfig;

/**
 * Configuration class that keeps metadata for table creation
 */
public class TableConfiguration {

  private static final String DEFAULT_KEY_COLUMN_NAME = "Name";
  private static final String DEFAULT_VALUE_COLUMN_NAME = "Data";
  private final String nodeType;
  private final String xmlKeyAttributeName;
  private final String xmlValueAttributeName;
  private final String keyColumnName;
  private final String valueColumnName;
  private final Class<?> renderedClass;

  public TableConfiguration(String nodeType,
                            String xmlKeyAttributeName,
                            String xmlValueAttributeName,
                            Class<?> renderedClass) {
    this(nodeType,
         xmlKeyAttributeName,
         xmlValueAttributeName,
         DEFAULT_KEY_COLUMN_NAME,
         DEFAULT_VALUE_COLUMN_NAME,
         renderedClass);
  }

  public TableConfiguration(String nodeType,
                            String xmlKeyAttributeName,
                            String xmlValueAttributeName,
                            String keyColumnName,
                            String valueColumnName,
                            Class<?> renderedClass) {
    this.nodeType = nodeType;
    this.xmlKeyAttributeName = xmlKeyAttributeName;
    this.xmlValueAttributeName = xmlValueAttributeName;
    this.keyColumnName = keyColumnName;
    this.valueColumnName = valueColumnName;
    this.renderedClass = renderedClass;
  }

  public Class<?> getRenderedClass() {
    return renderedClass;
  }

  public String getNodeName() {
    return nodeType;
  }

  public String getXmlValueAttributeName() {
    return xmlValueAttributeName;
  }

  public String getXmlKeyAttributeName() {
    return xmlKeyAttributeName;
  }

  public String getKeyColumnName() {
    return keyColumnName;
  }

  public String getValueColumnName() {
    return valueColumnName;
  }
}
