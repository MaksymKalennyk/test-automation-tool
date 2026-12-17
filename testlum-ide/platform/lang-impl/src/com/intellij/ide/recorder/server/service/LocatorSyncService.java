package com.intellij.ide.recorder.server.service;

import com.intellij.ide.recorder.dto.scenario.send.request.LocatorRequest;
import com.intellij.ide.recorder.dto.xml.parser.LocatorXMLParser;
import com.intellij.ide.recorder.file.FileExtractor;
import com.intellij.ide.recorder.file.FolderExtractor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class LocatorSyncService {

  private final Map<String, String> locatorsPathToChecksumMap = new HashMap<>();
  private final FolderExtractor folderExtractor = FolderExtractor.getInstance();
  private final FileExtractor fileExtractor = new FileExtractor();
  private final LocatorXMLParser locatorXmlParser = new LocatorXMLParser();
  private final XmlSchemaValidationService schemaValidationService = new XmlSchemaValidationService();

  public List<LocatorRequest> buildLocatorsRequest() {
    folderExtractor.findLocatorsDirectoryPath();
    List<String> locatorsFilePathToSend = fileExtractor.collectAllLocatorsFilesPathToSend(locatorsPathToChecksumMap);
    List<String> validLocatorsPath = schemaValidationService.filterValid(locatorsFilePathToSend, "pages.xsd");
    List<LocatorRequest> locatorRequestList = new ArrayList<>();
    for (String locatorPath : validLocatorsPath) {
      locatorRequestList.addAll(locatorXmlParser.parseLocatorXML(locatorPath));
    }
    return locatorRequestList;
  }
}
