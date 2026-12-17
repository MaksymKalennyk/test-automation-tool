package com.intellij.ide.recorder.server.service;

import com.intellij.ide.recorder.file.FolderExtractor;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static java.io.File.separator;

public final class XmlSchemaValidationService {

  private final FolderExtractor folderExtractor = FolderExtractor.getInstance();

  public List<String> filterValid(final List<String> filePathsFromResourceRoot, final String schemaFileName) {
    List<String> validPaths = new ArrayList<>();
    for (String relativePath : filePathsFromResourceRoot) {
      if (isValid(relativePath, schemaFileName)) {
        validPaths.add(relativePath);
      }
    }
    return validPaths;
  }

  private boolean isValid(final String relativeXmlPath, final String schemaFileName) {
    String projectBaseDir = folderExtractor.getProjectBaseDir();
    File schemaFile = new File(projectBaseDir + separator + "schema" + separator + schemaFileName);
    Source xmlFile = new StreamSource(new File(projectBaseDir + relativeXmlPath));
    SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
    try {
      Schema schema = schemaFactory.newSchema(schemaFile);
      Validator validator = schema.newValidator();
      validator.validate(xmlFile);
      return true;
    }
    catch (IOException | SAXException e) {
      return false;
    }
  }
}
