package com.intellij.ide.recorder.server.handler;

import com.intellij.ide.recorder.dto.web.WebConfig;
import com.intellij.ide.recorder.file.FileXMLParser;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.sun.net.httpserver.HttpExchange;

import java.io.File;
import java.nio.file.Path;

public final class WebConfigHttpHandler extends BaseHandler {

  private final Path currentScenarioPath;

  public WebConfigHttpHandler(final Path currentScenarioPath) {
    this.currentScenarioPath = currentScenarioPath;
  }

  @Override
  protected void execute(final HttpExchange exchange, final String method) throws Exception {
    switch (method) {
      case "GET" -> {
        WebConfig config = deriveWebConfig();
        String response = super.mapper.writeValueAsString(config);
        sendResponse(exchange, 200, response);
      }

      default -> sendError(exchange, 405, "Method not supported");
    }
  }

  private WebConfig deriveWebConfig() {
    String projectBasePath = ActiveProjectHolder.getActiveProject().getBasePath();
    String scenarioAbsolutePath = currentScenarioPath.toAbsolutePath().toString();
    String baseUrl = deriveBaseUrl();
    return new WebConfig(projectBasePath, scenarioAbsolutePath, baseUrl);
  }

  private String deriveBaseUrl() {
    return super.fileExtractor
      .extractUIFileFromConfig(new File(super.folderExtractor.getProjectBaseDir()))
      .orElse(null);
  }
}
