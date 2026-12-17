package com.intellij.ide.recorder.server.service;

import com.intellij.ide.recorder.dto.web.RecordedAttribute;
import com.intellij.ide.recorder.dto.web.RecordedLocator;
import com.intellij.ide.recorder.dto.web.RecordedTag;
import com.intellij.ide.recorder.util.xml.LocatorRequestToXmlGenerator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ScenarioSyncService {

  private static final String FRAME_TAG = "switchToFrame";

  private final LocatorFileMergeService locatorFileMergeService = new LocatorFileMergeService();
  private final InputCommandProcessor commandDeduplicator = new InputCommandProcessor();
  private final FrameMergeService frameMergeService = new FrameMergeService();

  public void addNewTag(final RecordedTag recordedTag, final Path currentScenarioPath) {
    try {
      addToScenario(recordedTag, currentScenarioPath);

      List<RecordedLocator> recordedLocators = collectLocatorRequests(recordedTag);
      if (!recordedLocators.isEmpty()) {
        locatorFileMergeService.mergeToLocatorFile(recordedLocators);
        prettifyLocatorFiles(recordedLocators);
      }
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private void addToScenario(final RecordedTag recordedTag, final Path currentScenarioPath) throws IOException {
    String scenarioContent = Files.readString(currentScenarioPath);
    scenarioContent = commandDeduplicator.processPreviousClick(scenarioContent, recordedTag);
    String appendFallback = insertTagIntoScenario(scenarioContent, buildTagXmlFragment(recordedTag));
    String updatedContent = FRAME_TAG.equals(recordedTag.tagName())
                            ? frameMergeService.appendOrMerge(scenarioContent, recordedTag, appendFallback)
                            : appendFallback;
    Files.writeString(currentScenarioPath, updatedContent);
  }

  private static String insertTagIntoScenario(final String scenarioContent, final String tagXml) {
    int lastWebClose = lastUncommentedIndexOf(scenarioContent, "</web>");
    if (lastWebClose >= 0) {
      int lineStart = scenarioContent.lastIndexOf('\n', lastWebClose) + 1;
      String childIndent = scenarioContent.substring(lineStart, lastWebClose) + "  ";
      return scenarioContent.substring(0, lastWebClose)
             + childIndent + tagXml + "\n"
             + scenarioContent.substring(lastWebClose);
    }
    int scenarioClose = scenarioContent.lastIndexOf("</scenario>");
    int lineStart = scenarioContent.lastIndexOf('\n', scenarioClose) + 1;
    String baseIndent = scenarioContent.substring(lineStart, scenarioClose);
    String childIndent = baseIndent + "  ";
    String webBlock = baseIndent + "<web comment=\"Start web script\">\n" + childIndent + tagXml + "\n" + baseIndent + "</web>\n";
    return scenarioContent.substring(0, scenarioClose) + webBlock + scenarioContent.substring(scenarioClose);
  }

  /**
   * Finds the last occurrence of {@code target} that is not located inside an XML comment, so that a
   * recorded command is never appended to a commented-out {@code <web>} block.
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

  private static String buildTagXmlFragment(final RecordedTag recordedTag) {
    String command = recordedTag.tagName();

    StringBuilder sb = new StringBuilder("<").append(command);
    if (recordedTag.comment() != null && !recordedTag.comment().isEmpty()) {
      sb.append(" comment=\"").append(escapeXml(recordedTag.comment())).append("\"");
    }
    if (recordedTag.attributes() != null) {
      for (RecordedAttribute attr : recordedTag.attributes()) {
        if (!attr.value().isEmpty()) {
          sb.append(" ").append(attr.name()).append("=\"").append(escapeXml(attr.value())).append("\"");
        }
      }
    }
    boolean hasValue = recordedTag.value() != null && !recordedTag.value().isEmpty();
    boolean hasSubTags = recordedTag.subTags() != null && !recordedTag.subTags().isEmpty();
    if (!hasValue && !hasSubTags) {
      sb.append("/>");
    }
    else {
      sb.append(">");
      if (hasValue) {
        sb.append(escapeXml(recordedTag.value()));
      }
      for (RecordedTag subTag : hasSubTags ? recordedTag.subTags() : List.<RecordedTag>of()) {
        sb.append(buildTagXmlFragment(subTag));
      }
      sb.append("</").append(command).append(">");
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

  private static List<RecordedLocator> collectLocatorRequests(final RecordedTag recordedTag) {
    List<RecordedLocator> recordedLocators = new ArrayList<>();
    collectLocatorRequestsRecursive(recordedTag, recordedLocators);
    return recordedLocators;
  }

  private static void collectLocatorRequestsRecursive(final RecordedTag tag, final List<RecordedLocator> recordedLocators) {
    if (tag.locators() != null) {
      recordedLocators.addAll(tag.locators());
    }
    if (tag.subTags() != null) {
      for (RecordedTag subTag : tag.subTags()) {
        collectLocatorRequestsRecursive(subTag, recordedLocators);
      }
    }
  }

  private void prettifyLocatorFiles(final List<RecordedLocator> recordedLocators) {
    Set<Path> absoluteLocatorFilePaths = new HashSet<>();
    for (RecordedLocator recordedLocator : recordedLocators) {
      Path absolutePath = Path.of(ActiveProjectHolder.getResourcePath(), "locators", "pages", recordedLocator.fileName());
      absoluteLocatorFilePaths.add(absolutePath);
    }
    for (Path absoluteLocatorFilePath : absoluteLocatorFilePaths) {
      try {
        String content = Files.readString(absoluteLocatorFilePath);
        String prettified = LocatorRequestToXmlGenerator.prettifyLocatorXml(content);
        Files.writeString(absoluteLocatorFilePath, prettified);
      }
      catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }
}
