// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion;

public final class SuggestionItem {

  private String label;
  private String suggestion;

  public SuggestionItem(String label, String suggestion) {
    this.label = label;
    this.suggestion = suggestion;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label;
  }

  public String getSuggestion() {
    return suggestion;
  }

  public void setSuggestion(String suggestion) {
    this.suggestion = suggestion;
  }

  @Override
  public int hashCode() {
    return label.hashCode() + suggestion.hashCode();
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (!(obj instanceof SuggestionItem other)) {
      return false;
    }
    return label.equals(other.label) && suggestion.equals(other.suggestion);
  }
}
