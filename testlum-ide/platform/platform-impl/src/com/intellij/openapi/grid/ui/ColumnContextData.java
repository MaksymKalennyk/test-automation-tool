// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.ui;

public class ColumnContextData {

  private String name;
  private String type;
  private boolean generationEnabled;
  private String firstValue;
  private String secondValue;
  private String locale;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public boolean isGenerationEnabled() {
    return generationEnabled;
  }

  public void setGenerationEnabled(boolean generationEnabled) {
    this.generationEnabled = generationEnabled;
  }

  public String getFirstValue() {
    return firstValue;
  }

  public void setFirstValue(String firstValue) {
    this.firstValue = firstValue;
  }

  public String getSecondValue() {
    return secondValue;
  }

  public void setSecondValue(String secondValue) {
    this.secondValue = secondValue;
  }

  public String getLocale() {
    return locale;
  }

  public void setLocale(String locale) {
    this.locale = locale;
  }
}