// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import java.util.Locale;

public final class ScenarioXmlFormatter {

  private static final int INLINE_ATTRS_MAX = 2;
  private static final int INLINE_WIDTH_LIMIT = 100;
  private static final boolean INLINE_ONLY_EMPTY = true;

  private static final int EXTRA_CAP_MIN = 256;
  private static final int EXTRA_CAP_DIV = 20;

  public static String getCleanRawText(String content) {
    if (content == null || content.isEmpty()) {
      return "";
    }
    String[] lines = content.split("\n", -1);
    int minIndent = Integer.MAX_VALUE;
    for (String line : lines) {
      minIndent = calculateLineMinIndent(line, minIndent);
    }
    if (minIndent == Integer.MAX_VALUE) {
      minIndent = 0;
    }
    return buildCleanRawText(lines, minIndent);
  }

  public static String makePrettyXml(String xml, int indentSpaces) {
    if (xml == null || xml.isBlank()) {
      return xml;
    }
    String withTagNewlines = insertNewlinesBetweenTags(xml);
    String withDepthIndent = indentByDepth(withTagNewlines, indentSpaces);
    return layoutAttributes(withDepthIndent);
  }

  private static int calculateLineMinIndent(String line, int minIndent) {
    if (line.trim().isEmpty()) {
      return minIndent;
    }
    int count = 0;
    while (count < line.length() && (line.charAt(count) == ' ' || line.charAt(count) == '\t')) {
      count++;
    }
    return Math.min(minIndent, count);
  }

  private static String buildCleanRawText(String[] lines, int minIndent) {
    int start = 0;
    int end = lines.length - 1;
    while (start <= end && lines[start].trim().isEmpty()) {
      start++;
    }
    while (end >= start && lines[end].trim().isEmpty()) {
      end--;
    }
    if (start > end) {
      return "";
    }
    return buildCleanRawLines(lines, start, end, minIndent);
  }

  private static String buildCleanRawLines(String[] lines, int start, int end, int minIndent) {
    StringBuilder builder = new StringBuilder();
    for (int index = start; index <= end; index++) {
      if (index > start) {
        builder.append('\n');
      }
      String line = lines[index];
      if (!line.trim().isEmpty()) {
        builder.append(line.length() >= minIndent ? line.substring(minIndent) : line);
      }
    }
    return builder.toString();
  }

  private static class NewlineState {
    StringBuilder builder;
    boolean insideTag = false;
    boolean insideAttribute = false;
    char currentQuote = 0;

    NewlineState(int capacity) {
      this.builder = new StringBuilder(capacity);
    }
  }

  private static String insertNewlinesBetweenTags(String xml) {
    NewlineState state = new NewlineState(initialCapacity(xml));
    for (int index = 0; index < xml.length(); index++) {
      processNewlineCharacter(xml, index, state);
    }
    return state.builder.toString();
  }

  private static void processNewlineCharacter(String xml, int index, NewlineState state) {
    char character = xml.charAt(index);
    checkRawTagEnd(xml, index, state, character);
    state.builder.append(character);
    if (!state.insideTag) {
      if (character == '<') {
        state.insideTag = true;
      }
    } else {
      processTagContentForNewlines(xml, index, state, character);
    }
  }

  private static boolean isRawTagName(String name) {
    if (name == null) {
      return false;
    }
    String lower = name.toLowerCase(Locale.ROOT);
    return lower.equals("raw") ||
           lower.equals("value") ||
           lower.equals("message");
  }

  private static void checkRawTagEnd(String xml, int index, NewlineState state, char character) {
    if (!state.insideTag && character == '<' && hasNextChar(xml, index)) {
      if (xml.charAt(index + 1) == '/') {
        String name = readNameAhead(xml, index + 2);
        if (isRawTagName(name)) {
          ensureBefore(state.builder);
        }
      }
    }
  }

  private static void processTagContentForNewlines(String xml, int index, NewlineState state, char character) {
    if (state.insideAttribute) {
      if (character == state.currentQuote) {
        state.insideAttribute = false;
      }
    } else {
      handleTagContentWithoutAttribute(xml, index, state, character);
    }
  }

