// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.file;

import com.intellij.ide.recorder.dto.scenario.send.request.AttributeResponse;
import com.intellij.ide.recorder.dto.scenario.send.request.LocatorRequest;
import com.intellij.ide.recorder.dto.scenario.send.request.ScenarioRequest;
import com.intellij.ide.recorder.dto.scenario.send.request.TagResponse;

import javax.xml.namespace.QName;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Attribute;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.stream.Stream;

import static com.intellij.ide.recorder.dto.xml.parser.LocatorXMLParser.collectLocatorTargets;
import static java.io.File.separator;

public class ScenarioXMLParser {

  public ScenarioXMLParser() {
  }

  // TODO: refactor
  public ScenarioRequest parseScenarioXML(final String scenarioPathFromResourceFolder) {
    String scenarioPath = FolderExtractor.getInstance().getProjectBaseDir() + scenarioPathFromResourceFolder;
    ScenarioRequest scenarioRequest = new ScenarioRequest();
    try {
      XMLInputFactory inputFactory = XMLInputFactory.newInstance();
      XMLEventReader eventReader = inputFactory.createXMLEventReader(new FileInputStream(scenarioPath));
      Stack<TagResponse> tagStack = new Stack<>();
      List<TagResponse> tagsAfterSettings = null;

      while (eventReader.hasNext()) {
        XMLEvent event = eventReader.nextEvent();

        if (event.isStartElement()) {
          StartElement startElement = event.asStartElement();
          String elementName = startElement.getName().getLocalPart();

          switch (elementName) {
            case "scenario", "overview":
              break;
            case "description", "name", "tags", "variations", "link", "developer", "jira":
              event = eventReader.nextEvent();
              if (event.isCharacters()) {
                Characters characters = event.asCharacters();
                if (elementName.equals("description")) {
                  scenarioRequest.setDescription(characters.getData());
                }
                else if (elementName.equals("name")) {
                  scenarioRequest.setName(characters.getData());
                }
                else if (elementName.equals("tags")) {
                  scenarioRequest.setScenarioTags(characters.getData());
                }
                else if (elementName.equals("variations")) {
                  scenarioRequest.setVariations(characters.getData());
                }
                else if (elementName.equals("link")) {
                  scenarioRequest.setLink(characters.getData());
                }
                else if (elementName.equals("developer")) {
                  scenarioRequest.setDeveloper(characters.getData());
                }
                else if (elementName.equals("jira")) {
                  scenarioRequest.setJira(characters.getData());
                }
              }
              break;
            case "settings":
              Attribute onlyThisAttr = startElement.getAttributeByName(new QName("onlyThis"));
              if (onlyThisAttr != null) {
                scenarioRequest.setOnlyThis(Boolean.parseBoolean(onlyThisAttr.getValue()));
              }
              else {
                scenarioRequest.setOnlyThis(false);
              }
              Attribute activeAttr = startElement.getAttributeByName(new QName("active"));
              if (activeAttr != null) {
                scenarioRequest.setActive(Boolean.parseBoolean(activeAttr.getValue()));
              }
              else {
                scenarioRequest.setActive(true);
              }
              break;
            default:
              TagResponse tagResponse = new TagResponse();
              tagResponse.setCommand(elementName);
              startElement.getAttributes().forEachRemaining(attribute -> {
                if (attribute.getName().getLocalPart().equals("comment")) {
                  tagResponse.setComment(attribute.getValue());
                }
                else if (attribute.getName().getLocalPart().equals("locator")) {
                  if (tagResponse.getAttributes() == null) {
                    tagResponse.setAttributes(new ArrayList<>());
                  }
                  tagResponse.getAttributes().add(new AttributeResponse(attribute.getName().getLocalPart(), attribute.getValue()));
                  Attribute locatorStrategyAttribute = startElement.getAttributeByName(new QName("locatorStrategy"));
                  if (locatorStrategyAttribute != null) {
                    if (locatorStrategyAttribute.getValue().equals("id")) {
                      addLocatorObjectToTag(scenarioPathFromResourceFolder, attribute, tagResponse);
                    }
                  }
                  else {
                    addLocatorObjectToTag(scenarioPathFromResourceFolder, attribute, tagResponse);
                  }
                } else if (attribute.getName().getLocalPart().equals("toLocator")) {
                  if (tagResponse.getAttributes() == null) {
                    tagResponse.setAttributes(new ArrayList<>());
                  }
                  tagResponse.getAttributes().add(new AttributeResponse(attribute.getName().getLocalPart(), attribute.getValue()));
                  Attribute locatorStrategyAttribute = startElement.getAttributeByName(new QName("toLocatorStrategy"));
                  if (locatorStrategyAttribute != null) {
                    if (locatorStrategyAttribute.getValue().equals("id")) {
                      addLocatorObjectToTag(scenarioPathFromResourceFolder, attribute, tagResponse);
                    }
                  }
                  else {
                    addLocatorObjectToTag(scenarioPathFromResourceFolder, attribute, tagResponse);
                  }
                }
                else {
                  if (tagResponse.getAttributes() == null) {
                    tagResponse.setAttributes(new ArrayList<>());
                  }
                  tagResponse.getAttributes().add(new AttributeResponse(attribute.getName().getLocalPart(), attribute.getValue()));
                }
              });
              if (!tagStack.isEmpty()) {
                TagResponse parentTag = tagStack.peek();
                if (parentTag.getTags() == null) {
                  parentTag.setTags(new ArrayList<>());
                }
                parentTag.getTags().add(tagResponse);
              }
              else {
                if (tagsAfterSettings == null) {
                  tagsAfterSettings = new ArrayList<>();
                }
                tagsAfterSettings.add(tagResponse);
              }
              tagStack.push(tagResponse);
              break;
          }
        }
        else if (event.isEndElement()) {
          if (!tagStack.isEmpty()) {
            tagStack.pop();
          }
        }
        else if (event.isCharacters() && !event.asCharacters().isWhiteSpace()) {
          if (!tagStack.isEmpty()) {
            TagResponse currentTag = tagStack.peek();
            currentTag.setValue(event.asCharacters().getData());
          }
        }
      }

      scenarioRequest.setTags(tagsAfterSettings);
      scenarioRequest.setSender("IDE");
      scenarioRequest.setFilePath(scenarioPathFromResourceFolder);
      scenarioRequest.setLocatorPath(scenarioPathFromResourceFolder);
      scenarioRequest.setTimestamp(LocalDateTime.now().toString());
      String resourcesPath = scenarioPathFromResourceFolder.substring(0, scenarioPathFromResourceFolder.lastIndexOf(separator + "scenarios") + 1);
      scenarioRequest.setLocatorPath(resourcesPath + "locators" + separator + "pages" + separator);
      if (scenarioRequest.getScenarioTags() == null) {
        scenarioRequest.setScenarioTags("");
      }
    }
    catch (XMLStreamException e) {
      throw new RuntimeException(e);
    }
    catch (FileNotFoundException e) {
      throw new RuntimeException(e);
    }
    return scenarioRequest;
  }

