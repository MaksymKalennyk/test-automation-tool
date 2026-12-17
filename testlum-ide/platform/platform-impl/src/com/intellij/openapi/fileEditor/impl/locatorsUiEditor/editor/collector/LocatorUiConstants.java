// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.collector;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;

public class LocatorUiConstants {

  public static final String UI_EDITOR_LOADING_MESSAGE = "Loading Locators UI";

  public static final String LOCATOR_DETAILS = "Details";
  public static final String LOCATOR_SECTION = "Locators";
  public static final String REMOVE_INCLUDED_COMPONENT_DIALOG_LABEL = "Remove included component";
  public static final String REMOVE_LOCATOR_DIALOG_LABEL = "Remove Locator";
  public static final String CHANGE_LOCATOR_DIALOG_LABEL = "Enter new locator name";

  public static final String LOCATOR_DETAILS_NODE = TestlumConfigurationTagNamesBundle.message("locators.details.tag");
  public static final String LOCATOR_NODE_NAME = TestlumConfigurationTagNamesBundle.message("locators.entities.locator.name");
  public static final String LOCATOR_ATTRIBUTE_NAME = TestlumConfigurationTagNamesBundle.message("locators.scenarios.attribute.name");
  public static final String LOCATORS_NODE_NAME = TestlumConfigurationTagNamesBundle.message("locators.entities.locators.name");
  public static final String LOCATOR_ID_ATTRIBUTE = TestlumConfigurationTagNamesBundle.message("locators.entities.locator.id");
  public static final String LOCATOR_XPATH_TYPE = TestlumConfigurationTagNamesBundle.message("locators.entities.locator.type.xpath");
  public static final String LOCATORS_INCLUDE_NODE_NAME =
    TestlumConfigurationTagNamesBundle.message("locators.details.include");
  public static final String LOCATORS_INCLUDE_COMPONENT_ATTRIBUTE =
    TestlumConfigurationTagNamesBundle.message("locators.details.include.component");

  public static String FOUND_LOCATORS_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "This locator used in %d other scenarios. " +
    "Once deleting locator, you have to replace it." +
    "</div></html>";

  public static String NOT_FOUND_LOCATORS_MESSAGE_TEMPLATE =
    "<html><div style='text-align: center; width: 300px;'>" +
    "This locator is not used in any other scenario. " +
    "You can safely delete it." +
    "</div></html>";

  public static String INCLUDE_SUBPANEL_TEMPLATE =
    "<html><b>Include</b>&nbsp;<font style='font-weight:normal;'>(optional)</font></html>";

  public static final String CHANGE_ALL_LOCATORS_CHECKBOX_LABEL = "Change everywhere with the same value";
  public static final String CHANGE_LOCATOR_TITLE = "Scenarios where locator is used";
  public static final String CHANGE_LOCATOR_FIELD_NAME = "Locator name";


  public static final String UNIQUE_FIELD_NAME_ERROR = "Please, provide non-empty unique locator (use camelCase, no spaces)";

  public static final String OPEN_DETAILS_LABEL = "Open details";

  public static final String HIDE_DETAILS_LABEL = "Hide details";

  public static final String SEARCH_LOCATOR_LABEL = "Search by Locator ID...";

  public static final String LOCATOR_RENAME_DIALOG_COMPONENT_KEY = "Dialog.RenameLocator.Component";

  public static final String LOCATOR_RENAME_ALL_CHECKBOX_VALUE = "changeAllCheckbox";

  public static final String LOCATORS_PANEL_KEY = "LocatorsUi.PanelType";

  public static final String LOCATORS_PANEL_VALUE = "LocatorsUi.AllLocatorsPanel";

  public static final String SPECIFIC_LOCATOR_PANEL_VALUE = "LocatorsUi.SpecificLocatorPanel";

  public static final String ACTION_LINK_TYPE = "ActionLink.Type";

  public static final String TOGGLE_ACTION_LINK_VALUE = "ActionType.Toggle";

  public static final String LOCATORS_PANEL_NODE_KEY = "LocatorsUi.XmlNode";

  public static final String COMMITTED_LOCATOR_ID_CLIENT_KEY = "committedLocatorId";
}
