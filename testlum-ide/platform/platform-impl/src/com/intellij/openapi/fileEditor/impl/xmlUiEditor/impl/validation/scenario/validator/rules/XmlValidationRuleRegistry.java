// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl.*;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.locator.LocatorSuggestionProvider;
import com.intellij.openapi.project.Project;

import java.util.ArrayList;
import java.util.List;

public final class XmlValidationRuleRegistry {

  private final List<XmlValidationRule> rules = new ArrayList<>();

  public XmlValidationRuleRegistry(Project project, XmlPreviewFileEditor xmlPreviewFileEditor) {
    LocatorSuggestionProvider locatorProvider = project.getService(LocatorSuggestionProvider.class);
    rules.add(new NonEmptyLocatorOrIndexForSwitchToFrameRule());
    rules.add(new NonEmptyTagRule());
    rules.add(new NonExistedTagRule());
    rules.add(new NonEmptyQueryRule());
    rules.add(new DatasetFilesExistRule());
    rules.add(new ValidJsonRawRule());
    rules.add(new ValidVarRule(locatorProvider, xmlPreviewFileEditor));
    rules.add(new NonEmptyFieldsForTabRule());
    rules.add(new NonEmptyLocatorOrIndexForScroll());
    rules.add(new PositiveQuantityForSwipeNativeRule());
    rules.add(new NonExistingLocatorRule());
    rules.add(new NonEmptyShellCommandRule());
    rules.add(new PhoneNumberRule());
    rules.add(new EmailRule());
    rules.add(new WebsocketTimeoutRule());
    rules.add(new HttpBodyRule());
    rules.add(new ValidTableRule());
    rules.add(new NonExistedVariationsFileRule());
    rules.add(new AliasExistRule());
    rules.add(new InjectedValueExistRule());
    rules.add(new MultipartFileExistRule(xmlPreviewFileEditor.getFile()));
  }

  public List<XmlValidationRule> getRules() {
    return rules;
  }

}
