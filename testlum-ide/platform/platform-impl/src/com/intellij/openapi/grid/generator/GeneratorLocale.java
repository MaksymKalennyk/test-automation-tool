// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator;

import com.intellij.util.containers.ContainerUtil;

import java.util.Locale;

public enum GeneratorLocale {

  US("United States", Locale.US),
  UA("Ukraine", new Locale("uk", "UA")),
  UK("United Kingdom", Locale.UK),
  ES("Spain", new Locale("es", "ES")),
  FR("France", Locale.FRANCE),
  DE("Germany", Locale.GERMANY),
  IT("Italy", Locale.ITALY);

  private final String uiLabel;
  private final Locale locale;

  GeneratorLocale(String uiLabel, Locale locale) {
    this.uiLabel = uiLabel;
    this.locale = locale;
  }

  public Locale getLocale() {
    return locale;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public static GeneratorLocale getEnumByUiLabel(String text) {
    return ContainerUtil.find(values(), t -> t.getUiLabel().equals(text));
  }
}
