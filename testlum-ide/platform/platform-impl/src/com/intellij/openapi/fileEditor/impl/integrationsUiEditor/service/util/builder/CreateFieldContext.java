// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder;

import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import org.w3c.dom.Node;

public class CreateFieldContext {
  private Node node;
  private String uiLabel;
  private String tagName;
  private boolean isAttribute;
  private ValidationRule[] validationRules;

  public CreateFieldContext() {}

  public CreateFieldContext(String uiLabel, String tagName, ValidationRule ... validationRules) {
    this.uiLabel = uiLabel;
    this.tagName = tagName;
    this.validationRules = validationRules;
  }

  public CreateFieldContext(String uiLabel, String tagName, boolean isAttribute, ValidationRule ... validationRules) {
    this(uiLabel, tagName, validationRules);
    this.isAttribute = isAttribute;
  }

  public CreateFieldContext(Node node, String uiLabel, String tagName, boolean isAttribute) {
    this(uiLabel, tagName, isAttribute);
    this.node = node;
  }

  public Node getNode() {
    return node;
  }

  public void setNode(Node node) {
    this.node = node;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public void setUiLabel(String uiLabel) {
    this.uiLabel = uiLabel;
  }

  public String getTagName() {
    return tagName;
  }

  public void setTagName(String tagName) {
    this.tagName = tagName;
  }

  public boolean isAttribute() {
    return isAttribute;
  }

  public void setAttribute(boolean attribute) {
    isAttribute = attribute;
  }

  public ValidationRule[] getValidationRules() {
    return validationRules;
  }

  public void setValidationRules(ValidationRule[] validationRules) {
    this.validationRules = validationRules;
  }
}

