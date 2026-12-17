// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.csv;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.metadata.ProjectMetadataValidator;
import com.intellij.openapi.ui.Messages;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

@Service(Service.Level.PROJECT)
public final class CsvMetadataValidator implements ProjectMetadataValidator {

  private static final String METADATA_XSD_NAME = "metadata/testlumMetadata.xsd";
  private Schema validationSchema;

  public CsvMetadataValidator() {
    try {
      SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
      validationSchema = factory.newSchema(ClassLoader.getSystemResource(METADATA_XSD_NAME));
    } catch (Exception e) {
        e.printStackTrace();
        Messages.showErrorDialog("Error happened during schema upload: " + e.getMessage(), "Schema Uploading Error");
      }
  }

  @Override
  public Validator constructValidator() {
    return validationSchema.newValidator();
  }

}
