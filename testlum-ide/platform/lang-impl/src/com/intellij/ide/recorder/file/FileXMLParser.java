// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.file;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.events.Characters;
import javax.xml.stream.events.StartElement;
import javax.xml.stream.events.XMLEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class FileXMLParser {

  public String extractURLFromUIFile(File uiConfigFile) {
    XMLInputFactory inputFactory = XMLInputFactory.newInstance();
    XMLEventReader eventReader;
    try {
      eventReader = inputFactory.createXMLEventReader(new FileInputStream(uiConfigFile));


      while (eventReader.hasNext()) {
        XMLEvent event = eventReader.nextEvent();

        if (event.isStartElement()) {
          StartElement startElement = event.asStartElement();

          if ("baseUrl".equals(startElement.getName().getLocalPart())) {
            event = eventReader.nextEvent();
            if (event.isCharacters()) {
              Characters characters = event.asCharacters();
              return characters.getData();
            }
          }
        }
      }
    }
    catch (XMLStreamException | FileNotFoundException e) {
      throw new RuntimeException(e);
    }
    return null;
  }
}
