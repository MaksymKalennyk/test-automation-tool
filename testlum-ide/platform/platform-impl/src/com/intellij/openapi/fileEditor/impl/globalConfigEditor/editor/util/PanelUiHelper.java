// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants.GlobalConfigConstants;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.dto.ReportNodes;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.setting.GlobalConfigSettingsHolder;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.SuffixTextField;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.ui.creator.ButtonCreator;
import com.intellij.openapi.fileEditor.impl.shared.constants.UiConstants;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.UiUtil;
import com.intellij.openapi.fileEditor.impl.shared.validation.TextFieldValidator;
import com.intellij.openapi.fileEditor.impl.shared.validation.ValidationRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.ui.DocumentAdapter;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Node;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class PanelUiHelper {

  private static final GlobalConfigSettingsHolder settingsHolder = GlobalConfigSettingsHolder.getInstance();

  public static JBPanel<?> createMainPanel() {
    JBPanel<?> mainPanel = new JBPanel<>();
    mainPanel.setBorder(JBUI.Borders.empty(10, 15));
    mainPanel.setBackground(GlobalConfigConstants.MAIN_PANEL_COLOR);
    mainPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
    mainPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    mainPanel.setAlignmentY(Component.TOP_ALIGNMENT);
    mainPanel.setLayout(new GridBagLayout());
    return mainPanel;
  }

  public static JBPanel<?> createVaultContentPanel(JBPanel<?> vaultHostPortPanel, JBPanel<?> vaultSchemeTokenPanel) {
    JBPanel<?> vaultContentPanel = createBoxLayoutYAxisPanel();
    vaultContentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    vaultContentPanel.setVisible(true);

    vaultContentPanel.add(vaultHostPortPanel);
    vaultContentPanel.add(Box.createVerticalStrut(5));
    vaultContentPanel.add(vaultSchemeTokenPanel);
    return vaultContentPanel;
  }

  public static JBPanel<?> createVaultContentPanel(Node vaultNode, TextFieldValidator VALIDATOR) {

    JTextComponent vaultHost = FieldUiHelper.createConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.host"),
                                                               getSettingValue(GlobalConfigConstants.VAULT_HOST_KEY,
                                                                               GlobalConfigConstants.VAULT_HOST_DEFAULT),
                                                               TestlumConfigurationTagNamesBundle.message("global.config.host"),
                                                               vaultNode, VALIDATOR,
                                                               ValidationRule.NOT_EMPTY, ValidationRule.HOST);
    JTextComponent vaultPort = FieldUiHelper.createConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.port"),
                                                               getSettingValue(GlobalConfigConstants.VAULT_PORT_KEY,
                                                                               GlobalConfigConstants.VAULT_PORT_DEFAULT),
                                                               TestlumConfigurationTagNamesBundle.message("global.config.port"),
                                                               vaultNode, VALIDATOR,
                                                               ValidationRule.NOT_EMPTY, ValidationRule.PORT);
    JTextComponent vaultScheme = FieldUiHelper.createConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.scheme"),
                                                                 getSettingValue(GlobalConfigConstants.VAULT_SCHEME_KEY,
                                                                                 GlobalConfigConstants.VAULT_SCHEME_DEFAULT),
                                                                 TestlumConfigurationTagNamesBundle.message("global.config.scheme"),
                                                                 vaultNode, VALIDATOR);
    JTextComponent vaultToken = FieldUiHelper.createConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.token"),
                                                                getSettingValue(GlobalConfigConstants.VAULT_TOKEN_KEY,
                                                                                GlobalConfigConstants.VAULT_SCHEME_DEFAULT),
                                                                TestlumConfigurationTagNamesBundle.message("global.config.token"),
                                                                vaultNode, VALIDATOR);
    addVaultSettingsListener(GlobalConfigConstants.VAULT_HOST_KEY, vaultHost);
    addVaultSettingsListener(GlobalConfigConstants.VAULT_PORT_KEY, vaultPort);
    addVaultSettingsListener(GlobalConfigConstants.VAULT_SCHEME_KEY, vaultScheme);
    addVaultSettingsListener(GlobalConfigConstants.VAULT_TOKEN_KEY, vaultToken);

    JBPanel<?> vaultHostPortPanel = createVaultRow(vaultHost, vaultPort);
    JBPanel<?> vaultSchemeTokenPanel = createVaultRow(vaultScheme, vaultToken);

    JBPanel<?> vaultContentPanel = createVaultContentPanel(vaultHostPortPanel, vaultSchemeTokenPanel);
    vaultContentPanel.putClientProperty(GlobalConfigConstants.VAULT_CONTENT_PROPERTY_KEY, GlobalConfigConstants.VAULT_CONTENT_PROPERTY_VALUE);
    vaultContentPanel.putClientProperty(TestlumConfigurationTagNamesBundle.message("global.config.host"), vaultHost);
    vaultContentPanel.putClientProperty(TestlumConfigurationTagNamesBundle.message("global.config.port"), vaultPort);
    vaultContentPanel.putClientProperty(TestlumConfigurationTagNamesBundle.message("global.config.scheme"), vaultScheme);
    vaultContentPanel.putClientProperty(TestlumConfigurationTagNamesBundle.message("global.config.token"), vaultToken);
    return vaultContentPanel;
  }

  private static void addVaultSettingsListener(String key, JTextComponent textField) {
    textField.getDocument().addDocumentListener(new DocumentAdapter() {
        @Override
        protected void textChanged(@NotNull DocumentEvent e) {
            settingsHolder.addSetting(key, textField.getText());
        }
      });
  }

  public static String getSettingValue(String key, String defaultValue) {
    String value = settingsHolder.getSetting(key);
    return !value.isEmpty() ?  value : defaultValue;
  }

  public static JBPanel<?> createReportContentPanel() {
    JBPanel<?> reportContent = createBaseGridBagPanel();
    reportContent.setAlignmentX(Component.LEFT_ALIGNMENT);
    reportContent.setOpaque(false);
    reportContent.setVisible(false);
    return reportContent;
  }

  public static GridBagConstraints createMainPanelConstraints() {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.anchor = GridBagConstraints.NORTH;
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;
    gbc.weighty = 0.0;
    return gbc;
  }

  public static GridBagConstraints createReportPanelConstraints() {
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.weightx = 0.0;
    gbc.weighty = 0.0;
    gbc.anchor = GridBagConstraints.WEST;
    return gbc;
  }

  public static JBPanel<?> createDelayBetweenScenarioRuns(String label, Node node) {
    Node timeNode = node.getAttributes().getNamedItem(
      TestlumConfigurationTagNamesBundle.message("global.config.delay.between.scenarios.seconds"));
    Node enabled = node.getAttributes().getNamedItem(TestlumConfigurationTagNamesBundle.message("config.enabled"));
    JToggleButton button = ButtonCreator.createButtonForRunScenarioByTags(enabled);
    SuffixTextField textField = FieldUiHelper.suffixTextField(timeNode);
    return delayBetweenScenarioRunsPanel(button, label, textField);
  }

  private static JBPanel<?> delayBetweenScenarioRunsPanel(JToggleButton button, String label, SuffixTextField delayTextField) {
    JBPanel<?> delayBetweenScenarioRunsPanel = createBoxLayoutXAxisPanel();
    delayBetweenScenarioRunsPanel.add(button);
    delayBetweenScenarioRunsPanel.add(new JBLabel(label));
    delayBetweenScenarioRunsPanel.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    delayBetweenScenarioRunsPanel.add(UiUtil.createFixedSizeWrapper(delayTextField, 100, 50));
    return delayBetweenScenarioRunsPanel;
  }

  public static JBPanel<?> createGeneralSettingsRow() {
    JBPanel<?> generalSettingsRow = new JBPanel<>();
    generalSettingsRow.setLayout(new BoxLayout(generalSettingsRow, BoxLayout.X_AXIS));
    generalSettingsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    generalSettingsRow.setPreferredSize(GlobalConfigConstants.GENERAL_SETTINGS_ROW_SIZE);
    generalSettingsRow.setMaximumSize(GlobalConfigConstants.GENERAL_SETTINGS_ROW_SIZE);
    generalSettingsRow.setOpaque(false);
    return generalSettingsRow;
  }

  public static void fillParallelAndStopFailureRow(JBPanel<?> parallelAndStopFailureRow, Node elem) {
    JBPanel<?> parallel = ButtonCreator.createButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("global.config.parallel.execution"),
                                                              XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.parallel.execution"), elem, false));
    parallel.setMaximumSize(GlobalConfigConstants.GENERAL_SETTINGS_TEXT_FIELD_SIZE);
    parallelAndStopFailureRow.add(parallel);
    JBPanel<?> stopFailure = ButtonCreator.createButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("global.config.stop.on.failure"),
                                                                 XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.stop.failure"), elem, false));
    stopFailure.setMaximumSize(GlobalConfigConstants.GENERAL_SETTINGS_TEXT_FIELD_SIZE);
    parallelAndStopFailureRow.add(stopFailure);
  }

  public static void fillStopInvalidAndDelayRow(JBPanel<?> stopInvalidAndDelayRow, Node elem) {
    JBPanel<?> stopInvalid = ButtonCreator.createButtonWithLabel(TestlumConfigurationUiLabelsBundle.message("global.config.stop.invalid"),
                                                                 XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.stop.invalid"), elem, false));
    stopInvalid.setMaximumSize(GlobalConfigConstants.GENERAL_SETTINGS_TEXT_FIELD_SIZE);
    stopInvalidAndDelayRow.add(stopInvalid);
    JBPanel<?> delay = createDelayBetweenScenarioRuns(TestlumConfigurationUiLabelsBundle.message("global.config.delay.between.scenarios"),
                                                      XMLUtil.findNodeByName(TestlumConfigurationTagNamesBundle.message("global.config.delay.between.scenarios"), elem, false));
    delay.setMaximumSize(GlobalConfigConstants.DELAY_BETWEEN_SCENARIO_RUNS_SIZE);
    stopInvalidAndDelayRow.add(delay);
  }

  public static JBPanel<?> createVaultRow(JTextComponent leftTextField, JTextComponent rightTextField) {
    JComponent leftWrapper = UiUtil.createFixedSizeWrapper(leftTextField, GlobalConfigConstants.TEXT_FIELD_SIZE,
                                  GlobalConfigConstants.SECTION_PANELS_COLOR);
    JComponent rightWrapper = UiUtil.createFixedSizeWrapper(rightTextField, GlobalConfigConstants.TEXT_FIELD_SIZE,
                                                            GlobalConfigConstants.SECTION_PANELS_COLOR);
    Dimension vaultRowSize = GlobalConfigConstants.VAULT_ROW_SIZE;
    vaultRowSize.height = leftWrapper.getPreferredSize().height;

    JBPanel<?> vaultRow = new JBPanel<>();
    vaultRow.setLayout(new BoxLayout(vaultRow, BoxLayout.X_AXIS));
    vaultRow.setAlignmentX(Component.LEFT_ALIGNMENT);
    vaultRow.setPreferredSize(vaultRowSize);
    vaultRow.setMaximumSize(vaultRowSize);
    vaultRow.setOpaque(false);

    vaultRow.add(leftWrapper);
    vaultRow.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING));
    vaultRow.add(rightWrapper);
    return vaultRow;
  }

  public static void addOnlyFailedScenariosPanel(JPanel parentPanel, Node onlyFailedScenarioNode, GridBagConstraints gbc) {
    JBPanel<?> onlyFailedScenariosPanel = ButtonCreator.createButtonWithLabel(
      TestlumConfigurationUiLabelsBundle.message("global.config.only.failed.scenarios"),
      onlyFailedScenarioNode);
    onlyFailedScenariosPanel.setPreferredSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    onlyFailedScenariosPanel.setMaximumSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    gbc.gridx++;
    gbc.fill = GridBagConstraints.NONE;
    gbc.weightx = 0;
    gbc.gridy = 0;
    parentPanel.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING), gbc);
    gbc.gridx++;
    gbc.weightx = 0.0;
    parentPanel.add(onlyFailedScenariosPanel, gbc);
  }

  public static JBPanel<?> createKlovServerReportPanel(JToggleButton button) {
    JBPanel<?> klovServerReportsPanel = new JBPanel<>();
    klovServerReportsPanel.setLayout(new BoxLayout(klovServerReportsPanel, BoxLayout.X_AXIS));
    setupReportComponent(klovServerReportsPanel);
    klovServerReportsPanel.add(button);
    klovServerReportsPanel.add(new JBLabel(TestlumConfigurationUiLabelsBundle.message("global.config.reports.klov.server.label")));
    return klovServerReportsPanel;
  }

  public static void updateComponentsVisibility(Boolean isVisible, JComponent... components) {
    for (JComponent component : components) {
      component.setVisible(isVisible);
    }
  }

  public static void setupReportLabel(JComponent component, boolean isVisible) {
    setupReportComponent(component);
    component.setVisible(isVisible);
  }

  public static void setupReportComponent(JComponent component) {
    component.setPreferredSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    component.setMaximumSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    component.setOpaque(false);
  }

  public static void addHtmlReportGeneratorPanel(JPanel parentPanel, Node htmlReportGeneratorEnabledNode, GridBagConstraints gbc) {
    JBPanel<?> htmlReportGeneratorPanel = ButtonCreator.createButtonWithLabel(
      TestlumConfigurationUiLabelsBundle.message("global.config.reports.html.report.generator"),
      htmlReportGeneratorEnabledNode);
    htmlReportGeneratorPanel.setPreferredSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    htmlReportGeneratorPanel.setMaximumSize(GlobalConfigConstants.REPORT_COMPONENTS_SIZE);
    gbc.gridy++;
    gbc.gridx = 0;
    parentPanel.add(htmlReportGeneratorPanel, gbc);
  }

  public static void addKlovReportSettingsPanel(JBPanel<?> reportContent, ReportNodes nodes, GridBagConstraints gbc, TextFieldValidator VALIDATOR) {
    boolean klovServerEnabled = Boolean.parseBoolean(nodes.klovEnabledNode().getTextContent());
    JBLabel mongoDbLabel = new JBLabel(TestlumConfigurationUiLabelsBundle.message("global.config.reports.mongodb"));
    setupReportLabel(mongoDbLabel, klovServerEnabled);
    JBLabel klovServerLabel = new JBLabel(TestlumConfigurationUiLabelsBundle.message("global.config.reports.klov.server"));
    setupReportLabel(klovServerLabel,  klovServerEnabled);

    JComponent host = FieldUiHelper.createReportConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.host"),
                                                            nodes.mongoHostNode(), VALIDATOR, klovServerEnabled,
                                                            ValidationRule.NOT_EMPTY, ValidationRule.HOST);
    JComponent port = FieldUiHelper.createReportConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.port"),
                                                            nodes.mongoPortNode(), VALIDATOR, klovServerEnabled,
                                                            ValidationRule.NOT_EMPTY, ValidationRule.PORT);
    JComponent url = FieldUiHelper.createReportConfigField(TestlumConfigurationUiLabelsBundle.message("global.config.reports.klov.server.url"),
                                                           nodes.klovUrlNode(), VALIDATOR, klovServerEnabled,
                                                           ValidationRule.NOT_EMPTY, ValidationRule.WEB_URL);

    JToggleButton enableKlovReportButton = ButtonCreator.createButtonForKlovReport(reportContent, klovServerEnabled, nodes.klovEnabledNode(),
                                                                                   klovServerLabel, url, mongoDbLabel, host, port);
    JBPanel<?> klovServerReportsPanel = createKlovServerReportPanel(enableKlovReportButton);

    addKlovReportSettingsComponents(reportContent, gbc, klovServerReportsPanel, klovServerLabel, mongoDbLabel, url, host, port);
  }

  private static void addKlovReportSettingsComponents(JBPanel<?> reportContent,
                                                      GridBagConstraints gbc,
                                                      JBPanel<?> klovServerReportsPanel,
                                                      JBLabel klovServerLabel,
                                                      JBLabel mongoDbLabel,
                                                      JComponent url,
                                                      JComponent host,
                                                      JComponent port) {

    gbc.gridx = 0;
    addComponentsVertically(reportContent, gbc, klovServerReportsPanel, klovServerLabel, url, mongoDbLabel, host);

    gbc.gridx = 1;
    reportContent.add(Box.createHorizontalStrut(UiConstants.FIELD_SPACING), gbc);
    gbc.gridx = 2;
    reportContent.add(port, gbc);
  }

  public static void addComponentsVertically(JBPanel<?> panel, GridBagConstraints gbc, JComponent... components) {
    for (JComponent component : components) {
      gbc.gridy++;
      panel.add(component, gbc);
    }
  }

  public static JBPanel<?> createBoxLayoutYAxisPanel(){
    JBPanel<?> panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
    panel.setOpaque(false);
    panel.setVisible(false);
    return panel;
  }

  public static JBPanel<?> createBoxLayoutXAxisPanel(){
    JBPanel<?> panel = new JBPanel<>();
    panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
    panel.setOpaque(false);
    return panel;
  }

  public static void addComponentWithVerticalStrut(GridBagConstraints gbc, JBPanel<?> parentPanel, JComponent component) {
    gbc.gridy++;
    parentPanel.add(component, gbc);
    gbc.gridy++;
    parentPanel.add(Box.createVerticalStrut(UiConstants.FIELD_SPACING), gbc);
  }

  public static JBPanel<?> createBaseGridBagPanel() {
    JBPanel<?> panel = new JBPanel<>();
    panel.setLayout(new GridBagLayout());
    return panel;
  }

  public static List<JBPanel<?>> getAllPanelsFromComponent(JPanel container) {
    List<JBPanel<?>> list = new ArrayList<>();
    for (Component comp : container.getComponents()) {
      if (comp instanceof JBPanel<?> panel) {
        list.add(panel);
      }
    }
    return list;
  }

  public static int findComponentIndex(JBPanel<?> parent, Component component) {
    return IntStream.range(0, parent.getComponentCount())
      .filter(i -> parent.getComponent(i) == component)
      .findFirst()
      .orElse(-1);
  }

  public static void updateMinusButtonIcons(Map<JBPanel<?>, JLabel> rows) {
    boolean enabled = rows.size() > 1;
    rows.values().forEach(b -> {
      b.setEnabled(enabled);
      b.setVisible(enabled);
    });
  }

}
