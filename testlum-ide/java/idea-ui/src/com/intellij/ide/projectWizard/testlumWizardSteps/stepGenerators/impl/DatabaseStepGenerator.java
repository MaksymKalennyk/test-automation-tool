// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.impl;

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.AbstractStepGenerator;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.CustomWizardButtonsFactory;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldBuilder;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.validator.ValidationRule;
import com.intellij.ide.projectWizard.testlumWizardSteps.utils.FieldCreationConsumer;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.*;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBFormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.*;
import com.intellij.util.containers.ContainerUtil;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorFieldUtil.createCheckboxWithRunnableAction;
import static com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.StepGeneratorUtil.*;
import static com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType.*;

public class DatabaseStepGenerator extends AbstractStepGenerator {

  private final List<Runnable> sqlFieldsRunnableList = new ArrayList<>();

  private final FieldCreationConsumer<DBFormData, GridBagConstraints, JPanel> sqlDbFieldBuilder = ((dbFormData, gbc, panel) -> {
    //createFieldWithValidation(WizardUiBundle.message("generator.database.driver"), dbFormData.getJdbcDriver(), dbFormData::setJdbcDriver, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.database.label.single"), dbFormData.getDatabase(), dbFormData::setDatabase, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.host"), dbFormData.getHost(), dbFormData::setHost, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.port"), dbFormData.getPort(), dbFormData::setPort, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.username"), dbFormData.getUsername(), dbFormData::setUsername, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    createFieldWithValidation(WizardUiBundle.message("generator.connection.password"), dbFormData.getPassword(), dbFormData::setPassword, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    if (dbFormData.getType() != CLICKHOUSE){
      createFieldWithValidation(WizardUiBundle.message("generator.database.schema"), dbFormData.getSchema(), dbFormData::setSchema, sqlFieldsRunnableList, gbc, panel);
    }
  });

  private final Map<DBType, FieldCreationConsumer<DBFormData, GridBagConstraints, JPanel>> fieldCreationMap = Map.of(
    POSTGRES, sqlDbFieldBuilder,
    MYSQL, sqlDbFieldBuilder,
    ORACLE, sqlDbFieldBuilder,
    CLICKHOUSE, sqlDbFieldBuilder,
    MONGODB, sqlDbFieldBuilder,
    ABSTRACT_DB, (dbFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.database.driver"), dbFormData.getJdbcDriver(), dbFormData::setJdbcDriver, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.database.url"), dbFormData.getConnectionUrl(), dbFormData::setConnectionUrl, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.username"), dbFormData.getUsername(), dbFormData::setUsername, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.password"), dbFormData.getPassword(), dbFormData::setPassword, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    },
    DYNAMODB, (dbFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.aws.region"), dbFormData.getRegion(), dbFormData::setRegion, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.endpoint"), dbFormData.getEndpoint(), dbFormData::setEndpoint, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.access.key"), dbFormData.getAccessKeyId(), dbFormData::setAccessKeyId, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.aws.secret.access.key"), dbFormData.getSecretAccessKey(), dbFormData::setSecretAccessKey, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.database.dynamo.session.token"), dbFormData.getSessionToken(), dbFormData::setSessionToken, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
    },
    REDIS, (dbFormData, gbc, panel) -> {
      createFieldWithValidation(WizardUiBundle.message("generator.connection.host"), dbFormData.getHost(), dbFormData::setHost, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY);
      createFieldWithValidation(WizardUiBundle.message("generator.connection.port"), dbFormData.getPort(), dbFormData::setPort, sqlFieldsRunnableList, gbc, panel, ValidationRule.NOT_EMPTY, ValidationRule.NOT_NEGATIVE_NUMBER);
    }
  );

  public DatabaseStepGenerator(ConfigCollector configCollector) {
    super(configCollector);
  }

  @Override
  public String getPanelTitle() {
    return WizardUiBundle.message("generator.database.label");
  }

  @Override
  protected JPanel createWrapperPanel() {
    DBFormData dbData = new DBFormData();
    List<String> existing = ContainerUtil.map(configCollector.getDbConfigs(), DBFormData::getAlias);
    dbData.setAlias(generateUniqueAlias(WizardUiBundle.message("alias.database"), existing));
    configCollector.addDbConfig(dbData);
    JPanel contentWrapper = new JPanel(new BorderLayout());
    contentWrapper.setOpaque(false);
    contentWrappers.add(contentWrapper);
    contentWrapper.add(buildExpandedContent(dbData));
    return contentWrapper;
  }

  @Override
  protected void addContentToExpandedPanel(GridBagConstraints gbc, ExpandUnderneathPanel panel, JPanel expandedPanelWrapper, FormData formData) {
    DBFormData dbFormData = (DBFormData)formData;
    ButtonGroup buttonsGroup = CustomWizardButtonsFactory.createTypeButtonsGroup(DBType.class, gbc, panel);
    createAliasField(gbc, panel, dbFormData);
    addRow(gbc);
    subPanelBuilder.createTypeSpecificFieldsPanel(dbFormData, getButtonTypeConsumer(dbFormData),
                                                  text -> getEnumByUiLabel(text) == dbFormData.getType(),
                                                  buttonsGroup, gbc, panel);
    createEnabledCheckbox(gbc, panel, dbFormData);
    createTruncateCheckbox(gbc, panel, dbFormData);
    moveToNextRow(gbc);
    createButtonPanel(expandedPanelWrapper, panel, formData, gbc);
    addVerticalStrut(1, gbc, panel);
  }

  private LabeledTextField createAliasField(GridBagConstraints gbc, ExpandUnderneathPanel panel, DBFormData dbFormData) {
    return new StepGeneratorFieldBuilder(gbc, panel).create(WizardUiBundle.message("generator.general.alias"), dbFormData.getAlias()).nextRow()
      .withAction(dbFormData::setAlias, mainFieldsRunnableList)
      .withValidation(VALIDATOR, ValidationRule.NOT_EMPTY, ValidationRule.ALIAS)
      .build();
  }

  private void createEnabledCheckbox(GridBagConstraints gbc, JPanel panel, DBFormData dbFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.general.enabled"), gbc, panel, mainFieldsRunnableList, dbFormData::isEnabled, dbFormData::setEnabled);
  }

  private void createTruncateCheckbox(GridBagConstraints gbc, JPanel panel, DBFormData dbFormData) {
    createCheckboxWithRunnableAction(WizardUiBundle.message("generator.storage.truncate"), gbc, panel, mainFieldsRunnableList, dbFormData::isTruncate, dbFormData::setTruncate);
  }

  private static Consumer<String> getButtonTypeConsumer(DBFormData dbFormData) {
    return text -> {
      DBType dbType = getEnumByUiLabel(text);
      dbFormData.setType(dbType);
      dbFormData.setJdbcDriver(dbType.getJdbcDriver());
      dbFormData.setSchema(List.of(POSTGRES, MYSQL, ORACLE).contains(dbType) ? "public" : null);

      dbFormData.setHost(dbType.getDefaultHost() != null ? dbType.getDefaultHost() : "");
      dbFormData.setPort(dbType.getDefaultPort() != null ? dbType.getDefaultPort() : "");
      dbFormData.setDatabase(dbType.getDefaultDatabase() != null ? dbType.getDefaultDatabase() : "");
      dbFormData.setUsername(dbType.getDefaultUsername() != null ? dbType.getDefaultUsername() : "");
      dbFormData.setPassword(dbType.getDefaultPassword() != null ? dbType.getDefaultPassword() : "");
      if (dbType == DYNAMODB) {
        dbFormData.setRegion(dbType.getDefaultHost());
        dbFormData.setEndpoint(dbType.getDefaultPort());
      }
    };
  }

  @Override
  protected void attachSaveButtonListener(JPanel expandedPanelWrapper, FormData formData, JButton saveButton) {
    DBFormData dbFormData = (DBFormData)formData;
    saveButton.addActionListener(e -> {
      validateStep();
      if (!checkForInvalidConfiguration()) {
        mainFieldsRunnableList.forEach(Runnable::run);
        sqlFieldsRunnableList.forEach(Runnable::run);
        constructConnectionUrl(dbFormData);
        Container contentWrapper = expandedPanelWrapper.getParent();
        contentWrapper.removeAll();
        JPanel collapsedPanel = subPanelBuilder.buildCollapsedSubPanel(dbFormData.getType(), dbFormData, (JPanel)contentWrapper);
        contentWrapper.add(collapsedPanel, BorderLayout.CENTER);
        updateComponent(contentWrapper);
        updateButtonsForWrappers();
      }
    });
  }

  private void constructConnectionUrl(DBFormData dbFormData) {
    DBType type = dbFormData.getType();
    if (List.of(POSTGRES, MYSQL, ORACLE, CLICKHOUSE, ABSTRACT_DB).contains(type)) {
      String template = type.getConnectionUrl();
      String host = dbFormData.getHost() != null ? dbFormData.getHost() : "";
      String port = dbFormData.getPort() != null ? dbFormData.getPort() : "";
      String database = dbFormData.getDatabase() != null ? dbFormData.getDatabase() : "";

      if (template != null) {
        try {
          String constructedUrl = String.format(template, host, port, database);
          dbFormData.setConnectionUrl(constructedUrl);
        } catch (Exception ignored) {
        }
      }
    }
  }

  @Override
  public void addTypeSpecificFields(GridBagConstraints gbc, FormData data, JPanel specificFieldsPanel, JPanel mainPanel) {
    DBFormData dbFormData = (DBFormData)data;
    clearPanelWithRunnableList(specificFieldsPanel, sqlFieldsRunnableList);
    fieldCreationMap.get(dbFormData.getType()).accept(dbFormData, gbc, specificFieldsPanel);
    updateComponent(specificFieldsPanel);
  }

  @Override
  public Consumer<FormData> getRemoveConfigAction() {
    return data -> configCollector.getDbConfigs().remove(data);
  }

  @Override
  public void onDeselectAction() {
    configCollector.getDbConfigs().clear();
  }
}