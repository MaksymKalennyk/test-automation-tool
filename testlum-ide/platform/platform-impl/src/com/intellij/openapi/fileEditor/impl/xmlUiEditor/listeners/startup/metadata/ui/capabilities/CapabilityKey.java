// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ui.capabilities;

import com.intellij.openapi.fileEditor.impl.uiSettingsEditor.editor.context.UiConfigurationType;

public record CapabilityKey(String filePath, int order, UiConfigurationType type) {}
