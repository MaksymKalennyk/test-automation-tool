// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer;

import com.intellij.icons.AllIcons;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel.IntegrationHeaderComponent;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.component.panel.IntegrationHeaderDependencies;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.RestoredPanelStateHolder;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.dialog.ChangeAliasDialogRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.EmptyUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.service.util.creator.UiPanelCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.factory.IntegrationTagModifierFactory;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.shared.ui.ConfigRoundedPanel;
import com.intellij.openapi.fileEditor.impl.shared.util.ValidatorUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.UIUtils;
import com.intellij.ui.components.*;
import org.w3c.dom.Node;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Optional;

import static com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util.IntegrationsConstants.*;

public abstract class AbstractIntegrationRenderer<T extends Enum<T> & UiTagSelectable> {

  protected final T integrationTagType;
  protected final IntegrationsPreviewFileEditor fileEditor;
  protected final AbstractIntegrationTagModifier<T> tagModifier;
  protected final ChangeAliasDialogRenderer changeAliasDialogRenderer;
  protected final TextFieldValidator validator;
  private final RestoredPanelStateHolder stateHolder;
  private ConfigRoundedPanel generalIntegrationsPanel;

  protected AbstractIntegrationRenderer(final RendererContext<T> rendererContext) {
    this.integrationTagType = rendererContext.tag();
    this.fileEditor = rendererContext.editor();
    this.tagModifier = rendererContext.tagModifier();
    this.changeAliasDialogRenderer = new ChangeAliasDialogRenderer(fileEditor.getFile(), this);
    this.stateHolder = rendererContext.restoredPanelStateHolder();
    this.validator = ValidatorUtil.createTextFieldValidator();
  }

  protected abstract Map<T, AbstractUiBuildStrategy> getUiBuildStrategies();

  public JBPanel<?> createGeneralIntegrationPanel(Node integrationNode, JBPanel<?> allIntegrationsCentralPanel) {
    generalIntegrationsPanel = UiPanelCreator.buildGeneralIntegrationWrapperPanel(
      allIntegrationsCentralPanel, integrationTagType, integrationNode);
    JBPanel<?> generalIntegrationExpandedPanel = buildExpandedGeneralIntegrationPanel();
    JBPanel<?> integrationRightPanel = createGeneralIntegrationRightPanel(generalIntegrationExpandedPanel, generalIntegrationsPanel);
    JBPanel<?> generalIntegrationPanel = createGeneralIntegrationCollapsedPanel(integrationRightPanel);
    UiPanelUtil.composeWrapperPanel(generalIntegrationsPanel, generalIntegrationPanel, generalIntegrationExpandedPanel);
    return generalIntegrationsPanel;
  }

  private JBPanel<?> createGeneralIntegrationCollapsedPanel(JBPanel<?> integrationRightPanel) {
    JBLabel integrationTitle = createIntegrationTitle();
    return UiPanelCreator.composeGeneralIntegrationPanel(integrationTitle, integrationRightPanel);
  }

  private JBPanel<?> createGeneralIntegrationRightPanel(final JBPanel<?> generalIntegrationExpandedPanel,
                                                        final ConfigRoundedPanel generalIntegrationWrapperPanel) {
    JBLabel viewAllLabel = ActionLinkUtil.createGeneralExpandLink(
      generalIntegrationExpandedPanel, VIEW_ALL_CONFIGURATIONS_LABEL, HIDE_ALL_CONFIGURATIONS_LABEL,
      integrationTagType, stateHolder);
    ActionLink removeIntegrationLink = ActionLinkUtil.createRemovePanelActionLink(AllIcons.Testlum.Icons.Trash,
                                         getRemoveDialogLink(generalIntegrationWrapperPanel));
    return UiPanelCreator.composeGeneralIntegrationRightPanel(viewAllLabel, removeIntegrationLink);
  }

  private Runnable getRemoveDialogLink(ConfigRoundedPanel generalIntegrationWrapperPanel) {
    return () -> changeAliasDialogRenderer.showRemoveGeneralIntegrationDialog(
      generalIntegrationWrapperPanel, integrationTagType, stateHolder, fileEditor);
  }

  private JBLabel createIntegrationTitle() {
    JBLabel integrationTitle = new JBLabel(getGeneralIntegrationPanelTitle());
    integrationTitle.setIcon(getGeneralIntegrationPanelIcon());
    return integrationTitle;
  }

