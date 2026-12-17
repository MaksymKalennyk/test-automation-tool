// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.service;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.codeInsight.daemon.impl.DaemonCodeAnalyzerEx;
import com.intellij.codeInsight.daemon.impl.HighlightInfo;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigTag;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator.DynamicRowCreator;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.dto.ReportNodes;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.*;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.enums.NodeType;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.creator.SectionCreator;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.control.PanelStateRestorer;
import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiPanelUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.DocumentWriteService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.XmlParsingErrorPanel;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import com.intellij.ui.components.*;
import com.intellij.util.containers.ContainerUtil;
import org.apache.commons.lang3.StringUtils;
import org.w3c.dom.*;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class GlobalConfigEditorUiService {

  private static final Pattern NOT_COMPLETE_CONTENT_PATTERN = Pattern.compile("^The content of element '.*?' is not complete\\.");
  private static final Pattern INVALID_CONTENT_FOUND_PATTERN =
    Pattern.compile("^Invalid content was found starting with element .* One of .* is expected\\.");

  private final GlobalConfigContext editorContext;
  private final JBScrollPane mainScrollPane;
  private final ParsingService parsingService;
  private final GlobalConfigFileHelper fileHelper;
  private final DynamicRowCreator dynamicRowCreator;
  private final Disposable disposable = Disposer.newDisposable();
  private final TextFieldValidator VALIDATOR = new TextFieldValidator(disposable);

  public GlobalConfigEditorUiService(GlobalConfigContext editorContext, JBScrollPane mainScrollPane, ParsingService parsingService, DocumentWriteService documentWriteService) {
    this.editorContext = editorContext;
    this.mainScrollPane = mainScrollPane;
    this.parsingService = parsingService;
    this.fileHelper = new GlobalConfigFileHelper(editorContext, documentWriteService, parsingService);
    this.dynamicRowCreator = new DynamicRowCreator(fileHelper, parsingService, editorContext);
  }

  public void initView() {
    List<String> errors = getErrorMessages();
    for (String error: errors) {
      if (error != null && (NOT_COMPLETE_CONTENT_PATTERN.matcher(error).find() || INVALID_CONTENT_FOUND_PATTERN.matcher(error).find())) {
        showErrorPanel(error);
        return;
      }
    }
    createUIFromDocument();
  }

  public GlobalConfigContext getEditorContext() {
    return editorContext;
  }

  public JBScrollPane getMainScrollPane() {
    return mainScrollPane;
  }

  public void disposePanel() {
    mainScrollPane.getViewport().removeAll();
    mainScrollPane.revalidate();
    mainScrollPane.repaint();
  }

  public void createUIFromDocument() {
    if (parsingService.getDom() != null) {
      createMainPanel();
    }
  }

  private void createMainPanel() {
    JBPanel<?> mainPanel = PanelUiHelper.createMainPanel();
    GridBagConstraints gbc = PanelUiHelper.createMainPanelConstraints();

    Element elem = parsingService.getDom().getDocumentElement();

    PanelUiHelper.addComponentWithVerticalStrut(gbc, mainPanel, createGeneralSettingsPanel(elem));
    PanelUiHelper.addComponentWithVerticalStrut(gbc, mainPanel, createRunScenariosByTagPanel(elem));
    PanelUiHelper.addComponentWithVerticalStrut(gbc, mainPanel, createReportPanel(elem));
    PanelUiHelper.addComponentWithVerticalStrut(gbc, mainPanel, createEnvironmentsPanel(elem));
    gbc.gridy++;
    mainPanel.add(createVaultPanel(elem), gbc);

    gbc.weighty = 1.0;
    gbc.gridy++;
    JPanel emptyPanel = new JPanel();
    emptyPanel.setOpaque(false);
    mainPanel.add(emptyPanel, gbc);

    mainScrollPane.setViewportView(mainPanel);

    PanelStateRestorer.restoreExpandedPanelState(mainPanel, editorContext.getRestoredPanelStateHolder());
  }

  private JBPanel<?> createGeneralSettingsPanel(Element elem) {
    JBPanel<?> generalSettingsContent = PanelUiHelper.createBoxLayoutYAxisPanel();
    generalSettingsContent.setAlignmentX(Component.LEFT_ALIGNMENT);
    generalSettingsContent.add(Box.createVerticalStrut(UiConstants.FIELD_SPACING));

    JBPanel<?> parallelAndStopFailureRow = PanelUiHelper.createGeneralSettingsRow();
    PanelUiHelper.fillParallelAndStopFailureRow(parallelAndStopFailureRow, elem);

    JBPanel<?> stopInvalidAndDelayRow = PanelUiHelper.createGeneralSettingsRow();
    PanelUiHelper.fillStopInvalidAndDelayRow(stopInvalidAndDelayRow,  elem);

    generalSettingsContent.add(parallelAndStopFailureRow);
    generalSettingsContent.add(Box.createVerticalStrut(UiConstants.FIELD_SPACING));
    generalSettingsContent.add(stopInvalidAndDelayRow);
    return SectionCreator
      .createSection(TestlumConfigurationUiLabelsBundle.message("global.config.general.settings"),
                     null, generalSettingsContent, parsingService.getDom(), editorContext.getRestoredPanelStateHolder(), GlobalConfigTag.GENERAL_SETTINGS);
  }

  private JBPanel<?> createRunScenariosByTagPanel(Element elem) {
    JBPanel<?> runScenarioByTagContent = PanelUiHelper.createBoxLayoutYAxisPanel();

    Map<JBPanel<?>, JLabel> dynamicRowsMap = new HashMap<>();

    Node runScenarioByTagNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.run.scenarios.by.tag"),
                                                      elem, false);
    NodeList tags = runScenarioByTagNode.getChildNodes();
    for (int i = 0; i < tags.getLength(); i++) {
      Node tag = tags.item(i);
      if (tag.getNodeType() == Node.ELEMENT_NODE &&
      TestlumConfigurationTagNamesBundle.message("global.config.tag").equals(tag.getNodeName())) {
        dynamicRowCreator.createOrPutDynamicRow(tag, runScenarioByTagContent, -1, 0, dynamicRowsMap, NodeType.TAG);
      }
    }
    return SectionCreator.createSection(TestlumConfigurationUiLabelsBundle.message("global.config.run.scenarios.by.tag"),
                         runScenarioByTagNode, runScenarioByTagContent, parsingService.getDom(), editorContext.getRestoredPanelStateHolder(), GlobalConfigTag.RUN_SCENARIO_BY_TAG);
  }

  private JBPanel<?> createReportPanel(Element elem) {
    JBPanel<?> reportContent = PanelUiHelper.createReportContentPanel();
    GridBagConstraints gbc = PanelUiHelper.createReportPanelConstraints();

    ReportNodes reportNodes = NodeHelper.extracReportNodes(elem);

    FieldUiHelper.addProjectNameField(reportContent, reportNodes.projectNameNode(), VALIDATOR, gbc);
    PanelUiHelper.addOnlyFailedScenariosPanel(reportContent, reportNodes.onlyFailedNode(), gbc);
    PanelUiHelper.addHtmlReportGeneratorPanel(reportContent, reportNodes.htmlEnabledNode(), gbc);
    PanelUiHelper.addKlovReportSettingsPanel(reportContent, reportNodes, gbc, VALIDATOR);

    JBLabel emptyLabel = new JBLabel(StringUtils.EMPTY);
    gbc.gridx = 3;
    gbc.gridy = 0;
    gbc.weightx = 1;
    reportContent.add(emptyLabel, gbc);
    return SectionCreator.createSection(TestlumConfigurationUiLabelsBundle.message("global.config.reports"), null, reportContent, parsingService.getDom(), editorContext.getRestoredPanelStateHolder(),
                                        GlobalConfigTag.REPORT);
  }

  private JBPanel<?> createEnvironmentsPanel(Element elem) {
    JBPanel<?> environmentsContent = PanelUiHelper.createBoxLayoutYAxisPanel();

    Map<JBPanel<?>, JLabel> dynamicRowsEnvsMap = new HashMap<>();
    Node environmentsNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.environments"),
                                                  elem, false);
    if (environmentsNode != null) {
      NodeList envs = environmentsNode.getChildNodes();
      for (int i = 0; i < envs.getLength(); i++) {
        Node env = envs.item(i);
        if (env.getNodeType() == Node.ELEMENT_NODE &&
            TestlumConfigurationTagNamesBundle.message("global.config.env").equals(env.getNodeName())) {
          dynamicRowCreator.createOrPutDynamicRow(env, environmentsContent, -1, 0, dynamicRowsEnvsMap, NodeType.ENV);
        }
      }
    }

    return SectionCreator.createSection(TestlumConfigurationUiLabelsBundle.message("global.config.environments"),
                         null, environmentsContent, parsingService.getDom(), editorContext.getRestoredPanelStateHolder(),
                                        GlobalConfigTag.ENVIRONMENT);
  }

  private JBPanel<?> createVaultPanel(Element elem) {
    Node vaultNode = XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.vault"), elem, false);

    JBPanel<?> vaultContentPanel = PanelUiHelper.createVaultContentPanel(vaultNode, VALIDATOR);


    return SectionCreator.createSection(TestlumConfigurationUiLabelsBundle.message("global.config.vault"), vaultNode, createVaultPanelContentWrapper(vaultContentPanel),
                                        parsingService.getDom(), editorContext.getRestoredPanelStateHolder(), GlobalConfigTag.VAULT);
  }

  private JBPanel<?> createVaultPanelContentWrapper(JBPanel<?> vaultContentPanel) {
    JBPanel<?> contentWrapper = UiPanelUtil.createContentWrapper();
    contentWrapper.setVisible(false);

    contentWrapper.add(vaultContentPanel, BorderLayout.CENTER);
    return contentWrapper;
  }

  public List<String> getErrorMessages() {
    if (!parsingService.isValid() || parsingService.getDom() == null) {
      return Collections.singletonList(parsingService.getErrorMessage());
    }
    List<String> daemonErrors = getErrorsFromDaemonCodeAnalyzer();
    if (!daemonErrors.isEmpty()) {
      return daemonErrors;
    }
    return Collections.emptyList();
  }

  public String getErrorMessage() {
    List<String> errors = getErrorMessages();
    return errors.isEmpty() ? null : errors.get(0);
  }

  private void showErrorPanel(String message) {
    XmlParsingErrorPanel errorPanel = new XmlParsingErrorPanel(message);
    getMainScrollPane().getViewport().setView(errorPanel);
  }

  public List<String> getErrorsFromDaemonCodeAnalyzer() {
    Project project = editorContext.getProject();
    PsiFile psiFile = PsiManager.getInstance(project).findFile(editorContext.getVirtualFile());
    if (psiFile == null) {
      return List.of();
    }

    Document document = PsiDocumentManager.getInstance(project).getDocument(psiFile);

    DaemonCodeAnalyzer daemon = DaemonCodeAnalyzer.getInstance(project);
    daemon.restart(psiFile);

    List<HighlightInfo> result = new ArrayList<>();

    DaemonCodeAnalyzerEx.processHighlights(
      document,
      project,
      HighlightSeverity.ERROR,
      0,
      document.getTextLength(),
      info -> {
        result.add(info);
        return true;
      }
    );

    return ContainerUtil.map(result, hi -> hi.getDescription());
  }
}
