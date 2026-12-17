// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.XmlNodePathBuilder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.hikari.HikariExpandStateService;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.builder.CreateFieldContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.OrderedXmlInserter;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigLabeledTextField;
import com.intellij.openapi.fileEditor.impl.shared.ui.ToggleSwitchButton;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIFieldUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.AUTO_COMMIT_TAG;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlConstants.HIKARI_TAG;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil.createRow;
import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil.HIKARI_ORDER_STRATEGY;

public class HikariPanelCreator {

  private static final List<CreateFieldContext> hikariFieldsContext = List.of(
    new CreateFieldContext("Connection Timeout",  "connectionTimeout",  ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Idle Timeout", "idleTimeout", ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Max Lifetime", "maxLifetime", ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Maximum Pool Size", "maximumPoolSize", ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Minimum Idle", "minimumIdle", ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER),
    new CreateFieldContext("Connection Init Sql", "connectionInitSql", ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Connection Test Query", "connectionTestQuery", ValidationRule.NOT_EMPTY),
    new CreateFieldContext("Pool Name", "poolName", ValidationRule.NOT_EMPTY)
  );

  private static final OrderedXmlInserter hikariNodesInserter = new OrderedXmlInserter(HIKARI_ORDER_STRATEGY);
  private final IntegrationsPreviewFileEditor fileEditor;

  public HikariPanelCreator(IntegrationsPreviewFileEditor fileEditor) {
    this.fileEditor = fileEditor;
  }

  public void buildHikariPanel(Node configNode, JBPanel<?> expandedPanel,
                               TextFieldValidator validator, String envFolderName) {
    JBPanel<?> hikariPanelWrapper = createHikariSection(configNode, validator, envFolderName);
    expandedPanel.add(hikariPanelWrapper);
  }

  public JBPanel<?> createHikariSection(Node configNode, TextFieldValidator validator, String envFolderName) {
    HikariExpandStateService expandStateService = ActiveProjectHolder.getActiveProject().getService(HikariExpandStateService.class);
    boolean isExpanded = expandStateService.getExpandedState(configNode,  envFolderName);
    JBPanel<?> expandedHikariPanel = buildHikariConfigPanel(configNode, validator, isExpanded);
    JBPanel<?> hikariPanel = createLabelHikariPanel(expandedHikariPanel, expandStateService, configNode, isExpanded, envFolderName);
    return composeHikariWrapperPanel(hikariPanel, expandedHikariPanel);
  }

  public JBPanel<?> buildHikariConfigPanel(Node configNode, TextFieldValidator validator, boolean isExpanded) {
    JBPanel<?> expandedHikariPanel = UiPanelUtil.createYAxisOpaquePanel();
    expandedHikariPanel.setVisible(isExpanded);
    fillHikariPanel(hikariFieldsContext, expandedHikariPanel, configNode, validator);
    addAutoCommitCheckbox(configNode, expandedHikariPanel);
    return expandedHikariPanel;
  }

  private JBPanel<?> createLabelHikariPanel(JBPanel<?> expandedHikariPanel,
                                            HikariExpandStateService expandStateService,
                                            Node nodeKey,
                                            boolean isExpanded,
                                            String envFolderName) {
    JBPanel<?> hikariPanel = UiPanelUtil.createContentWrapper();
    JBLabel hikariLabel = createHikariLabel(hikariPanel, isExpanded);
    attachExpandedListenerForHikariLabel(expandedHikariPanel, hikariLabel, expandStateService, nodeKey, envFolderName);
    return hikariPanel;
  }

  private JBPanel<?> composeHikariWrapperPanel(JBPanel<?> hikariPanel, JBPanel<?> expandedHikariPanel) {
    JBPanel<?> hikariPanelWrapper = UiPanelUtil.createContentWrapper();
    hikariPanelWrapper.add(hikariPanel, BorderLayout.NORTH);
    hikariPanelWrapper.add(expandedHikariPanel, BorderLayout.CENTER);
    return hikariPanelWrapper;
  }

  private void fillHikariPanel(List<CreateFieldContext> contexts, JBPanel<?> expandedHikariPanel, Node configNode, TextFieldValidator validator) {
    for (int i = 0; i < contexts.size(); i += 2) {
      ConfigLabeledTextField firstField = getRowFirstComponent(configNode, validator, i);
      Component uiComponent2 = getRowSecondComponent(configNode, validator, i);
      expandedHikariPanel.add(createRow(UiFieldCreator.buildConfigField(firstField), uiComponent2));
      expandedHikariPanel.add(Box.createVerticalStrut(15));
    }
  }

  private ConfigLabeledTextField getRowFirstComponent(Node configNode, TextFieldValidator validator, int i) {
    CreateFieldContext firstContext = AbstractUiBuildStrategy.getFieldContextWithNode(hikariFieldsContext, i, configNode);
    return createHikariField(firstContext, validator);
  }

  private Component getRowSecondComponent(Node configNode, TextFieldValidator validator, int i) {
    ConfigLabeledTextField secondField = getSecondField(configNode, validator, i);
    return (secondField != null) ? UiFieldCreator.buildConfigField(secondField) : Box.createHorizontalGlue();
  }

  private ConfigLabeledTextField getSecondField(Node configNode, TextFieldValidator validator, int i) {
    if (i + 1 < hikariFieldsContext.size()) {
      CreateFieldContext secondContext = AbstractUiBuildStrategy.getFieldContextWithNode(hikariFieldsContext, i + 1, configNode);
      return createHikariField(secondContext, validator);
    }
    return null;
  }

  private void addAutoCommitCheckbox(Node configNode, JBPanel<?> expandedHikariPanel) {
    ToggleSwitchButton autoCommitCheckbox = createAutoCommitCheckbox(configNode);
    JBLabel autoCommitLabel = new JBLabel(UI_LABEL_HIKARI_AUTO_COMMIT);
    expandedHikariPanel.add(createRow(autoCommitCheckbox, autoCommitLabel));
    expandedHikariPanel.add(Box.createVerticalStrut(15));
  }

  private void attachExpandedListenerForHikariLabel(JBPanel<?> expandedHikariPanel,
                                                    JBLabel hikariLabel,
                                                    HikariExpandStateService expandStateService,
                                                    Node integrationNode,
                                                    String envFolderName) {
    hikariLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        boolean expandedState = !expandedHikariPanel.isVisible();
        expandStateService.setExpandedState(integrationNode, expandedState, envFolderName);
        expandedHikariPanel.setVisible(expandedState);
        hikariLabel.setIcon(expandedState ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);
        SwingUtilities.invokeLater(() -> UiUtil.updatePanel(expandedHikariPanel));
      }
    });
  }

  private JBLabel createHikariLabel(JBPanel<?> hikariPanel, boolean isExpanded) {
    JBLabel hikariLabel = new JBLabel(UI_LABEL_HIKARI);
    hikariLabel.setFont(hikariLabel.getFont().deriveFont(Font.BOLD, 16));
    hikariLabel.setIcon(isExpanded ? AllIcons.General.ArrowUp : AllIcons.General.ArrowDown);
    hikariPanel.add(hikariLabel, BorderLayout.WEST);
    hikariPanel.setBorder(JBUI.Borders.emptyBottom(10));
    return hikariLabel;
  }

  private ToggleSwitchButton createAutoCommitCheckbox(Node configNode) {
    boolean autoCommitEnabled = fetchAutoCommitValue(configNode);
    ToggleSwitchButton autoCommitCheckbox = new ToggleSwitchButton(autoCommitEnabled);
    addListenerOnAutoCommitToggleButton(configNode, autoCommitCheckbox);
    return autoCommitCheckbox;
  }

  private boolean fetchAutoCommitValue(Node configNode) {
    if (configNode == null) {
      return false;
    }
    Node hikariNode = XMLUtil.findNodeByName(HIKARI_TAG, configNode, false);
    if (hikariNode == null) {
      return false;
    }
    Node autoCommitAttr = XMLUtil.findNodeByName(AUTO_COMMIT_TAG, hikariNode, false);
    return autoCommitAttr != null && Boolean.parseBoolean(autoCommitAttr.getTextContent());
  }

  private void addListenerOnAutoCommitToggleButton(Node parentNode, ToggleSwitchButton checkbox) {
    Consumer<Boolean> xmlConsumer = isSelected -> {
      Node liveConfigNode = XmlNodePathBuilder.resolveLiveNode(fileEditor.getDomDocument(), parentNode);
      if (liveConfigNode == null) {
        return;
      }
      Node hikariNode = XMLUtil.getExistingNode(liveConfigNode, HIKARI_TAG);
      XMLUtil.getExistingNode(hikariNode, AUTO_COMMIT_TAG).setTextContent(String.valueOf(checkbox.isSelected()));
    };
    UiToggleCreator.setToggleListener(checkbox, xmlConsumer);
  }

  private ConfigLabeledTextField createHikariField(CreateFieldContext createContext, TextFieldValidator validator) {
    if (createContext == null) {
      return null;
    }
    ConfigLabeledTextField field = UiFieldCreator.createFieldFromContext(createContext, validator);
    addChangeListenerForHikariProperty(createContext.getNode(), createContext.getTagName(), field);
    return field;
  }

  private void addChangeListenerForHikariProperty(Node configNode, String propertyName, ConfigLabeledTextField field) {
    UIFieldUtil.addChangeListener(field, configNode, injectedValue ->
      IntegrationsXmlUtil.setHikariNodeWithValueInOrder(configNode, propertyName, injectedValue, hikariNodesInserter, fileEditor));
  }
}