  private static void handleTagContentWithoutAttribute(String xml, int index, NewlineState state, char character) {
    if (character == '"' || character == '\'') {
      state.insideAttribute = true;
      state.currentQuote = character;
    } else if (character == '>') {
      state.insideTag = false;
      if (hasNextChar(xml, index) && xml.charAt(index + 1) == '<') {
        state.builder.append('\n');
      }
    }
  }

  private static class IndentState {
    StringBuilder builder;
    int depth = 0;
    boolean atLineStart = true;
    boolean insideTag = false;
    boolean insideAttribute = false;
    boolean isClosingTag = false;
    char currentQuote = 0;
    boolean insideComment = false;
    boolean insideRaw = false;
    StringBuilder tagNameBuffer = new StringBuilder(64);

    IndentState(int capacity) {
      this.builder = new StringBuilder(capacity);
    }
  }

  private static String indentByDepth(String xml, int indentStepSpaces) {
    IndentState state = new IndentState(initialCapacity(xml));
    int index = 0;
    while (index < xml.length()) {
      index = processIndentCharacter(xml, index, indentStepSpaces, state);
    }
    return state.builder.toString();
  }

  private static int processIndentCharacter(String xml, int index, int indentStepSpaces, IndentState state) {
    if (state.atLineStart) {
      index = handleLineStart(xml, index, indentStepSpaces, state);
    }
    if (index >= xml.length()) {
      return index;
    }
    char character = xml.charAt(index);
    state.builder.append(character);
    if (character == '\n') {
      state.atLineStart = true;
    }
    if (state.insideComment) {
      return handleInsideComment(xml, index, state);
    }
    if (state.insideRaw) {
      return processRawBlock(xml, index, indentStepSpaces, state);
    }
    return processNormalTag(xml, index, state, character);
  }

  private static int handleInsideComment(String xml, int index, IndentState state) {
    if (isCommentEnd(xml, index)) {
      state.insideComment = false;
    }
    return index + 1;
  }

  private static int handleLineStart(String xml, int index, int indentStepSpaces, IndentState state) {
    int nextIndex = skipSpacesAndTabs(xml, index);
    if (nextIndex < xml.length() && xml.charAt(nextIndex) == '<' && !state.insideRaw) {
      index = appendTagIndent(xml, nextIndex, indentStepSpaces, state);
    } else {
      index = copySpacesToBuilder(xml, index, nextIndex, state.builder);
    }
    state.atLineStart = false;
    return index;
  }

  private static int appendTagIndent(String xml, int nextIndex, int indentStepSpaces, IndentState state) {
    if (isTag(xml, nextIndex, "tags")) {
      ensureNoGap(state.builder);
    }
    boolean isClosingAhead = (hasNextChar(xml, nextIndex) && xml.charAt(nextIndex + 1) == '/');
    int effectiveDepth = isClosingAhead ? Math.max(0, state.depth - 1) : state.depth;
    appendIndent(state.builder, effectiveDepth * indentStepSpaces);
    return nextIndex;
  }

  private static int copySpacesToBuilder(String xml, int index, int nextIndex, StringBuilder builder) {
    while (index < nextIndex) {
      builder.append(xml.charAt(index));
      index++;
    }
    return index;
  }

  private static int processRawBlock(String xml, int index, int indentStepSpaces, IndentState state) {
    int endIndex = findRawTagEnd(xml, index);
    if (endIndex != -1) {
      state.builder.deleteCharAt(state.builder.length() - 1);
      int closeIndex = xml.indexOf('>', endIndex);
      if (closeIndex == -1) {
        closeIndex = endIndex + 5;
      }
      String content = xml.substring(index, endIndex);
      formatRawContent(getCleanRawText(content), indentStepSpaces, state);
      state.builder.append(xml, endIndex, closeIndex + 1);
      state.insideRaw = false;
      state.atLineStart = false;
      return closeIndex + 1;
    }
    return index + 1;
  }

