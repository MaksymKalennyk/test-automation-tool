package com.intellij.ide.recorder.server.service;

import com.intellij.ide.recorder.dto.web.RecordedAttribute;
import com.intellij.ide.recorder.dto.web.RecordedTag;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Merges a recorded {@code <switchToFrame>} action into the last {@code <switchToFrame>} block
 * already present in the scenario, instead of always appending a new wrapper.
 * <p>
 * The recorder wraps every in-iframe interaction in a {@code switchToFrame} tag whose child is the
 * real action (click, input, …). Without merging, consecutive actions inside the same frame each
 * produce their own duplicated {@code <switchToFrame>} block. This service detects when the last
 * element before {@code </web>} is a {@code switchToFrame} targeting the <em>same</em> frame and
 * folds the incoming action(s) into it. Nested frames are merged recursively at the deepest
 * matching frame. Anything else (different frame, an intervening non-frame command, no prior frame)
 * falls back to a plain append via the caller-supplied {@code appendFallback}.
 *
 * @author Bohdan Shakhov
 */
public final class FrameMergeService {

  private static final String FRAME_TAG = "switchToFrame";
  private static final String FRAME_OPEN = "<" + FRAME_TAG;
  private static final String FRAME_CLOSE = "</" + FRAME_TAG + ">";
  private static final String WEB_CLOSE_TAG = "</web>";
  private static final String COMMENT_ATTR = "comment";

  private static final String INPUT_TAG = "input";
  private static final String CLICK_TAG = "click";
  private static final String WAIT_TAG = "wait";
  private static final String IMAGE_TAG = "image";
  private static final String FULL_SCREEN_TAG = "fullScreen";
  private static final String LOCATOR_ATTR = "locator";
  // <wait> and <image>
  private static final int MAX_DECORATORS = 2;

  /**
   * Folds {@code incoming} (a {@code switchToFrame} tag) into the trailing frame block of
   * {@code scenarioContent} when they target the same frame and the block is the last element
   * before {@code </web>}. Otherwise returns {@code appendFallback}, which the caller uses to add a
   * fresh block exactly as before.
   *
   * @param scenarioContent the current scenario XML
   * @param incoming        the recorded {@code switchToFrame} tag
   * @param appendFallback  the scenario content produced by the normal append path
   * @return the merged scenario content, or {@code appendFallback} when no merge applies
   */
  public String appendOrMerge(final String scenarioContent, final RecordedTag incoming, final String appendFallback) {
    int webClosePos = lastUncommentedIndexOf(scenarioContent, WEB_CLOSE_TAG);
    if (webClosePos < 0) {
      return appendFallback;
    }

    int blockEnd = lastNonWhitespaceBefore(scenarioContent, webClosePos);
    if (blockEnd < 0 || !endsWithFrameClose(scenarioContent, blockEnd)) {
      return appendFallback;
    }

    int blockStart = findMatchingFrameOpen(scenarioContent, blockEnd);
    if (blockStart < 0) {
      return appendFallback;
    }

    String blockXml = scenarioContent.substring(blockStart, blockEnd);
    FrameNode existing = parseFragment(blockXml);
    if (existing == null) {
      return appendFallback;
    }

    FrameNode incomingNode = toFrameNode(incoming);
    if (!attrsEqualExceptComment(existing, incomingNode)) {
      return appendFallback;
    }

    mergeInto(existing, incomingNode);

    return scenarioContent.substring(0, blockStart) + serialize(existing) + scenarioContent.substring(blockEnd);
  }

  /**
   * Finds the last occurrence of {@code target} that is not located inside an XML comment, so a
   * commented-out {@code <web>} block is never treated as a merge target.
   */
  private static int lastUncommentedIndexOf(final String content, final String target) {
    int from = content.length();
    int idx;
    while ((idx = content.lastIndexOf(target, from - 1)) >= 0) {
      if (!isInsideComment(content, idx)) {
        return idx;
      }
      from = idx;
    }
    return -1;
  }

  private static boolean isInsideComment(final String content, final int index) {
    int commentOpen = content.lastIndexOf("<!--", index);
    if (commentOpen < 0) {
      return false;
    }
    int commentClose = content.indexOf("-->", commentOpen);
    return commentClose < 0 || commentClose > index;
  }

  private static int lastNonWhitespaceBefore(final String content, final int limit) {
    int pos = limit - 1;
    while (pos >= 0 && Character.isWhitespace(content.charAt(pos))) {
      pos--;
    }
    return pos < 0 ? -1 : pos + 1;
  }

  private static boolean endsWithFrameClose(final String content, final int endExclusive) {
    int start = endExclusive - FRAME_CLOSE.length();
    return start >= 0 && content.startsWith(FRAME_CLOSE, start);
  }

  private static int findMatchingFrameOpen(final String content, final int blockEnd) {
    int depth = 0;
    int cursor = blockEnd;
    while (cursor > 0) {
      int openPos = content.lastIndexOf(FRAME_OPEN, cursor - 1);
      int closePos = content.lastIndexOf(FRAME_CLOSE, cursor - 1);
      if (openPos < 0) {
        return -1;
      }
      if (closePos > openPos) {
        depth++;
        cursor = closePos;
      }
      else {
        cursor = openPos;
        char after = content.charAt(openPos + FRAME_OPEN.length());
        if (after != '>' && after != '/' && !Character.isWhitespace(after)) {
          continue;
        }
        depth--;
        if (depth == 0) {
          return openPos;
        }
      }
    }
    return -1;
  }