  public JBPanel<?> buildExpandedGeneralIntegrationPanel() {
    JBPanel<?> expandedPanel = UiPanelCreator.createGeneralIntegrationExpandedPanel();
    JBPanel<?> addConfigButtonPanel = UiPanelCreator.createAddConfigButtonPanel();
    JBPanel<?> configurationsListPanel = UiPanelCreator.createConfigurationsListPanel();
    attachAddConfigAction(addConfigButtonPanel, configurationsListPanel, expandedPanel);
    UiPanelUtil.composeWrapperPanel(expandedPanel, addConfigButtonPanel, configurationsListPanel);
    return expandedPanel;
  }

  private void attachAddConfigAction(JBPanel<?> addConfigButtonPanel, JBPanel<?> configurationsListPanel, JBPanel<?> expandedPanel) {
    IntegrationTagModifierFactory.getModifier(integrationTagType.getClass(), integrationTagType, fileEditor)
      .ifPresent(modifier ->
        setMouseListenerOnAddingConfig(addConfigButtonPanel, configurationsListPanel, expandedPanel, modifier));
  }

  private void setMouseListenerOnAddingConfig(JBPanel<?> addConfigButtonPanel, JBPanel<?> configurationsListPanel,
                                              JBPanel<?> expandedPanel, AbstractIntegrationTagModifier<?> modifier) {
    Optional.ofNullable(UIUtils.findComponentWithClientProperty(addConfigButtonPanel, CONFIG_BUTTON_KEY, ADD_CONFIG_BUTTON_VALUE))
      .ifPresent(addLabel -> addLabel.addMouseListener(
        UiPanelCreator.attachListenerOnAddConfigButton(configurationsListPanel, expandedPanel, modifier,
                                                       integrationTagType, this::createIntegrationPanel)));
  }

  public JBPanel<?> createIntegrationPanel(Node configNode) {
    ConfigRoundedPanel integrationPanelWrapper = UiPanelUtil.createConfigRoundedPanel();
    JBPanel<?> integrationPanel = UiPanelUtil.createListPanelWithBottomPadding();
    IntegrationHeaderComponent headerComponent = createCollapsedRowIntegrationPanel(configNode);
    integrationPanelWrapper.add(headerComponent.getExpandedPanel(), BorderLayout.CENTER);
    integrationPanel.add(headerComponent.getHeaderRow());
    addAdditionalHeaderRows(integrationPanel, configNode);
    integrationPanelWrapper.add(integrationPanel, BorderLayout.NORTH);
    return integrationPanelWrapper;
  }

  protected void addAdditionalHeaderRows(JBPanel<?> integrationPanel, Node configNode) {
    // Hook method, no default ops
  }

  protected IntegrationHeaderComponent createCollapsedRowIntegrationPanel(Node configNode) {
    AbstractUiBuildStrategy strategy = getUiBuildStrategies()
      .getOrDefault(integrationTagType, new EmptyUiBuildStrategy(tagModifier, validator));
    IntegrationHeaderDependencies dependencies = new IntegrationHeaderDependencies(
      integrationTagType,
      strategy,
      validator,
      stateHolder,
      changeAliasDialogRenderer,
      fileEditor
    );
    JBPanel<?> expandedPanel = buildExpandedIntegrationPanel(configNode);
    return new IntegrationHeaderComponent(configNode, dependencies, expandedPanel);
  }

  public void flushDocumentWithPsiUpdate() {
    fileEditor.flushDocumentWithPsiUpdate();
  }

  protected JBPanel<?> buildExpandedIntegrationPanel(Node configNode) {
    JBPanel<?> expandedIntegrationPanel = getUiBuildStrategies()
      .getOrDefault(integrationTagType, new EmptyUiBuildStrategy(tagModifier, validator)).buildSpecificUi(configNode);
    expandedIntegrationPanel.setVisible(false);
    return expandedIntegrationPanel;
  }

  private String getGeneralIntegrationPanelTitle() {
    return integrationTagType.getUiLabel();
  }

  protected Icon getGeneralIntegrationPanelIcon() {
    return integrationTagType.getIcon();
  }

  public IntegrationsPreviewFileEditor getFileEditor() {
    return fileEditor;
  }

  public ConfigRoundedPanel getGeneralIntegrationsPanel() {
    return generalIntegrationsPanel;
  }
}
