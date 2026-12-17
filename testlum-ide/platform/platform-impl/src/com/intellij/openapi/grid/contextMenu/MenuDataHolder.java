// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.contextMenu;

import java.util.List;

public class MenuDataHolder {

  private int column;
  private int row;
  private String name;
  private int repeatNumber;
  private String locale;
  private List<String> values;

  public MenuDataHolder(int column, int row) {
    this.column = column;
    this.row = row;
  }

  public MenuDataHolder(int column, int row, String name) {
    this(column, row);
    this.name = name;
  }

  public int getColumn() {
    return column;
  }

  public void setColumn(int column) {
    this.column = column;
  }

  public int getRow() {
    return row;
  }

  public void setRow(int row) {
    this.row = row;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public int getRepeatNumber() {
    return repeatNumber;
  }

  public void setRepeatNumber(int repeatNumber) {
    this.repeatNumber = repeatNumber;
  }

  public String getLocale() {
    return locale;
  }

  public void setLocale(String locale) {
    this.locale = locale;
  }

  public List<String> getValues() {
    return values;
  }

  public void setValues(List<String> values) {
    this.values = values;
  }
}
