// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.utils;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.ConfigResourcesConstants.BASE_PROJECT_DIR;

public class ConfigResourcesUtil {

  public static Document getDocumentFromPath(Path path) {
    if (path != null && Files.exists(path)) {
      try (InputStream inputStream = Files.newInputStream(path)) {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(inputStream);
      }
      catch (Exception e) {
        e.printStackTrace();
      }
    }
    return null;
  }

  public static Path findPathEndingWith(List<Path> files, String targetFilePath) {
    for (Path path : files) {
      boolean isTargetFile = path.toAbsolutePath().endsWith(BASE_PROJECT_DIR + File.separator + targetFilePath);
      if (isTargetFile) {
        return path;
      }
    }
    return null;
  }

  public static void writeDocumentToFile(Document document, Path path) {
    if (document != null) {
      try {
        String domString = DOMUtil.formatDocumentAsString(document, false);
        Files.writeString(path, domString);
      }
      catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

}
