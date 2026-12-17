// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.util;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.RoundedLineBorder;
import com.intellij.ui.JBColor;

import java.awt.*;

public class IntegrationsConstants {

  // COMPONENT KEYS
  public static final String MAIN_CONFIG_PANEL_KEY = "ConfigPanel";
  public static final String MAIN_CONFIG_PANEL_VALUE = "IntegrationMainPanel";
  public static final String CONTROL_CLIENT_KEY = "IntegrationPanelControl";
  public static final String GENERAL_INTEGRATION_PANEL_TYPE_KEY = "GeneralIntegrationPanelType";
  public static final String INTEGRATION_PANEL_VALUE = "specialIntegrationPanel";
  public static final String INTEGRATION_PANEL_TYPE_KEY = "IntegrationPanelType";
  public static final String INTEGRATION_LIST_PANEL_VALUE = "configurationListPanel";

  public static final String INTEGRATION_FIELD_TYPE_KEY = "IntegrationFieldType";
  public static final String ALIAS_FIELD_TYPE_VALUE = "aliasFieldType";

  public static final String CONFIG_BUTTON_KEY = "ConfigButton";
  public static final String ADD_CONFIG_BUTTON_VALUE = "AddConfig";

  public static final String CHANGE_ALL_ALIASES_CHECKBOX_KEY = "Dialog.RenameAlias.Component";
  public static final String CHANGE_ALL_ALIASES_CHECKBOX_VALUE = "changeAllCheckbox";

  public static final String FIELD_OUTLINE_KEY = "JComponent.outline";

  // UI CONSTANTS
  public static final int STANDARD_FIELD_WIDTH = 300;
  public static final int STANDARD_FIELD_HEIGHT = 50;

  public static final Color SUBPANEL_BG_COLOR = new Color(58, 59, 59);
  public static final JBColor INFO_COLOR = JBColor.namedColor("Component.focusColor", JBColor.BLUE);
  public static final RoundedLineBorder INFO_BORDER = new RoundedLineBorder(INFO_COLOR, 1, 15);

  // MESSAGES
  public static final String FOUND_ALIASES_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "This config used in %d other scenarios. " +
    "Once deleting config, you have to replace it." +
    "</div></html>";

  public static final String NOT_FOUND_ALIASES_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "This config is not used in any other scenario. " +
    "You can safely delete it." +
    "</div></html>";

  public static final String FOUND_INTEGRATIONS_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "Be careful! These integrations are used in %d other scenarios." +
    "</div></html>";

  public static final String NOT_FOUND_INTEGRATIONS_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "Integrations are not used in any other scenario. " +
    "You can safely delete them." +
    "</div></html>";

  public static final String ALIAS_CHANGE_MESSAGE = "This configurations is used on %s scenarios";

  public static final String UNIQUE_ALIS_FIELD_NAME_ERROR = "Please, provide non-empty unique alias";

  public static final String INTEGRATION_ADD_LABEL = "Add Integration";

  public static final String CONFIGURATION_ADD_LABEL = "Add";

  public static final String INTEGRATION_REMOVE_LABEL = "Integrations Remove";

  public static final String ALIAS_CHANGE_LABEL = "Alias Change";

  public static final String CHANGE_ALL_ALIASES_LABEL = "Change all";

  public static final String ALL_ALIASES_USAGE_LABEL = "All usages";

  public static final String MULTIPLE_ALIASES_FOUND_LABEL = "Multiple Aliases Found";

  public static final String ALIAS_SEARCH_FIELD_LABEL = "Search by Alias...";

  public static final String EXISTING_ALIAS_ERROR_MESSAGE = "Provide existing alias";

  public static final String REMOVE_INTEGRATIONS_INIT_MESSAGE = "Remove integrations?";

  public static final String REMOVE_CONFIGURATION_INIT_MESSAGE = "Remove configuration?";

  public static final String UI_EDITOR_LOADING_MESSAGE = "Loading integrations...";

  public static final String VIEW_ALL_CONFIGURATIONS_LABEL = "View All";

  public static final String HIDE_ALL_CONFIGURATIONS_LABEL = "Hide";

  public static final String ALIAS_LABEL = "Alias";

  public static final String TRUNCATE_LABEL = "Truncate";

  // UI LABELS
  public static final String UI_LABEL_HIKARI = TestlumConfigurationUiLabelsBundle.message("integrations.database.hikari");
  public static final String UI_LABEL_HIKARI_AUTO_COMMIT = TestlumConfigurationUiLabelsBundle.message("integrations.database.hikari.autocommit");
  public static final String UI_LABEL_WEBSOCKET_PROTOCOL = TestlumConfigurationUiLabelsBundle.message("integrations.api.websocket.protocol");
  public static final String UI_LABEL_AUTH_TOKEN = TestlumConfigurationUiLabelsBundle.message("integrations.api.auth.token");
  public static final String UI_LABEL_AUTH_CLASS = TestlumConfigurationUiLabelsBundle.message("integrations.api.auth.class");
  public static final String UI_LABEL_AUTH_LOGOUT = TestlumConfigurationUiLabelsBundle.message("integrations.api.auth.logout");
  public static final String UI_LABEL_SIGNER = TestlumConfigurationUiLabelsBundle.message("integrations.elastic.signer");
  public static final String UI_LABEL_METRICS = TestlumConfigurationUiLabelsBundle.message("integrations.rabbit.metrics");
  public static final String UI_LABEL_SMTP_AUTH = TestlumConfigurationUiLabelsBundle.message("integrations.smtp.auth");
  public static final String UI_LABEL_STARTTLS = TestlumConfigurationUiLabelsBundle.message("integrations.smtp.starttls");
  public static final String NO_AUTHENTICATION = "No authentication";

  public static final String TOGGLE_ENABLED_LABEL = "ON";
  public static final String TOGGLE_DISABLED_LABEL = "OFF";
}
