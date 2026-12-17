// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata;

import javax.xml.validation.Validator;

public interface ProjectMetadataValidator {

  Validator constructValidator();

}
