// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.constants;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.FileUtils;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;

public class FolderName {

    public static final String SCENARIOS_FOLDER_NAME = "scenarios";

    public static final String LOCATORS_FOLDER_NAME = "locators";

    public static final String PAGES_FOLDER_NAME = "pages";

    public static final String DATA_FOLDER_NAME = "data";

    public static final String VARIATIONS_FOLDER_NAME = "variations";

    public static final String COMPONENT_FOLDER_NAME = "component";

    public static final String CONFIG_FOLDER_NAME = "config";

    public static String getRelativeScenariosFolderPath() {
      return FileUtils.VFS_SEPARATOR + CommonSuggestionConstants.SCENARIOS_FOLDER_NAME + FileUtils.VFS_SEPARATOR;
    }

    public static String getRelativeVariationsFolderPath() {
      return FileUtils.VFS_SEPARATOR + DATA_FOLDER_NAME + FileUtils.VFS_SEPARATOR + VARIATIONS_FOLDER_NAME;
    }

}
