// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario;

import com.intellij.util.messages.Topic;
import org.w3c.dom.Document;

public interface ValidationResultsListener {
  Topic<ValidationResultsListener> TOPIC =
    Topic.create("Testlum validation results updated", ValidationResultsListener.class);

  void validationCompleted(Document validatedDocument);
}