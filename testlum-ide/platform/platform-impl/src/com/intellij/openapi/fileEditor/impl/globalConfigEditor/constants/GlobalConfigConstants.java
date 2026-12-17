// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.constants;

import java.awt.*;

public class GlobalConfigConstants {

  public static final Color MAIN_PANEL_COLOR = new Color(48,50,50);
  public static final Color SECTION_PANELS_COLOR = new Color(59, 61, 61);
  public static final Color DIALOG_PANEL_COLOR = new Color(39,40,41);
  public static final Color DIALOG_TAG_NAME_PANEL_COLOR = new Color(72, 74, 74);
  public static final Color DIALOG_PANEL_BORDER_COLOR = new Color(75,76,76);
  public static final Color DIALOG_TAG_USAGE_PANEL_COLOR = new Color(54, 55, 55);

  public static final Dimension TEXT_FIELD_SIZE = new Dimension(300, 50);
  public static final Dimension REPLACE_TAG_TEXT_FIELD_SIZE = new Dimension(350, 50);
  public static final Dimension DIALOG_SCROLL_PANE_SIZE = new Dimension(400, 150);
  public static final Dimension DIALOG_COMPONENTS_SIZE = new Dimension(400, 300);
  public static final Dimension THREADS_TEXT_FIELD_SIZE = new Dimension(80, 50);
  public static final Dimension GENERAL_SETTINGS_TEXT_FIELD_SIZE = new Dimension(300, 30);
  public static final Dimension DELAY_BETWEEN_SCENARIO_RUNS_SIZE = new Dimension(400, 30);
  public static final Dimension REPORT_COMPONENTS_SIZE = new Dimension(250, 40);
  public static final Dimension TOGGLE_BUTTON_SIZE = new Dimension(50, 25);
  public static final Dimension GENERAL_SETTINGS_ROW_SIZE = new Dimension(710, 30);
  public static final Dimension VAULT_ROW_SIZE = new Dimension(610, 50);
  public static final int WARNING_MESSAGE_WIDTH = 280;

  public static final String DELAY_BETWEEN_SCENARIO_RUNS_SUFFIX = "SEC*";
  public static final String THREADS_NUMBER_DEFAULT = "1";
  public static final String VAULT_HOST_DEFAULT = "127.0.0.1";
  public static final String VAULT_PORT_DEFAULT = "8200";
  public static final String VAULT_SCHEME_DEFAULT = "http";
  public static final String VAULT_TOKEN_DEFAULT = "root";
  public static final String BOOLEAN_ATTRIBUTE_VALUE_DEFAULT = "false";
  public static final String KLOV_REPORT_HOST_DEFAULT = "http://localhost:5689";
  public static final String MONGO_DB_HOST_DEFAULT = "localhost";
  public static final String MONGO_DB_PORT_DEFAULT = "27017";

  public static final String TAG_USAGE_WARNING_MESSAGE_FORMAT = "<html><div style='width:%spx; text-align:center;'>"
                                                                + "This tag is used in %s other scenarios. You have the option to replace it in the next step."
                                                                + "</div></html>";
  public static final String SCENARIOS_PATH_FORMAT = "/scenarios/%s";
  public static final String AFFECT_SCENARIOS_FORMAT = "This change will affect %s scenarios";

  public static final String SCENARIOS_DIRECTORY = "scenarios";
  public static final String ENVIRONMENTS_DIRECTORY = "config";
  public static final String GLOBAL_CONFIG_FILE_NAME = "global-config.xml";
  public static final String UI_SETTINGS_FILE_NAME = "ui.xml";
  public static final String INTEGRATION_SETTINGS_FILE_NAME = "integration.xml";

  public static final String VAULT_CONTENT_PROPERTY_KEY = "vault";
  public static final String VAULT_CONTENT_PROPERTY_VALUE = "content";
  public static final String DIALOG_TYPE_PROPERTY_KEY = "DIALOG_TYPE";
  public static final String ADD_NEW_TAG_DIALOG_PROPERTY_VALUE = "ADD_NEW_TAG";
  public static final String REPLACE_TAG_DIALOG_PROPERTY_VALUE = "REPLACE_TAG";
  public static final String VAULT_HOST_KEY = "vault_host";
  public static final String VAULT_PORT_KEY = "vault_port";
  public static final String VAULT_SCHEME_KEY = "vault_scheme";
  public static final String VAULT_TOKEN_KEY = "vault_token";

  public static final String TAG_NAME_VALIDATION_MESSAGE = "Please use unique non-empty tag name";
  public static final String ENV_FOLDER_VALIDATION_MESSAGE_DETAILED =
    "Environment name should be unique and contain only letters, digits, underscores, hyphens and dots";

  public static final String UI_EDITOR_LOADING_MESSAGE = "Loading settings...";
}
