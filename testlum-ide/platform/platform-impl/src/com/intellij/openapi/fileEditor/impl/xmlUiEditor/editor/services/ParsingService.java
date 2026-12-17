// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.DOMUtil;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Document;
import org.xml.sax.SAXParseException;

public final class ParsingService {
  private boolean valid = true;
  private String errorMessage = null;
  private Document dom;
  private Long lastParsedStamp = null;
  private final VirtualFile file;
  private final TestlumLogger LOG = TestlumLogger.of(ParsingService.class);

  public ParsingService(VirtualFile file) {
    this.file = file;
  }

  /**
   * Parses XML if the text changed since last parse
   */
  public boolean parseIfChanged(String xml, long modificationStamp) {
    if (lastParsedStamp != null && modificationStamp == lastParsedStamp) {
      LOG.debug()
        .with("filePath", file.getPath())
        .with("modificationStamp", modificationStamp)
        .with("lastParsedStamp", lastParsedStamp)
        .log("Skipping parsing of XML");
      return false;
    }
    parse(xml);
    lastParsedStamp = modificationStamp;
    return true;
  }


  public void parse(final String xml) {
    try {
      dom = DOMUtil.parseStringIntoDocument(xml);
      valid = true;
      errorMessage = null;
      LOG.debug()
        .with("filePath", file.getPath())
        .log("Successfully parsed XML");
    } catch (SAXParseException ex) {
      valid = false;
      errorMessage = "XML parsing failed at line " + ex.getLineNumber() +
                     ", column " + ex.getColumnNumber() + ": " + ex.getMessage();
      dom = null;
    } catch (Exception ex) {
      valid = false;
      errorMessage = "Unexpected error during XML parsing: " + ex.getMessage();
      dom = null;
    }
  }

  public boolean isValid() {
    return valid;
  }

  public @Nullable String getErrorMessage() {
    return errorMessage;
  }

  public @Nullable Document getDom() {
    return dom;
  }

  public void forceNextReparse() {
    lastParsedStamp = null;
  }
}
