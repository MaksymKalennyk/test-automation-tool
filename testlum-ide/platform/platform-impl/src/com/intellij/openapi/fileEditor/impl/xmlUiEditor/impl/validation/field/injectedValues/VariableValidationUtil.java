// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.injectedValues;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.XMLUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator.rules.impl.NonExistedVariationsFileRule;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionItem;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.SuggestionProvider;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.AutocompleteLabeledTextField;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.ui.component.LabeledTextField;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testlum.impl.TestlumNodeNamesBundle;
import com.intellij.ui.DocumentAdapter;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.text.BadLocationException;
import javax.swing.text.Highlighter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class VariableValidationUtil {

  private static final Pattern INJECTED_VALUE_PATTERN = Pattern.compile("\\{\\{([^}]+?)}}");
  private static final Highlighter.HighlightPainter INVALID_PAINTER = new InvalidVariableHighlightPainter();

  private VariableValidationUtil() {}

  /**
   * Attaches variable/vatiation existence validation:
   *  - highlights every invalid {{var}} token with red underline + background
   *  - revalidates live on text change and when suggestions list updates
   */
  public static void attachVariableValidation(final LabeledTextField field, final SuggestionProvider provider) {
    field.getDocument().addDocumentListener(new DocumentAdapter() {
      @Override
      protected void textChanged(@NotNull DocumentEvent e) {
        SwingUtilities.invokeLater(() -> refreshHighlights(field, provider));
      }
    });
    provider.addSuggestionsChangeListener(newSuggestions ->
            SwingUtilities.invokeLater(() -> refreshHighlights(field, provider)));
    SwingUtilities.invokeLater(() -> refreshHighlights(field, provider));
    if (field instanceof AutocompleteLabeledTextField autocompleteField) {
      autocompleteField.setValidationTooltipSupplier(() -> buildInvalidVariablesTooltip(field.getText(), provider));
    }
  }

  public static boolean shouldRevalidateInjectedValuesOnColumnRename(final XmlPreviewFileEditor editor,
                                                                     final VirtualFile changedVirtualFile) {
    Optional<String> variationsValue = NonExistedVariationsFileRule.getVariationNodeValue(editor.getDOMDocument());
    return (variationsValue.isPresent() && changedVirtualFile.getName().startsWith(variationsValue.get()))
           || XMLUtil.findNodeByName(TestlumNodeNamesBundle.message("node.include"), editor.getDOMDocument(), true) != null;
  }

  private static String buildInvalidVariablesTooltip(String text, SuggestionProvider provider) {
    List<InvalidTokenRange> invalidRanges = findRangesWithInvalidInjectedValues(text, provider);
    if (invalidRanges.isEmpty()) {
      return null;
    } else {
      List<String> badInjectedValues = new ArrayList<>();
      for (InvalidTokenRange range : invalidRanges) {
        badInjectedValues.add(text.substring(range.startIndex(), range.endIndex()));
      }
      return "Injected value does not exist: " + String.join(", ", badInjectedValues);
    }
  }

  private static void refreshHighlights(final JTextField textField, final SuggestionProvider provider) {
    Highlighter highlighter = textField.getHighlighter();
    removeErrorHighlight(highlighter);
    String fieldText = textField.getText();
    if (StringUtil.isEmptyOrSpaces(fieldText)) {
      return;
    }
    List<InvalidTokenRange> invalidRanges = findRangesWithInvalidInjectedValues(fieldText, provider);
    for (InvalidTokenRange range : invalidRanges) {
      try {
        highlighter.addHighlight(range.startIndex(), range.endIndex(), INVALID_PAINTER);
      } catch (BadLocationException ignored) {

      }
    }
  }

  private static void removeErrorHighlight(final Highlighter highlighter) {
    for (Highlighter.Highlight highlight : highlighter.getHighlights()) {
      if (highlight.getPainter() instanceof InvalidVariableHighlightPainter) {
        highlighter.removeHighlight(highlight);
      }
    }
  }

  private static List<InvalidTokenRange> findRangesWithInvalidInjectedValues(final String text, final SuggestionProvider provider) {
    if (StringUtil.isEmptyOrSpaces(text)) {
      return List.of();
    }
    List<SuggestionItem> suggestionsFromProvider = provider.getSuggestions();
    Set<String> available = suggestionsFromProvider.stream()
      .map(SuggestionItem::getSuggestion)
      .collect(Collectors.toSet());

    List<InvalidTokenRange> invalidRanges = new ArrayList<>();
    Matcher injectedValueMatcher = INJECTED_VALUE_PATTERN.matcher(text);
    while (injectedValueMatcher.find()) {
      String valueWithCurlyBraces = injectedValueMatcher.group();
      String injectedValueName = injectedValueMatcher.group(1);
      boolean foundMatchForTokenWithCurlyBraces = available.contains(valueWithCurlyBraces);
      boolean foundMatchForInjectedValueName = available.contains(injectedValueName);
      if (!foundMatchForTokenWithCurlyBraces && !foundMatchForInjectedValueName) {
        invalidRanges.add(new InvalidTokenRange(injectedValueMatcher.start(), injectedValueMatcher.end()));
      }
    }
    return invalidRanges;
  }

  private record InvalidTokenRange(int startIndex, int endIndex) {}
}