  private static int findRawTagEnd(String xml, int index) {
    for (int searchIndex = index; searchIndex <= xml.length() - 5; searchIndex++) {
      if (xml.charAt(searchIndex) == '<' && xml.charAt(searchIndex + 1) == '/') {
        String name = readNameAhead(xml, searchIndex + 2);
        if (isRawTagName(name)) {
          return searchIndex;
        }
      }
    }
    return -1;
  }

  private static void formatRawContent(String stripped, int indentStepSpaces, IndentState state) {
    if (!stripped.isEmpty()) {
      if (!state.builder.isEmpty() && state.builder.charAt(state.builder.length() - 1) != '\n') {
        state.builder.append('\n');
      }
      String[] lines = stripped.split("\n", -1);
      for (String line : lines) {
        appendIndent(state.builder, (state.depth + 1) * indentStepSpaces);
        state.builder.append(line);
        state.builder.append('\n');
      }
      appendIndent(state.builder, state.depth * indentStepSpaces);
    }
  }

  private static int processNormalTag(String xml, int index, IndentState state, char character) {
    if (!state.insideTag) {
      checkTagStart(xml, index, state, character);
    } else {
      handleTagContent(xml, index, state, character);
    }
    return index + 1;
  }

  private static void checkTagStart(String xml, int index, IndentState state, char character) {
    if (character == '<') {
      if (isCommentStart(xml, index)) {
        state.insideComment = true;
        return;
      }
      state.insideTag = true;
      state.isClosingTag = (hasNextChar(xml, index) && xml.charAt(index + 1) == '/');
      state.tagNameBuffer.setLength(0);
    }
  }

  private static void handleTagContent(String xml, int index, IndentState state, char character) {
    if (state.insideAttribute) {
      if (character == state.currentQuote) {
        state.insideAttribute = false;
      }
    } else {
      if (character == '"' || character == '\'') {
        state.insideAttribute = true;
        state.currentQuote = character;
      } else {
        captureTagNameIfNeeded(xml, index, state.tagNameBuffer);
        if (character == '>') {
          handleTagEnd(xml, index, state);
        }
      }
    }
  }

  private static void handleTagEnd(String xml, int index, IndentState state) {
    boolean isSelfClosing = (index > 0 && xml.charAt(index - 1) == '/');
    if (!state.isClosingTag && !isSelfClosing) {
      handleOpenTagEnd(xml, index, state);
    } else if (state.isClosingTag) {
      state.depth = Math.max(0, state.depth - 1);
    }
    state.insideTag = false;
  }

  private static void handleOpenTagEnd(String xml, int index, IndentState state) {
    if (isRawTagName(state.tagNameBuffer.toString())) {
      if (!hasAfter(xml, index)) {
        state.builder.append('\n');
      }
      state.atLineStart = true;
      state.insideRaw = true;
    } else {
      state.depth++;
    }
  }

  private static class LayoutState {
    StringBuilder builder;
    int column = 0;
    boolean insideTag = false;
    boolean insideAttributeValue = false;
    char quoteCharacter = 0;
    int attributeIndexInTag = 0;
    int indentColumn = 0;
    boolean inlineThisTag = false;

    LayoutState(int capacity) {
      this.builder = new StringBuilder(capacity);
    }
  }

  private static String layoutAttributes(String xml) {
    LayoutState state = new LayoutState(initialCapacity(xml));
    int index = 0;
    while (index < xml.length()) {
      index = processLayoutCharacter(xml, index, state);
    }
    return state.builder.toString();
  }

  private static int processLayoutCharacter(String xml, int index, LayoutState state) {
    char character = xml.charAt(index);
    if (!state.insideTag) {
      return processOutsideTag(xml, index, state, character);
    } else {
      return processInsideTag(xml, index, state, character);
    }
  }

  private static int processOutsideTag(String xml, int index, LayoutState state, char character) {
    if (character == '<' && hasNextChar(xml, index)) {
      char nextCharacter = xml.charAt(index + 1);
      if (isSpecialTagStart(nextCharacter)) {
        state.builder.append(character);
        state.column++;
        return index + 1;
      }
      return processTagOpen(xml, index, state);
    } else {
      state.builder.append(character);
      state.column = updateColumn(state.column, character);
      return index + 1;
    }
  }

