// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.grid.generator;

import com.intellij.util.ArrayUtil;
import com.intellij.util.containers.ContainerUtil;

public enum GenerationType {

  FIRST_NAME("First name", ArrayUtil.EMPTY_STRING_ARRAY),
  LAST_NAME("Last name", ArrayUtil.EMPTY_STRING_ARRAY),
  FULL_NAME("Full name", ArrayUtil.EMPTY_STRING_ARRAY),
  USERNAME("Username", ArrayUtil.EMPTY_STRING_ARRAY),
  PASSWORD("Password", new String[]{"Specify minimum password length", "Specify maximal password length"}),
  EMAIL("Email", ArrayUtil.EMPTY_STRING_ARRAY),
  EMAIL_INVALID("Invalid email", ArrayUtil.EMPTY_STRING_ARRAY),
  PHONE_NUMBER("Phone number", ArrayUtil.EMPTY_STRING_ARRAY),
  PHONE_NUMBER_INVALID("Invalid phone number", ArrayUtil.EMPTY_STRING_ARRAY),
  STATE("State", ArrayUtil.EMPTY_STRING_ARRAY),
  CITY("City", ArrayUtil.EMPTY_STRING_ARRAY),
  STREET("Street", ArrayUtil.EMPTY_STRING_ARRAY),
  FULL_ADDRESS("Full address", ArrayUtil.EMPTY_STRING_ARRAY),
  DATE_BETWEEN("Date between", new String[]{
    "Specify start date in format dd-MM-yyyy (e.g. 05-10-2025)",
    "Specify end date in format dd-MM-yyyy (e.g. 20-11-2025)"}),
  FUTURE_DATE("Future date", new String[]{"Specify number of days after current date (e.g. 10)"}),
  PAST_DATE("Past date", new String[]{"Specify number of days before current date (e.g. 20)"}),
  BIRTHDAY("Birthday", ArrayUtil.EMPTY_STRING_ARRAY),
  BIRTHDAY_BETWEEN("Birthday on age", new String[]{
    "Specify minimal age (e.g. 20)",
    "Specify maximal age (e.g. 60)"}),
  BOOLEAN("Boolean", ArrayUtil.EMPTY_STRING_ARRAY),
  VALID_ID("Valid ID", ArrayUtil.EMPTY_STRING_ARRAY),
  INVALID_ID("Invalid ID", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_WORD("Single word", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_WORDS("Words", new String[]{"Specify number of words"}),
  LOREM_PARAGRAPH("Single paragraph", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_PARAGRAPHS("Paragraphs", new String[]{"Specify number of paragraphs"}),
  LOREM_CHARACTER("Single character", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_CHARACTERS("Characters", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_CHARACTERS_NUMBER("Characters amount", new String[]{"Specify number of characters"}),
  LOREM_CHARACTERS_BETWEEN("Characters between", new String[]{
    "Specify minimal number of characters (e.g. 10)",
    "Specify maximal number of characters (e.g. 20)"}),
  LOREM_STRING("String", ArrayUtil.EMPTY_STRING_ARRAY),
  LOREM_STRING_NUMBER("String with letters amount", new String[]{"Specify number of letters"}),
  DIGIT("Digit", ArrayUtil.EMPTY_STRING_ARRAY),
  DIGIT_NUMBER("Amount of digits", new String[]{"Specify how many digits you want"}),
  RANDOM_NUMBER("Number", ArrayUtil.EMPTY_STRING_ARRAY),
  NUMBER_BETWEEN("Number between", new String[]{
    "Specify minimal number (e.g. 10)",
    "Specify maximal number (e.g. 500)"}),
  NUMBER_DOUBLE("Double between", new String[]{
    "Specify minimal number (e.g. 10)",
    "Specify maximal number (e.g. 70)"}),
  CONSTANT("Constant", new String[]{"Enter a constant to fill rows with it"}),
  REGEX("Regex", new String[]{"Enter a Regular Expression (RegEx) pattern (e.g. [A-Z]{5})"}),
  LETTERS("Letters", new String[]{"Enter a template string. Every question mark (?) will be replaced with a random lowercase letter (a-z)"});

  private final String uiLabel;
  private final String[] hints;

  GenerationType(String uiLabel, String[] hints) {
    this.uiLabel = uiLabel;
    this.hints = hints;
  }

  public String getUiLabel() {
    return uiLabel;
  }

  public String[] getHints() {
    return hints;
  }

  public static GenerationType getEnumByUiLabel(String text) {
    return ContainerUtil.find(values(), t -> t.getUiLabel().equals(text));
  }
}
