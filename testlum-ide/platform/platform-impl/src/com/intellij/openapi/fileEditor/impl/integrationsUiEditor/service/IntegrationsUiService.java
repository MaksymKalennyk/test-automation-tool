// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.IntegrationRendererFactory;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.IntegrationPanelCreationContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.IntegrationsMenuCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.TagUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.factory.IntegrationTagModifierFactory;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.layout.VerticalFlowLayout;
import com.intellij.ui.SearchTextField;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import java.util.stream.IntStream;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;

public class IntegrationsUiService {

  private final IntegrationsSearchService searchService;
  private final IntegrationsPreviewFileEditor fileEditor;
  private JBPanel<?> mainIntegrationsPanel;

  public IntegrationsUiService(IntegrationsPreviewFileEditor fileEditor) {
    initUiPanel();
    this.searchService = new IntegrationsSearchService(mainIntegrationsPanel);
    this.fileEditor = fileEditor;
  }

  private void initUiPanel() {
    this.mainIntegrationsPanel = new JBPanel<>(new BorderLayout(5, 0));
    mainIntegrationsPanel.setBorder(JBUI.Borders.empty(15, 25));
    mainIntegrationsPanel.putClientProperty(MAIN_CONFIG_PANEL_KEY, MAIN_CONFIG_PANEL_VALUE);
  }

  public JBPanel<?> createEditorIntegrationsPanel(RestoredPanelStateHolder stateHolder) {
    ConfigurationsListPanel allIntegrationsCentralPanel = new ConfigurationsListPanel(new VerticalFlowLayout(10, 0));
    JBPanel<?> integrationHeaderPanel = createIntegrationHeaderPanel(allIntegrationsCentralPanel, stateHolder);
    UiPanelUtil.composeWrapperPanel(mainIntegrationsPanel, integrationHeaderPanel, allIntegrationsCentralPanel);
    createIntegrationPanelsFromNodes(stateHolder, allIntegrationsCentralPanel);
    return mainIntegrationsPanel;
  }

  private void createIntegrationPanelsFromNodes(RestoredPanelStateHolder stateHolder, ConfigurationsListPanel allIntegrationsCentralPanel) {
    Document domDocument = fileEditor.getDomDocument();
    Element rootElement = domDocument.getDocumentElement();
    NodeList integrationNodes = rootElement.getChildNodes();
    IntStream.range(0, integrationNodes.getLength())
      .mapToObj(integrationNodes::item)
      .forEach(integrationNode -> createPanelForIntegrationNode(stateHolder, allIntegrationsCentralPanel, integrationNode));
  }

  private void createPanelForIntegrationNode(RestoredPanelStateHolder stateHolder, ConfigurationsListPanel allIntegrationsCentralPanel, Node integrationNode) {
    UiTagSelectable integrationTag = TagUtil.getTagByIntegrationNodeName(integrationNode);
    if (integrationTag != null) {
      addIntegrationPanel(integrationTag, stateHolder, allIntegrationsCentralPanel, integrationNode, false);
    }
  }

  private static IntegrationPanelCreationContext composeCreatePanelContext(JBPanel<?> allIntegrationsCentralPanel,
                                                                           Node integrationNode, AbstractIntegrationRenderer<?> renderer,
                                                                           UiTagSelectable integrationTag) {
    return new IntegrationPanelCreationContext(renderer, allIntegrationsCentralPanel, integrationTag, integrationNode);
  }

  private JBPanel<?> createIntegrationHeaderPanel(JBPanel<?> allIntegrationsCentralPanel, RestoredPanelStateHolder stateHolder) {
    JBPanel<?> integrationsHeaderPanel = new JBPanel<>();
    integrationsHeaderPanel.setLayout(new BoxLayout(integrationsHeaderPanel, BoxLayout.Y_AXIS));
    createSearchField(allIntegrationsCentralPanel, integrationsHeaderPanel);
    createAddIntegrationButton(allIntegrationsCentralPanel, stateHolder, integrationsHeaderPanel);
    return integrationsHeaderPanel;
  }

  private void createAddIntegrationButton(JBPanel<?> allIntegrationsCentralPanel, RestoredPanelStateHolder stateHolder,
                                          JBPanel<?> integrationsHeaderPanel) {
    JBLabel addIntegrationLabel = UiPanelCreator.createAddIntegrationLabel();
    attachAddIntegrationListener(allIntegrationsCentralPanel, stateHolder, addIntegrationLabel);
    integrationsHeaderPanel.add(addIntegrationLabel);
    integrationsHeaderPanel.add(Box.createVerticalStrut(15));
  }

  private void createSearchField(JBPanel<?> allIntegrationsCentralPanel, JBPanel<?> integrationsHeaderPanel) {
    SearchTextField searchIntegrationField = searchService.initSearchField(allIntegrationsCentralPanel);
    searchIntegrationField.setAlignmentX(Component.LEFT_ALIGNMENT);
    integrationsHeaderPanel.add(searchIntegrationField);
    integrationsHeaderPanel.add(Box.createVerticalStrut(15));
  }

  private void attachAddIntegrationListener(JBPanel<?> allIntegrationsCentralPanel, RestoredPanelStateHolder stateHolder, JBLabel addIntegrationLabel) {
    addIntegrationLabel.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        IntegrationsMenuCreator.showPopup(addIntegrationLabel, selectedItem ->
          createIntegrationPanelAction(selectedItem, stateHolder, allIntegrationsCentralPanel));
      }
    });
  }

  private void createIntegrationPanelAction(UiTagSelectable selectedItem, RestoredPanelStateHolder stateHolder, 
                                            JBPanel<?> allIntegrationsCentralPanel) {
    Class<?> tagClass = ((Enum<?>)selectedItem).getDeclaringClass();
    getModifier(selectedItem, tagClass).ifPresent(modifier -> {
      fileEditor.getScheduler().setInternalDocumentUpdate(true);
      try {
        Node integrationNode = modifier.getExistingIntegrationTagNode();
        addIntegrationPanel(selectedItem, stateHolder, allIntegrationsCentralPanel, integrationNode, true);
      } finally {
        fileEditor.getScheduler().setInternalDocumentUpdate(false);
      }
    });
  }

  private void addIntegrationPanel(UiTagSelectable selectedItem, RestoredPanelStateHolder stateHolder, JBPanel<?> allIntegrationsCentralPanel,
                                   Node integrationNode, boolean highlight) {
    IntegrationRendererFactory.getRenderer(selectedItem.getClass(), selectedItem, fileEditor, stateHolder).ifPresent(renderer -> {
      IntegrationPanelCreationContext
        context = composeCreatePanelContext(allIntegrationsCentralPanel, integrationNode, renderer, selectedItem);
      IntegrationRendererFactory.addIntegrationConfig(context, highlight, stateHolder);
    });
  }

  private Optional<AbstractIntegrationTagModifier<?>> getModifier(UiTagSelectable selectedItem, Class<?> tagClass) {
    return IntegrationTagModifierFactory.getModifier(tagClass, selectedItem, fileEditor);
  }

  public void disposePanel() {
    mainIntegrationsPanel.removeAll();
    mainIntegrationsPanel.revalidate();
    mainIntegrationsPanel.repaint();
  }

}