  private static int processTagOpen(String xml, int index, LayoutState state) {
    state.insideTag = true;
    state.builder.append('<');
    state.column++;
    index++;
    index = appendTagIdentifier(xml, index, state);
    state.inlineThisTag = shouldInlineAttributes(xml, index, state.column);
    state.indentColumn = state.column + 1;
    return index;
  }

  private static int appendTagIdentifier(String xml, int index, LayoutState state) {
    while (index < xml.length()) {
      char character = xml.charAt(index);
      if (Character.isWhitespace(character) || character == '>' || character == '/') {
        break;
      }
      state.builder.append(character);
      state.column++;
      index++;
    }
    return index;
  }

  private static int processInsideTag(String xml, int index, LayoutState state, char character) {
    if (state.insideAttributeValue) {
      return processInsideAttributeValue(state, index, character);
    }
    if (character == '"' || character == '\'') {
      return startAttributeValue(state, index, character);
    }
    if (character == '>' || isSelfClosingEnd(xml, index)) {
      return processTagEnd(xml, index, state, character);
    }
    if (Character.isWhitespace(character)) {
      return processLayoutWhitespace(xml, index, state, character);
    }
    state.builder.append(character);
    state.column++;
    return index + 1;
  }

  private static int processInsideAttributeValue(LayoutState state, int index, char character) {
    state.builder.append(character);
    if (character == state.quoteCharacter) {
      state.insideAttributeValue = false;
    }
    state.column = updateColumn(state.column, character);
    return index + 1;
  }

  private static int startAttributeValue(LayoutState state, int index, char character) {
    state.insideAttributeValue = true;
    state.quoteCharacter = character;
    state.builder.append(character);
    state.column++;
    return index + 1;
  }

  private static int processTagEnd(String xml, int index, LayoutState state, char character) {
    if (character == '>') {
      return closeTag(state, index, character);
    }
    return closeSelfClosingTag(state, index);
  }

  private static int closeTag(LayoutState state, int index, char character) {
    state.insideTag = false;
    state.attributeIndexInTag = 0;
    state.builder.append(character);
    state.column++;
    return index + 1;
  }

  private static int closeSelfClosingTag(LayoutState state, int index) {
    state.insideTag = false;
    state.attributeIndexInTag = 0;
    state.builder.append("/>");
    state.column += 2;
    return index + 2;
  }

  private static int processLayoutWhitespace(String xml, int index, LayoutState state, char character) {
    int nextIndex = skipWhitespace(xml, index);
    if (nextIndex < xml.length()) {
      char nextCharacter = xml.charAt(nextIndex);
      if (nextCharacter == '>' || isSelfClosingEnd(xml, nextIndex)) {
        return nextIndex;
      }
      applyWhitespaceFormatting(state);
      state.attributeIndexInTag++;
      return nextIndex;
    }
    state.builder.append(character);
    state.column = updateColumn(state.column, character);
    return index + 1;
  }

  private static void applyWhitespaceFormatting(LayoutState state) {
    if (state.inlineThisTag) {
      state.builder.append(' ');
      state.column++;
    } else {
      applyMultilineWhitespaceFormatting(state);
    }
  }

  private static void applyMultilineWhitespaceFormatting(LayoutState state) {
    if (state.attributeIndexInTag == 0) {
      state.builder.append(' ');
      state.column++;
    } else {
      state.builder.append('\n');
      appendIndent(state.builder, state.indentColumn);
      state.column = state.indentColumn;
    }
  }

  private static class InlineState {
    int width;
    int attributeCount = 0;
    boolean selfClosing = false;

    InlineState(int initialWidth) {
      this.width = initialWidth;
    }
  }

