// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.PathManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services.ScenarioXmlFormatter;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.StringWriter;
import java.nio.file.Path;

import static java.io.File.separator;
import static java.nio.charset.StandardCharsets.UTF_8;

public class DOMUtil {
  private static final String PRETTY_PRINT = "pretty_print_xml.xsl";
  private static final String PRETTY_PRINT_CONFIG = "pretty_print_config_xml.xsl";

  public static Document parseStringIntoDocument(String xml) throws Exception {
    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    factory.setNamespaceAware(true);
    factory.setIgnoringComments(false);
    factory.setIgnoringElementContentWhitespace(true);
    DocumentBuilder builder = factory.newDocumentBuilder();
    return builder.parse(new ByteArrayInputStream(xml.getBytes(UTF_8)));
  }

  public static String formatDocumentAsString(Document document, boolean forScenario) {
    try {
      TransformerFactory factory = TransformerFactory.newInstance();
      File prettyPrintSchema = new File(getPrettyPrintPath(forScenario));
      Transformer transformer = factory.newTransformer(new StreamSource(new FileReader(prettyPrintSchema, UTF_8)));
      if (!forScenario) {
        factory.setAttribute("indent-number", 4);
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
      }
      transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
      StringWriter writer = new StringWriter();
      transformer.transform(new DOMSource(document), new StreamResult(writer));
      String result = writer.toString();
      return forScenario ? result : result.replaceAll("<(\\w+)\\s*/>", "<$1></$1>");
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    return null;
  }

  public static void writeDomIntoFile(Document xmlDocument, Path filePath, boolean formatForScenario) {
    VirtualFile virtualFile = VirtualFileManager.getInstance().findFileByNioPath(filePath);
    if (xmlDocument == null || virtualFile == null) {
      return;
    }
    String prettyXml = formatForScenario ?
                       getFormatterDocumentContent(xmlDocument) :
                       formatDocumentAsString(xmlDocument, false);
    ApplicationManager.getApplication().invokeLater(
      () -> FileUtils.writeToPhysicalFile(prettyXml, virtualFile));
  }

  public static String getFormatterDocumentContent(Document xmlDocument) {
    String domString = formatDocumentAsString(xmlDocument, true);
    if (domString == null || domString.isBlank()) {
      return domString;
    }
    return ScenarioXmlFormatter.makePrettyXml(domString, 4);
  }

  public static void printDocument(Document document) {
    try {
      Transformer transformer = TransformerFactory.newInstance().newTransformer();
      transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
      transformer.transform(new DOMSource(document), new StreamResult(System.out));
    }
    catch (Exception e) {
      e.printStackTrace();
    }
  }

  private static String getPrettyPrintPath(boolean forScenario) {
    String fileName = forScenario ? PRETTY_PRINT : PRETTY_PRINT_CONFIG;
    return PathManager.getHomePath() + separator + fileName;
  }
}
