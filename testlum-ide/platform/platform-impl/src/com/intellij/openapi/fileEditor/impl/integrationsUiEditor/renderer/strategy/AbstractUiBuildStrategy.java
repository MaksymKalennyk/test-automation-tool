// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ArrayUtil;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiFieldCreator.createFieldWithListener;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createRow;

public abstract class AbstractUiBuildStrategy {

  protected final AbstractIntegrationTagModifier<?> xmlModifier;
  protected final TextFieldValidator validator;

  protected AbstractUiBuildStrategy(AbstractIntegrationTagModifier<?> xmlModifier, TextFieldValidator validator) {
    this.xmlModifier = xmlModifier;
    this.validator = validator;
  }

  public abstract JBPanel<?> buildSpecificUi(Node configNode);

  public void fillPanel(List<CreateFieldContext> contexts, JBPanel<?> panel, Node node) {
    for (int i = 0; i < contexts.size(); i += 2) {
      JComponent leftRowComponent = getLeftRowComponent(contexts, node, i);
      Component rightRowComponent = getRightRowComponent(contexts, node, i);
      panel.add(createRow(leftRowComponent, rightRowComponent));
      panel.add(Box.createVerticalStrut(15));
    }
  }

  private JComponent getLeftRowComponent(List<CreateFieldContext> contexts, Node node, int i) {
    CreateFieldContext leftComponentContext = getFieldContextWithNode(contexts, i, node);
    boolean leftComponentRemoveInEmpty = getIfNodeShouldBeRemoveOnEmptyState(leftComponentContext);
    return createFieldWithListener(leftComponentContext, xmlModifier, validator, leftComponentRemoveInEmpty);
  }

  private Component getRightRowComponent(List<CreateFieldContext> contexts, Node node, int i) {
    Component rightRowComponent = Box.createHorizontalGlue();
    if (i + 1 < contexts.size()) {
      CreateFieldContext rightComponentContext = getFieldContextWithNode(contexts, i + 1, node);
      boolean rightComponentRemoveInEmpty = getIfNodeShouldBeRemoveOnEmptyState(rightComponentContext);
      rightRowComponent = createFieldWithListener(rightComponentContext, xmlModifier, validator, rightComponentRemoveInEmpty);
    }
    return rightRowComponent;
  }

  private boolean getIfNodeShouldBeRemoveOnEmptyState(CreateFieldContext context) {
    return !ArrayUtil.contains(ValidationRule.NOT_EMPTY, context.getValidationRules());
  }

  public static CreateFieldContext getFieldContextWithNode(List<CreateFieldContext> contexts, int componentIdx, Node node) {
    CreateFieldContext context = contexts.get(componentIdx);
    context.setNode(node);
    return context;
  }
}
