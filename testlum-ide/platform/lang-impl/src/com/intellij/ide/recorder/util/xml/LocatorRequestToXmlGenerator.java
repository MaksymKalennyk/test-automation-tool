package com.intellij.ide.recorder.util.xml;

import com.intellij.ide.recorder.file.FolderExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

public class LocatorRequestToXmlGenerator {

  private static final Logger log = LoggerFactory.getLogger(LocatorRequestToXmlGenerator.class);

  /**
   * Pure in-memory equivalent of the previous {@code prettifyXMLInPlace(filePath)}.
   * Replaces the page header with the schema-aware {@code <page>} declaration,
   * reorders the {@code <details>} children, and inserts blank separator lines.
   * Operates on the given XML string and returns the rewritten content so callers
   * can chain it with {@code LocatorUtil.pageToFormattedXml} and perform exactly
   * one VFS write per locator file.
   */
  public static String prettifyLocatorXml(final String input) {
    List<String> lines = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new StringReader(input))) {
      String line;
      boolean firstLine = true;
      while ((line = reader.readLine()) != null) {
        if (firstLine) {
          firstLine = false;
          lines.add("<page xmlns=\"http://www.knubisoft.com/testlum/testing/model/pages\" \n" +
                    "      xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                    "      xsi:schemaLocation=\"http://www.knubisoft.com/testlum/testing/model/pages pages.xsd\">\n");
          continue;
        }
        if (line.contains("xsi:schemaLocation=\"http://www.knubisoft.com/testlum/testing/model/pages pages.xsd\">") ||
            line.contains("xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"")) {
          continue;
        }
        lines.add(line);
      }
    }
    catch (IOException e) {
      log.error(e.getMessage());
    }

    List<String> updatedLines = new ArrayList<>();
    String name = "";
    String url = "";
    String description = "";
    for (String line : lines) {
      if (line.contains("<name>")) {
        name = line;
      }
      else if (line.contains("<url>")) {
        url = line;
      }
      else if (line.contains("<description>")) {
        description = line;
      }
      else if (line.contains("</details>")) {
        updatedLines.add(name);
        updatedLines.add(url);
        updatedLines.add(description);
        updatedLines.add(line);
      }
      else {
        updatedLines.add(line);
      }
    }

    List<String> modifiedLines = new ArrayList<>();
    for (String line : updatedLines) {
      modifiedLines.add(line);
      if (line.trim().startsWith("</") || line.trim().endsWith("/>") || line.trim().equals("<locators>")) {
        modifiedLines.add("");
      }
    }

    StringWriter stringWriter = new StringWriter();
    try (BufferedWriter writer = new BufferedWriter(stringWriter)) {
      for (String modifiedLine : modifiedLines) {
        writer.write(modifiedLine);
        writer.newLine();
      }
      writer.flush();
    }
    catch (IOException e) {
      log.error(e.getMessage());
    }
    return stringWriter.toString();
  }
}
