// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.constant;

import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationTagNamesBundle;
import com.intellij.openapi.fileEditor.impl.shared.util.TestlumConfigurationUiLabelsBundle;

import java.awt.*;

public class UiSettingsConstants {
  public static final Color MAIN_PANEL_COLOR = new Color(48, 50, 50);
  public static final Color CONFIG_PANELS_COLOR = new Color(59, 61, 61);
  public static final Color ORANGE_LABELS_COLOR = new Color(253, 130, 0);
  public static final Color SAVE_BUTTON_COLOR = new Color(0x3A8DE1);

  public static final int URL_FIELD_INDEX = 2;
  public static final int URL_FIELD_STRUT_INDEX = 3;

  public static final String WEB_CONFIG_TAB_CONSTRAINT =  "web";
  public static final String MOBILE_CONFIG_TAB_CONSTRAINT = "mobile";
  public static final String NATIVE_CONFIG_TAB_CONSTRAINT = "native";
  public static final String BROWSER_STACK_LOGIN_TAB_CONSTRAINT = "browserStackLogin";
  public static final String APPIUM_CAPABILITIES = "appiumCapabilities";
  public static final String BROWSERSTACK_CAPABILITIES = "browserStackCapabilities";
  public static final String APPIUM_APP_NAME_KEY = "App name";
  public static final String APPIUM_APP_CONFIGS_KEY = "App configs";
  public static final String PLUS_BUTTON_KEY = "PLUS";
  public static final String MINUS_BUTTON_KEY = "MINUS";
  public static final String APPIUM_KEY = "APPIUM";
  public static final String BROWSERSTACK_KEY = "BROWSERSTACK";
  public static final String BROWSERSTACK_LOGIN_PROPERTY_KEY = "browserstack_login_enabled";
  public static final String BROWSERSTACK_CREDENTIALS_PANEL_PROPERTY_KEY = "browserstack_credentials";
  public static final String BROWSERSTACK_USERNAME_PANEL_PROPERTY_KEY = "username";
  public static final String BROWSERSTACK_ACCESS_KEY_PANEL_PROPERTY_KEY = "accessKey";
  public static final String UI_PANEL_TYPE_KEY = "PanelType";
  public static final String UI_PANEL_DEVICE_LIST_VALUE = "DeviceListPanel";
  public static final String UI_PANEL_DEVICE_VALUE = "DevicePanel";
  public static final String ANDROID_PLATFORM_NAME = "android";
  public static final String IOS_PLATFORM_NAME = "ios";
  public static final String UI_SETTINGS_CONTEXT_KEY = "UiEditorContext";
  public static final String ALIAS_VALUE_KEY = "AliasName";
  public static final String DEFAULT_BROWSER_ALIAS_PREFIX = "BROWSER_";
  public static final String DEVICE_PANEL_KEY = "DevicePanelComponent";
  public static final String DEVICE_PANEL_LABEL = "Component.Label";
  public static final String EMPTY_BROWSER_ALIAS_PREFIX = "EMPTY_BROWSER_";
  public static final String EMPTY_MOBILE_DEVICE_ALIAS_PREFIX = "EMPTY_MOBILE_DEVICE_";
  public static final String EMPTY_NATIVE_DEVICE_ALIAS_PREFIX = "EMPTY_NATIVE_DEVICE_";

  public static final String BASE_URL_DEFAULT = "https://testlum.com";
  public static final String BROWSER_TYPE_DEFAULT = "chrome";
  public static final String WEB_ALIAS_DEFAULT = "BROWSER";
  public static final String MOBILE_BROWSER_ALIAS_DEFAULT = "MOBILE_BROWSER";
  public static final String NATIVE_ALIAS_DEFAULT = "NATIVE";
  public static final String APPIUM_SERVER_URL_DEFAULT_VALUE = "http://127.0.0.1:4723";
  public static final String ELEMENT_AUTOWAIT_SECONDS_DEFAULT = "5";

  public static final String SCREEN_RECORDING_NODE_NAME = TestlumConfigurationTagNamesBundle.message("ui-settings.browser-in-docker.screen-recording");
  public static final String OUTPUT_FOLDER_ATTRIBUTE_NAME = TestlumConfigurationTagNamesBundle.message("ui-settings.browser-in-docker.output-folder");
  public static final String SCREEN_RECORDING_ENABLED_ATTRIBUTE_NAME = TestlumConfigurationTagNamesBundle.message("config.enabled");

  public static final String OUTPUT_FOLDER_UI_LABEL = TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.output-folder");
  public static final String SCREEN_RECORDING_UI_LABEL = TestlumConfigurationUiLabelsBundle.message("ui-settings.browser.screen-recording");

  public static final String NOT_EMPTY_FIELD_ERROR_MESSAGE = TestlumConfigurationUiLabelsBundle.message("ui-settings.error.message.field.not.empty");
  public static final String UI_EDITOR_LOADING_MESSAGE = "Loading UI settings...";
}