  private static boolean shouldInlineAttributes(String xml, int fromIndex, int currentColumn) {
    int index = skipWhitespace(xml, fromIndex);
    if (index >= xml.length()) {
      return false;
    }
    InlineState state = new InlineState(currentColumn);
    while (index < xml.length()) {
      index = processInlineCharacter(xml, index, state);
      if (index == -1) {
        return false;
      }
      if (state.selfClosing || (index < xml.length() && xml.charAt(index) == '>')) {
        break;
      }
    }
    if (INLINE_ONLY_EMPTY && !state.selfClosing) {
      return false;
    }
    return state.width <= INLINE_WIDTH_LIMIT;
  }

  private static int processInlineCharacter(String xml, int index, InlineState state) {
    char character = xml.charAt(index);
    if (character == '>') {
      state.width += 1;
      return index;
    }
    if (isSelfClosingEnd(xml, index)) {
      state.width += 2;
      state.selfClosing = true;
      return index;
    }
    if (!Character.isWhitespace(character)) {
      return processInlineAttribute(xml, index, state);
    }
    return index + 1;
  }

  private static int processInlineAttribute(String xml, int index, InlineState state) {
    state.width += 1;
    state.attributeCount++;
    if (state.attributeCount > INLINE_ATTRS_MAX) {
      return -1;
    }
    index = measureAttributeName(xml, index, state);
    if (index == -1) {
      return -1;
    }
    index = skipWhitespace(xml, index);
    if (index < xml.length() && xml.charAt(index) == '=') {
      return measureAttributeValue(xml, index, state);
    }
    return index;
  }

  private static int measureAttributeName(String xml, int index, InlineState state) {
    while (index < xml.length()) {
      char character = xml.charAt(index);
      if (Character.isWhitespace(character) || character == '=' || character == '>' || isSelfClosingEnd(xml, index)) {
        break;
      }
      state.width++;
      if (state.width > INLINE_WIDTH_LIMIT) {
        return -1;
      }
      index++;
    }
    return index;
  }

  private static int measureAttributeValue(String xml, int index, InlineState state) {
    state.width++;
    index++;
    index = skipWhitespace(xml, index);
    if (index < xml.length() && (xml.charAt(index) == '"' || xml.charAt(index) == '\'')) {
      char quote = xml.charAt(index);
      state.width++;
      index++;
      return measureAttributeValueContent(xml, index, quote, state);
    }
    return index;
  }

  private static int measureAttributeValueContent(String xml, int index, char quote, InlineState state) {
    while (index < xml.length()) {
      char character = xml.charAt(index);
      state.width++;
      if (state.width > INLINE_WIDTH_LIMIT) {
        return -1;
      }
      index++;
      if (character == quote) {
        break;
      }
    }
    return index;
  }

  private static int initialCapacity(String text) {
    int extra = Math.max(EXTRA_CAP_MIN, text.length() / EXTRA_CAP_DIV);
    return text.length() + extra;
  }

  private static boolean hasNextChar(String text, int index) {
    return (index + 1) < text.length();
  }

  private static int updateColumn(int column, char character) {
    if (character == '\n') {
      return 0;
    }
    return column + 1;
  }

