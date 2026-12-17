// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.constants;

import com.intellij.icons.AllIcons;

import javax.swing.*;
import java.awt.*;

public class UiConstants {

  public static final int FIELD_SPACING = 10;
  public static final int DEFAULT_FIELD_WIDTH = 500;
  public static final int X2_DEFAULT_FIELD_WIDTH = 1000;
  public static final int CONFIG_BUILDER_FIELD_HEIGHT = 42;
  public static final int CONFIG_INPUT_TOP_PADDING = 8;
  public static final int CONFIG_TEXT_AREA_HEIGHT = 155;
  public static final int FIELD_HEIGHT = CONFIG_BUILDER_FIELD_HEIGHT + CONFIG_INPUT_TOP_PADDING;
  public static final Color CONFIG_SUBPANEL_COLOR = new Color(48, 50, 50);

  // PROPERTY KEYS
  public static final String ACTION_KEY = "UiConfig.Action";
  public static final String REMOVE_ACTION_VALUE = "Remove";

  public static final Icon DELETE_ICON = AllIcons.Testlum.Icons.Trash;

  public static final String OPEN_DETAILS_LABEL = "Open details";

  public static final String HIDE_DETAILS_LABEL = "Hide details";
}