  private static void mergeInto(final FrameNode existing, final FrameNode incoming) {
    for (FrameNode child : incoming.children) {
      FrameNode last = existing.lastChild();
      if (FRAME_TAG.equals(child.tagName)
          && last != null && FRAME_TAG.equals(last.tagName)
          && attrsEqualExceptComment(last, child)) {
        mergeInto(last, child);
      }
      else {
        if (INPUT_TAG.equals(child.tagName)) {
          stripRedundantClick(existing, child);
        }
        existing.children.add(child);
      }
    }
  }

  private static void stripRedundantClick(final FrameNode frame, final FrameNode inputChild) {
    String locator = inputChild.attributes.get(LOCATOR_ATTR);
    if (locator == null || locator.isEmpty()) {
      return;
    }
    List<FrameNode> children = frame.children;
    int cursor = children.size() - 1;
    int decorators = 0;
    while (cursor >= 0 && decorators < MAX_DECORATORS && isDecorator(children.get(cursor))) {
      cursor--;
      decorators++;
    }
    if (cursor >= 0 && isRedundantClick(children.get(cursor), locator)) {
      children.subList(cursor, children.size()).clear();
    }
  }

  private static boolean isDecorator(final FrameNode node) {
    if (WAIT_TAG.equals(node.tagName)) {
      return true;
    }
    if (!IMAGE_TAG.equals(node.tagName)) {
      return false;
    }
    return node.children.stream().anyMatch(child -> FULL_SCREEN_TAG.equals(child.tagName));
  }

  private static boolean isRedundantClick(final FrameNode node, final String locator) {
    return CLICK_TAG.equals(node.tagName) && locator.equals(node.attributes.get(LOCATOR_ATTR));
  }

  private static boolean attrsEqualExceptComment(final FrameNode a, final FrameNode b) {
    return withoutComment(a.attributes).equals(withoutComment(b.attributes));
  }

  private static Map<String, String> withoutComment(final Map<String, String> attributes) {
    Map<String, String> copy = new LinkedHashMap<>(attributes);
    copy.remove(COMMENT_ATTR);
    return copy;
  }

  private static FrameNode toFrameNode(final RecordedTag tag) {
    FrameNode node = new FrameNode(tag.tagName());
    if (tag.comment() != null && !tag.comment().isEmpty()) {
      node.attributes.put(COMMENT_ATTR, tag.comment());
    }
    if (tag.value() != null && !tag.value().isEmpty()) {
      node.value = tag.value();
    }
    if (tag.attributes() != null) {
      for (RecordedAttribute attr : tag.attributes()) {
        if (attr.value() != null && !attr.value().isEmpty()) {
          node.attributes.put(attr.name(), attr.value());
        }
      }
    }
    if (tag.subTags() != null) {
      for (RecordedTag subTag : tag.subTags()) {
        node.children.add(toFrameNode(subTag));
      }
    }
    return node;
  }

  private static FrameNode parseFragment(final String fragment) {
    try {
      XMLInputFactory inputFactory = XMLInputFactory.newInstance();
      inputFactory.setProperty(XMLInputFactory.IS_COALESCING, Boolean.TRUE);
      XMLEventReader reader = inputFactory.createXMLEventReader(new StringReader(fragment));
      Deque<FrameNode> stack = new ArrayDeque<>();
      FrameNode root = null;
      while (reader.hasNext()) {
        XMLEvent event = reader.nextEvent();
        if (event.isStartElement()) {
          StartElement startElement = event.asStartElement();
          FrameNode node = new FrameNode(startElement.getName().getLocalPart());
          startElement.getAttributes().forEachRemaining(attribute ->
            node.attributes.put(attribute.getName().getLocalPart(), attribute.getValue()));
          if (!stack.isEmpty()) {
            stack.peek().children.add(node);
          } else {
            root = node;
          }
          stack.push(node);
        }
        else if (event.isEndElement()) {
          if (!stack.isEmpty()) stack.pop();
        }
        else if (event.isCharacters()) {
          Characters characters = event.asCharacters();
          if (!characters.isWhiteSpace() && !stack.isEmpty()) {
            stack.peek().value = characters.getData();
          }
        }
      }
      reader.close();
      return root;
    }
    catch (XMLStreamException e) {
      return null;
    }
  }

  private static String serialize(final FrameNode node) {
    StringBuilder sb = new StringBuilder("<").append(node.tagName);
    for (Map.Entry<String, String> attr : node.attributes.entrySet()) {
      sb.append(" ").append(attr.getKey()).append("=\"").append(escapeXml(attr.getValue())).append("\"");
    }
    boolean hasValue = node.value != null && !node.value.isEmpty();
    if (node.children.isEmpty() && !hasValue) {
      sb.append("/>");
    }
    else {
      sb.append(">");
      if (hasValue) {
        sb.append(escapeXml(node.value));
      }
      for (FrameNode child : node.children) {
        sb.append(serialize(child));
      }
      sb.append("</").append(node.tagName).append(">");
    }
    return sb.toString();
  }

  private static String escapeXml(final String value) {
    return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
  }

  private static final class FrameNode {

    private final String tagName;
    private final Map<String, String> attributes = new LinkedHashMap<>();
    private final List<FrameNode> children = new ArrayList<>();
    private String value;

    private FrameNode(final String tagName) {
      this.tagName = tagName;
    }

    private FrameNode lastChild() {
      return children.isEmpty() ? null : children.get(children.size() - 1);
    }
  }
}
