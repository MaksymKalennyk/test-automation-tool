// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.locatorsUiEditor.editor.service.dto;

import javax.swing.text.JTextComponent;
import java.util.Set;

public record LocatorChangeRecord(JTextComponent locatorField, String filePath, Set<String> fileLocatorsThatMatch) {
}
