// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createRow;

public class UiToggleCreator {

  public static ToggleSwitchButton createSwitchButtonLabeledRow(JBPanel<?> expandedIntegrationPanel, boolean defaultValue, String label, Consumer<ToggleSwitchButton>... toggleButtonConsumers) {
    ToggleSwitchButton checkbox = new ToggleSwitchButton(defaultValue);
    JBLabel jLabel = new JBLabel(label);
    expandedIntegrationPanel.add(createRow(checkbox, jLabel));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
    return checkbox;
  }

  public static ToggleSwitchButton createSwitchButtonLabeledRow(CreateFieldContext context, JBPanel<?> expandedIntegrationPanel,
                                                                boolean defaultValue, IntegrationsPreviewFileEditor editor) {
    ToggleSwitchButton checkbox = new ToggleSwitchButton(defaultValue);
    addListenerOnToggleButton(context, checkbox, editor);
    JBLabel jLabel = new JBLabel(context.getUiLabel());
    expandedIntegrationPanel.add(createRow(checkbox, jLabel));
    expandedIntegrationPanel.add(Box.createVerticalStrut(15));
    return checkbox;
  }

  public static void addListenerOnToggleButton(CreateFieldContext context, ToggleSwitchButton checkbox, IntegrationsPreviewFileEditor editor) {
    Consumer<Boolean> xmlConsumer = IntegrationsXmlUtil.getXmlConsumer(getLiveNode(context, editor), context.getTagName(), context.isAttribute());
    xmlConsumer.accept(checkbox.isSelected());
    setToggleListener(checkbox, xmlConsumer);
  }

  private static Supplier<Node> getLiveNode(CreateFieldContext context, IntegrationsPreviewFileEditor editor) {
    return () -> {
      Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(editor.getDomDocument(), context.getNode());
      if (liveConfigNode == null) {
        return context.getNode();
      }
      return liveConfigNode;
    };
  }

  public static void setToggleListener(ToggleSwitchButton checkbox, Consumer<Boolean> ... clickActions) {
    checkbox.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        checkbox.setSelected(!checkbox.isSelected());
        Arrays.stream(clickActions).forEach(clickAction -> clickAction.accept(checkbox.isSelected()));
      }
    });
  }

}