  private static int skipWhitespace(String text, int index) {
    while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
      index++;
    }
    return index;
  }

  private static int skipSpacesAndTabs(String text, int index) {
    while (index < text.length()) {
      char character = text.charAt(index);
      if (character == ' ' || character == '\t') {
        index++;
      } else {
        break;
      }
    }
    return index;
  }

  private static boolean isSelfClosingEnd(String text, int index) {
    if ((index + 1) < text.length()) {
      if (text.charAt(index) == '/' && text.charAt(index + 1) == '>') {
        return true;
      }
    }
    return false;
  }

  private static boolean isCommentStart(String text, int index) {
    if ((index + 3) < text.length()) {
      if (text.charAt(index) == '<' && text.charAt(index + 1) == '!' && text.charAt(index + 2) == '-' && text.charAt(index + 3) == '-') {
        return true;
      }
    }
    return false;
  }

  private static boolean isCommentEnd(String text, int index) {
    if (index >= 2) {
      if (text.charAt(index) == '>' && text.charAt(index - 1) == '-' && text.charAt(index - 2) == '-') {
        return true;
      }
    }
    return false;
  }

  private static String readNameAhead(String text, int fromIndex) {
    StringBuilder nameBuilder = new StringBuilder(16);
    int nextIndex = fromIndex;
    while (nextIndex < text.length()) {
      char character = text.charAt(nextIndex);
      if (isNameChar(character)) {
        nameBuilder.append(character);
        nextIndex++;
      } else {
        break;
      }
    }
    return nameBuilder.toString();
  }

  private static boolean isNameChar(char character) {
    if (Character.isLetterOrDigit(character)) {
      return true;
    }
    if (character == '-' || character == '_' || character == ':') {
      return true;
    }
    return false;
  }

  private static boolean isSpecialTagStart(char nextAfterLt) {
    if (nextAfterLt == '/' || nextAfterLt == '!' || nextAfterLt == '?') {
      return true;
    }
    return false;
  }

  private static void appendIndent(StringBuilder builder, int count) {
    builder.append(" ".repeat(Math.max(0, count)));
  }

  private static boolean hasAfter(String text, int index) {
    int nextIndex = index + 1;
    if (nextIndex >= text.length()) {
      return false;
    }
    char character = text.charAt(nextIndex);
    if (character == '\n') {
      return true;
    }
    return character == '\r' && (nextIndex + 1 < text.length()) && text.charAt(nextIndex + 1) == '\n';
  }

  private static void ensureBefore(StringBuilder builder) {
    int searchIndex = builder.length() - 1;
    while (searchIndex >= 0 && (builder.charAt(searchIndex) == ' ' || builder.charAt(searchIndex) == '\t')) {
      searchIndex--;
    }
    builder.setLength(searchIndex + 1);
    if (searchIndex < 0 || builder.charAt(searchIndex) != '\n') {
      builder.append('\n');
    }
  }

  private static boolean isTag(String xml, int index, String tagName) {
    int start = index + 1;
    if (start < xml.length() && xml.charAt(start) == '/') {
      start++;
    }
    if (start + tagName.length() > xml.length()) {
      return false;
    }
    if (!xml.regionMatches(start, tagName, 0, tagName.length())) {
      return false;
    }
    if (start + tagName.length() < xml.length()) {
      char character = xml.charAt(start + tagName.length());
      return Character.isWhitespace(character) || character == '>' || character == '/';
    }
    return true;
  }

  private static void ensureNoGap(StringBuilder builder) {
    int searchIndex = builder.length() - 1;
    if (searchIndex >= 0 && builder.charAt(searchIndex) == '\n') {
      searchIndex = skipSpacesBackward(builder, searchIndex - 1);
      if (searchIndex >= 0 && builder.charAt(searchIndex) == '\n') {
        builder.setLength(searchIndex + 1);
      }
    }
  }

  private static int skipSpacesBackward(StringBuilder builder, int searchIndex) {
    while (searchIndex >= 0) {
      char character = builder.charAt(searchIndex);
      if (character == ' ' || character == '\t') {
        searchIndex--;
      } else {
        break;
      }
    }
    return searchIndex;
  }

  private static void captureTagNameIfNeeded(String xml, int index, StringBuilder tagNameBuffer) {
    if (tagNameBuffer.isEmpty()) {
      if (isTagStart(xml, index)) {
        captureTagName(xml, index, tagNameBuffer);
      }
    }
  }

  private static boolean isTagStart(String xml, int index) {
    if (index - 1 >= 0 && xml.charAt(index - 1) == '<') {
      return true;
    }
    return index - 2 >= 0 && xml.charAt(index - 2) == '<' && xml.charAt(index - 1) == '/';
  }

  private static void captureTagName(String xml, int index, StringBuilder tagNameBuffer) {
    int nextIndex = index;
    while (nextIndex < xml.length()) {
      char character = xml.charAt(nextIndex);
      if (Character.isWhitespace(character) || character == '>' || character == '/') {
        break;
      }
      tagNameBuffer.append(character);
      nextIndex++;
    }
  }
}