  private void addLocatorObjectToTag(String scenarioPathFromResourceFolder, Attribute attribute, TagResponse tagResponse) {
    String[] locatorIdValue = attribute.getValue().split("\\.");
    String locatorFileName = locatorIdValue[0] + ".xml";
    String projectBaseDirectory = FolderExtractor.getInstance().getProjectBaseDir();
    String resourceFolderPath = projectBaseDirectory + separator + scenarioPathFromResourceFolder
      .split(System.getProperty("os.name").toLowerCase().contains("win") ? "\\\\" : "/")[1];
    Path startPath = Paths.get(resourceFolderPath);
    try (Stream<Path> stream = Files.walk(startPath)) {
      List<Path> fullPathToLocatorFile = stream
        .filter(Files::isRegularFile)
        .filter(path -> path.endsWith(locatorFileName))
        .toList();
      String projectName = FolderExtractor.getInstance().getProjectName();
      if (fullPathToLocatorFile.isEmpty()) {
        tagResponse.setLocator(null);
      } else {
        String locatorFilePathFromResourceFolder = fullPathToLocatorFile.get(0).toString().split(projectName)[1];
        tagResponse.setLocator(
          new LocatorRequest(locatorFilePathFromResourceFolder, locatorIdValue[1],
                             collectLocatorTargets(String.valueOf(fullPathToLocatorFile.get(0)), locatorIdValue[1]),
                             "", false));
      }
    }
    catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
