package com.intellij.ide.recorder.server.service;

import com.intellij.ide.recorder.dto.web.RecordedAttribute;
import com.intellij.ide.recorder.dto.web.RecordedTag;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes a redundant {@code <click>} command — and any recorder-appended decorators that
 * follow it — when an {@code <input>} command targeting the same locator arrives next.
 * <p>
 * Browsers emit a focus-click before every input interaction. The recorder may also append
 * a {@code <wait>} and/or a fullscreen {@code <image>} after each click as automatic
 * decorators. When the click is redundant, all three must be removed together so no
 * orphaned decorator tags are left in the scenario.
 * <p>
 * Removal only happens when the sequence directly before {@code </web>} is:
 * {@code <click locator="X"/>} → (optional) {@code <wait .../>} → (optional)
 * {@code <image ...><fullScreen.../></image>} and the incoming input carries the same
 * locator {@code X}. Any other intervening command means the click was intentional and
 * is left untouched.
 */
public final class InputCommandProcessor {

  private static final Set<String> INPUT_COMMANDS = Set.of("input");
  private static final Pattern LOCATOR_ATTR_PATTERN = Pattern.compile("locator=\"([^\"]*)\"");
  private static final String WEB_CLOSE_TAG = "</web>";

  public String processPreviousClick(final String scenarioContent, final RecordedTag incomingTag) {
    if (!INPUT_COMMANDS.contains(incomingTag.tagName())) return scenarioContent;
    String incomingLocator = extractLocatorAttribute(incomingTag);
    if (incomingLocator == null || incomingLocator.isEmpty()) return scenarioContent;
    return removeClickWithDecorators(scenarioContent, incomingLocator);
  }

  private String removeClickWithDecorators(final String content, final String locator) {
    int webClosePos = content.lastIndexOf(WEB_CLOSE_TAG);
    if (webClosePos < 0) return content;
    ScanState state = new ScanState(webClosePos);
    while (state.hasCapacity()) {
      ElementRange range = findPreviousElementRange(content, state.scanBoundary);
      if (range == null) return content;
      String result = processElement(content, locator, range, state);
      if (result != null) return result;
    }
    return content;
  }

  private String processElement(final String content, final String locator,
                                 final ElementRange range, final ScanState state) {
    String elementContent = range.contentOf(content);
    ElementType type = ElementType.classify(elementContent);
    if (type.isDecorator()) {
      state.collectDecorator(range);
      return null;
    }
    if (type == ElementType.CLICK) {
      return applyRemoval(content, locator, range, state, elementContent);
    }
    return content;
  }

  private String applyRemoval(final String content, final String locator,
                               final ElementRange range, final ScanState state,
                               final String elementContent) {
    if (!locator.equals(extractLocatorFromXml(elementContent))) return content;
    return content.substring(0, range.start()) + content.substring(state.removalEndFor(range));
  }

  private ElementRange findPreviousElementRange(final String content, final int boundary) {
    int pos = scanBackToLastChar(content, boundary - 1);
    if (pos < 0) return null;
    int lineTerminator = content.indexOf('\n', pos);
    int endExclusive = lineTerminator >= 0 ? lineTerminator + 1 : pos + 1;
    int lineStart = content.lastIndexOf('\n', pos) + 1;
    String lastLine = content.substring(lineStart, pos + 1).trim();
    if (lastLine.startsWith("</")) return resolveBlockElement(content, lastLine, lineStart, endExclusive);
    return new ElementRange(lineStart, endExclusive);
  }

  private int scanBackToLastChar(final String content, final int from) {
    int pos = from;
    while (pos >= 0 && Character.isWhitespace(content.charAt(pos))) pos--;
    return pos;
  }

  private ElementRange resolveBlockElement(final String content, final String lastLine,
                                            final int lineStart, final int endExclusive) {
    String tagName = extractClosingTagName(lastLine);
    if (tagName == null) return null;
    int openTagPos = content.lastIndexOf("<" + tagName, lineStart - 1);
    if (openTagPos < 0) return null;
    int openLineStart = content.lastIndexOf('\n', openTagPos) + 1;
    return new ElementRange(openLineStart, endExclusive);
  }

  private String extractClosingTagName(final String closingTag) {
    int nameEnd = closingTag.indexOf('>', 2);
    if (nameEnd < 0) return null;
    String name = closingTag.substring(2, nameEnd).trim();
    return name.isEmpty() ? null : name;
  }

  private String extractLocatorFromXml(final String xmlContent) {
    Matcher matcher = LOCATOR_ATTR_PATTERN.matcher(xmlContent);
    return matcher.find() ? matcher.group(1) : null;
  }

  private String extractLocatorAttribute(final RecordedTag tag) {
    List<RecordedAttribute> attributes = tag.attributes();
    if (attributes == null) return null;
    return attributes.stream()
      .filter(attr -> "locator".equals(attr.name()))
      .map(RecordedAttribute::value)
      .findFirst()
      .orElse(null);
  }

  private static final class ScanState {

    int scanBoundary;
    private int lastDecoratorEnd = -1;
    private int decoratorsFound = 0;

    ScanState(final int initialBoundary) {
      scanBoundary = initialBoundary;
    }

    boolean hasCapacity() {
      return decoratorsFound <= ElementType.maxDecoratorCount();
    }

    void collectDecorator(final ElementRange range) {
      if (lastDecoratorEnd < 0) lastDecoratorEnd = range.end();
      decoratorsFound++;
      scanBoundary = range.start();
    }

    int removalEndFor(final ElementRange range) {
      return lastDecoratorEnd >= 0 ? lastDecoratorEnd : range.end();
    }
  }
}
