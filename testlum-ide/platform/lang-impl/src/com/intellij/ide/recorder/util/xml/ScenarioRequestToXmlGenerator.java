package com.intellij.ide.recorder.util.xml;

import com.intellij.ide.recorder.dto.scenario.get.response.ScenarioResponse;
import com.intellij.ide.recorder.dto.scenario.send.request.AttributeResponse;
import com.intellij.ide.recorder.dto.scenario.send.request.LocatorRequest;
import com.intellij.ide.recorder.dto.scenario.send.request.TagResponse;

import javax.xml.XMLConstants;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScenarioRequestToXmlGenerator {

  /**
   * Carries the in-memory result of building a scenario XML, so callers can apply
   * formatting/prettifying steps and then perform a single VFS write.
   */
  public record GenerationResult(String xml, List<LocatorRequest> locatorRequests) {
  }

  private static final List<String> tags = List.of("include", "auth", "repeat", "mobilebrowser", "web",
                                                   "native", "http", "migrate", "postgres", "mysql", "oracle", "mongo", "redis", "rabbit",
                                                   "kafka", "s3", "sqs", "clickhouse", "elasticsearch", "lambda", "sendgrid", "ses",
                                                   "dynamo", "graphql", "websocket", "assert", "var", "condition", "wait", "shell", "smtp",
                                                   "twilio", "click", "doubleClick", "input", "assert", "dropDown", "wait", "clear", "scroll", "scrollTo",
                                                   "image", "javascript", "navigate", "hover", "switchToFrame", "dragAndDrop", "hotKey",
                                                   "tab", "var", "condition", "repeat");


  /**
   * Builds the scenario XML purely in memory and returns it together with the
   * collected locator requests. No file or VFS writes happen here — the caller
   * is responsible for performing a single write after all formatting steps.
   */
  public static GenerationResult buildScenarioXml(final ScenarioResponse scenarioResponse) {
    try {
      StringWriter xmlBuffer = new StringWriter();
      XMLOutputFactory outputFactory = XMLOutputFactory.newInstance();
      XMLStreamWriter writer = outputFactory.createXMLStreamWriter(xmlBuffer);

      writer.writeStartDocument("UTF-8", "1.0");
      writer.writeStartElement("scenario");

      writer.writeStartElement("overview");
      writeElement(writer, "description", scenarioResponse.getDescription());
      writeElement(writer, "name", scenarioResponse.getName());
      if (scenarioResponse.getJira() != null) {
        writeElement(writer, "jira", scenarioResponse.getJira());
      }
      if (scenarioResponse.getDeveloper() != null) {
        writeElement(writer, "developer", scenarioResponse.getDeveloper());
      }
      if (scenarioResponse.getLink() != null) {
        writeElement(writer, "link", scenarioResponse.getLink());
      }
      writer.writeEndElement();

      writer.writeStartElement("settings");
      if (scenarioResponse.getActive() != null) {
        writer.writeAttribute("active", scenarioResponse.getActive().toString());
      }
      if (scenarioResponse.getOnlyThis() != null) {
        writer.writeAttribute("onlyThis", scenarioResponse.getOnlyThis().toString());
      }
      if (!(scenarioResponse.getVariations() == null || scenarioResponse.getVariations().isEmpty())) {
        writeElement(writer, "variations", scenarioResponse.getVariations());
      }
      if (!(scenarioResponse.getScenarioTags() == null || scenarioResponse.getScenarioTags().isEmpty())) {
        writeElement(writer, "tags", scenarioResponse.getScenarioTags());
      }
      writer.writeEndElement();
      List<LocatorRequest> locatorRequestList = new ArrayList<>();
      locatorRequestList = writeTags(writer, scenarioResponse.getTags(), locatorRequestList);

      writer.writeEndElement();
      writer.writeEndDocument();
      writer.close();

      return new GenerationResult(xmlBuffer.toString(), locatorRequestList);
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * In-memory equivalent of the previous {@code prettyFormat(filePath)} — runs the
   * JAXP transformer-based reformatting on the given XML string and returns the
   * formatted result without touching the filesystem.
   */
  public static String prettyFormat(final String xml) {
    try (StringWriter writer = new StringWriter()) {
      Source xmlInput = new StreamSource(new StringReader(xml));
      TransformerFactory transformerFactory = TransformerFactory.newInstance();
      transformerFactory.setAttribute("indent-number", 2);
      transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
      transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
      Transformer transformer = transformerFactory.newTransformer();
      transformer.setOutputProperty(OutputKeys.INDENT, "yes");
      transformer.transform(xmlInput, new StreamResult(writer));
      return writer.toString();
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * In-memory equivalent of the previous {@code prettifyXMLInPlace} — replaces the
   * first line with the schema-aware {@code <scenario>} declaration and inserts
   * blank separator lines between top-level scenario tags. Operates purely on the
   * given string and returns the rewritten content.
   */
  public static String prettifyXml(final String xml) {
    List<String> lines = new ArrayList<>();
    try (BufferedReader reader = new BufferedReader(new StringReader(xml))) {
      String line;
      boolean firstLine = true;
      while ((line = reader.readLine()) != null) {
        if (firstLine) {
          firstLine = false;
          lines.add("<scenario xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"\n" +
                    "          xmlns=\"http://www.knubisoft.com/testlum/testing/model/scenario\"\n" +
                    "          xsi:schemaLocation=\"http://www.knubisoft.com/testlum/testing/model/scenario scenario.xsd\">\n");
          continue;
        }
        lines.add(line);
      }
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }

    List<String> modifiedLines = new ArrayList<>();
    for (String line : lines) {
      modifiedLines.add(line);
      if (checkIfNewLineIsNeeded(line.trim())) {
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
      throw new RuntimeException(e);
    }
    return stringWriter.toString();
  }

  private static boolean checkIfNewLineIsNeeded(String line) {
    Pattern pattern = Pattern.compile("<(\\w+)(\\s+\\w+(=\"[^\"]*\")?)*\\s*/?>");
    Matcher matcher = pattern.matcher(line);
    if (matcher.find()) {
      String tagName = matcher.group(1);
      return tags.contains(tagName);
    } else {
      if (line.startsWith("</")) {
        return tags.contains(line.substring(2, line.length() - 1)) || line.contains("overview") || line.contains("settings");
      }
      return false;
    }
  }

  private static List<LocatorRequest> writeTags(final XMLStreamWriter writer, final List<TagResponse> tags,
                                                final List<LocatorRequest> locatorRequestList) throws Exception {
    for (TagResponse tag : tags) {
      if (tag.getLocator() != null) {
        locatorRequestList.add(tag.getLocator());
      }
      writer.writeStartElement(tag.getCommand());
      if (tag.getComment() != null) {
        writer.writeAttribute("comment", tag.getComment());
      }
      if (tag.getAttributes() != null) {
        for (AttributeResponse attr : tag.getAttributes()) {
          if (!attr.getValue().isEmpty()) {
            writer.writeAttribute(attr.getName(), attr.getValue());
          }
        }
      }
      if (tag.getValue() != null) {
        writer.writeCharacters(tag.getValue());
      }

      if (tag.getTags() != null || !tag.getTags().isEmpty()) {
        writeTags(writer, tag.getTags(), locatorRequestList);
      }
      writer.writeEndElement();
    }
    return locatorRequestList;
  }

  private static void writeElement(final XMLStreamWriter writer, final String elementName, final String content) throws Exception {
    if (content != null) {
      writer.writeStartElement(elementName);
      writer.writeCharacters(content);
      writer.writeEndElement();
    }
  }
}
