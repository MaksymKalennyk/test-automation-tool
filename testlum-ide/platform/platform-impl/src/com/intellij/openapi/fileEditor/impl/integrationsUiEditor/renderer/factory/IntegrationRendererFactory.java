// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.collector.IntegrationFileNodesCollector;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsUiUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsXmlUtil;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.factory.IntegrationTagModifierFactory;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.producer.TagProducerHolder;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigurationsListPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.components.JBPanel;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.Container;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class IntegrationRendererFactory {

  private static Map<Class<?>, Function<RendererContext<?>, AbstractIntegrationRenderer<?>>> RENDERER_FACTORIES = new HashMap<>();

  static {
    registerRenderer(DatabaseTag.class, DatabaseRenderer::new);
    registerRenderer(ApiTag.class, ApiRenderer::new);
    registerRenderer(AiTag.class, AiRenderer::new);
    registerRenderer(QueueTag.class, QueueRenderer::new);
    registerRenderer(MessagingTag.class, MessagingRenderer::new);
    registerRenderer(AwsTag.class, AwsRenderer::new);
    registerRenderer(SearchingTag.class, SearchingRenderer::new);
  }

  public static Optional<AbstractIntegrationRenderer<?>> getRenderer(Class<?> tagClas, UiTagSelectable tag, IntegrationsPreviewFileEditor editor,
                                                                     RestoredPanelStateHolder stateHolder) {
    return IntegrationTagModifierFactory.getModifier(tagClas, tag, editor)
      .flatMap(modifier -> getRendererFactory(tagClas)
        .map(factory -> factory.apply(
          new RendererContext((Enum)tag, editor, modifier, stateHolder)
        ))
      );
  }

  private static Optional<Function<RendererContext<?>, AbstractIntegrationRenderer<?>>> getRendererFactory(Class<?> tagClas) {
    return Optional.ofNullable(RENDERER_FACTORIES.get(tagClas));
  }

  private static <T extends Enum<T> & UiTagSelectable> void registerRenderer(Class<T> key,
                                                                Function<RendererContext<T>,
                                                                AbstractIntegrationRenderer<T>> factory) {
    RENDERER_FACTORIES.put(key, context -> factory.apply((RendererContext<T>)context));
  }

  public static void addIntegrationConfig(IntegrationPanelCreationContext panelCreateContext,
                                          boolean highlightPanel,
                                          RestoredPanelStateHolder stateHolder) {
    JBPanel<?> generalIntegrationPanel = getGeneralIntegrationPanelForTag(panelCreateContext);
    UiPanelUtil.findIntegrationsListPanel(generalIntegrationPanel).ifPresent(configListPanel ->
                      createPanelsForConfigNodes(panelCreateContext, highlightPanel, configListPanel, generalIntegrationPanel, stateHolder));
   restorePanelsState(panelCreateContext.integrationsListPanel(), stateHolder);
  }

  private static void createPanelsForConfigNodes(IntegrationPanelCreationContext panelCreateContext, boolean highlightPanel,
                                                 JComponent configListPanel, JBPanel<?> generalIntegrationPanel,
                                                 RestoredPanelStateHolder stateHolder) {
    if (highlightPanel) {
      Node newNode = IntegrationsXmlUtil.createNewConfigNode(panelCreateContext.integrationNode(), panelCreateContext.integrationTag());
      TagProducerHolder.setDefaultsForNode(panelCreateContext.integrationTag(), newNode);
      createNewConfigPanel(panelCreateContext, true, configListPanel, newNode, generalIntegrationPanel);
      stateHolder.toggleGeneralPanelExpandedState(panelCreateContext.integrationTag(), true);
      panelCreateContext.renderer().flushDocumentWithPsiUpdate();
    } else {
      String xmlConfigName = panelCreateContext.integrationTag().getConfigXmlName();
      List<Node> configNodes = XMLUtil.findNodesByName(xmlConfigName, panelCreateContext.integrationNode(), false);
      configNodes.forEach(configNode ->
                            createNewConfigPanel(panelCreateContext, false, configListPanel, configNode, generalIntegrationPanel));
      revalidateAllLocatorFields(panelCreateContext.integrationsListPanel());
    }
  }

  public static void revalidateAllLocatorFields(final Container container) {
    SwingUtilities.invokeLater(() -> {
      IntegrationsUiUtil.collectConfigAliasesFromContainer(container)
        .forEach(ValidatorUtil::revalidateComponent);
    });
  }

  private static void createNewConfigPanel(IntegrationPanelCreationContext panelCreateContext, boolean highlightPanel,
                                           JComponent configListPanel, Node configNode,
                                           JBPanel<?> generalIntegrationPanel) {
    JBPanel<?> newIntegrationPanel = panelCreateContext.renderer().createIntegrationPanel(configNode);
    configListPanel.add(newIntegrationPanel);
    if (highlightPanel) {
      highlightPanel(generalIntegrationPanel, newIntegrationPanel);
    }
  }

  private static void highlightPanel(JBPanel<?> generalIntegrationPanel, JBPanel<?> newIntegrationPanel) {
    UiPanelUtil.toggleGeneralPanel(generalIntegrationPanel, true);
    UiPanelUtil.highlightAddedPanel(generalIntegrationPanel, newIntegrationPanel);
  }

  private static void restorePanelsState(JBPanel<?> allIntegrationsCentralPanel, RestoredPanelStateHolder stateHolder) {
    if (allIntegrationsCentralPanel instanceof ConfigurationsListPanel listPanel) {
      PanelStateRestorer.restoreExpandedPanelState(listPanel, stateHolder);
    }
  }

  private static JBPanel<?> getGeneralIntegrationPanelForTag(IntegrationPanelCreationContext context) {
    return UiPanelUtil.findIntegrationPanel(context.integrationsListPanel(), context.integrationTag())
      .filter(component -> component instanceof JBPanel<?>)
      .map(JBPanel.class::cast)
      .orElseGet(() -> UiPanelCreator.createGeneralIntegrationPanel(context));
  }
}
