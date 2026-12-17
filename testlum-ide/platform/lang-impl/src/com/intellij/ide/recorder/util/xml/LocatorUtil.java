package com.intellij.ide.recorder.util.xml;

import com.intellij.ide.recorder.dto.web.RecordedLocator;
import com.intellij.ide.recorder.dto.xml.Locator;
import com.intellij.ide.recorder.dto.xml.Page;
import groovy.util.logging.Log4j;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.XMLConstants;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.intellij.ide.recorder.file.FileUtil.writeToFileUsingVFS;

@Log4j
public class LocatorUtil {

  private static final Logger log = LoggerFactory.getLogger(LocatorUtil.class);

  @NotNull
  public static List<Locator> extractTagsForNewFile(final RecordedLocator recordedLocator) {
    List<Locator> locatorList = new ArrayList<>();

    String locatorId = recordedLocator.id();

    Map<String, String> tags = extractTags(recordedLocator.values());
    Locator locatorToAdd = new Locator();
    locatorToAdd.setLocatorId(locatorId);
    Locator updatedLocator = updateValuesOfLocator(tags, locatorToAdd);
    locatorList.add(updatedLocator);

    return locatorList;
  }

  public static Map<String, String> extractTags(final List<String> locators) {
    Map<String, String> tags = new HashMap<>();
    for (String locator : locators) {
      String tagName;
      String tagValue;
      int indexOfSeparator = locator.indexOf("=");
      if (indexOfSeparator != -1) {
        String name = locator.substring(0, indexOfSeparator);
        switch (name) {
          case "id" -> {
            tagName = "id";
            tagValue = locator.substring(indexOfSeparator + 1);
          }
          case "name" -> {
            tagName = "className";
            tagValue = locator.substring(indexOfSeparator + 1);
          }
          case "css" -> {
            tagName = "cssSelector";
            tagValue = locator.substring(indexOfSeparator + 1);
          }
          case "xpath" -> {
            tagName = "xpath";
            tagValue = locator.substring(indexOfSeparator + 1);
          }
          default -> {
            tagName = "text";
            tagValue = locator.substring(indexOfSeparator + 1);
          }
        }
      }
      else {
        tagName = "text";
        tagValue = locator;
      }
      tags.put(tagValue, tagName);
    }
    return tags;
  }

  public static Locator updateValuesOfLocator(final Map<String, String> tags, final Locator locatorToAdd) {
    for (String tagValue : tags.keySet()) {
      String tagName = tags.get(tagValue);
      switch (tagName) {
        case "xpath" -> {
          List<String> xpath = new ArrayList<>(locatorToAdd.getXpath());
          if (!xpath.contains(tagValue)) {
            xpath.add(tagValue);
          }
          locatorToAdd.setXpath(xpath);
        }
        case "id" -> {
          List<String> id = new ArrayList<>(locatorToAdd.getId());
          if (!id.contains(tagValue)) {
            id.add(tagValue);
          }
          locatorToAdd.setId(id);
        }
        case "cssSelector" -> {
          List<String> cssSelector = new ArrayList<>(locatorToAdd.getCssSelector());
          if (!cssSelector.contains(tagValue)) {
            cssSelector.add(tagValue);
          }
          locatorToAdd.setCssSelector(cssSelector);
        }
        case "className" -> {
          List<String> className = new ArrayList<>(locatorToAdd.getClassName());
          if (!className.contains(tagValue)) {
            className.add(tagValue);
          }
          locatorToAdd.setClassName(className);
        }
        case "text" -> {
          List<String> text = new ArrayList<>(locatorToAdd.getText());
          if (!text.contains(tagValue)) {
            text.add(tagValue);
          }
          locatorToAdd.setText(text);
        }
      }
    }
    return locatorToAdd;
  }

  public static void updateLocatorFile(final Page page, final String locatorFilePath) {
    try {
      writeToFileUsingVFS(new File(locatorFilePath), pageToFormattedXml(page));
    }
    catch (Exception e) {
      log.error(e.getMessage());
    }
  }

  /**
   * Pure in-memory equivalent of {@link #updateLocatorFile}: marshals the {@link Page}
   * to XML via JAXB, runs the {@link #prettyFormat} transformer pass, and returns the
   * result without performing any VFS write. Callers can then collapse a sequence of
   * merges into a single write — see {@code ServerRunner.mergeToLocatorFile}.
   */
  public static String pageToFormattedXml(final Page page) {
    try {
      JAXBContext jaxbContext = JAXBContext.newInstance(Page.class);
      Marshaller jaxbMarshaller = jaxbContext.createMarshaller();
      StringWriter sw = new StringWriter();
      jaxbMarshaller.marshal(page, sw);
      return prettyFormat(sw.toString());
    }
    catch (JAXBException e) {
      log.error(e.getMessage());
      throw new RuntimeException(e);
    }
  }

  public static String prettyFormat(String input) {
    try {
      Source xmlInput = new StreamSource(new StringReader(input));
      StringWriter stringWriter = new StringWriter();
      StreamResult xmlOutput = new StreamResult(stringWriter);
      TransformerFactory transformerFactory = TransformerFactory.newInstance();
      transformerFactory.setAttribute("indent-number", 2);
      transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
      transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
      Transformer transformer = transformerFactory.newTransformer();
      transformer.setOutputProperty(OutputKeys.INDENT, "yes");
      transformer.transform(xmlInput, xmlOutput);
      return xmlOutput.getWriter().toString();
    }
    catch (Exception e) {
      log.error(e.getMessage());
      throw new RuntimeException(e);
    }
  }
}
