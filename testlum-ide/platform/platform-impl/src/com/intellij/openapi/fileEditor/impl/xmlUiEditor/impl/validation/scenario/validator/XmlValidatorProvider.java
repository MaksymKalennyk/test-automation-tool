// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.validator;

import com.intellij.openapi.components.Service;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;

@Service(Service.Level.PROJECT)
public final class XmlValidatorProvider {
  private static final String SCENARIO_XSD_PATH = "/schema/scenario.xsd";

  private Schema validationSchema;

  public XmlValidatorProvider(Project project) {
    try {
      SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
      validationSchema = factory.newSchema(new File(project.getBasePath() + SCENARIO_XSD_PATH));
    }
    catch (Exception e) {
      e.printStackTrace();
      Messages.showErrorDialog("Error happened during schema upload: " + e.getMessage(), "Schema Uploading Error");
    }
  }

  public Validator getValidator() {
    return validationSchema.newValidator();
  }
}
