// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.creator;

import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.context.GlobalConfigContext;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.util.GlobalConfigFileHelper;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ParsingService;

public record DynamicRowContext(GlobalConfigFileHelper fileHelper,
                                ParsingService parsingService,
                                GlobalConfigContext editorContext) {
}
