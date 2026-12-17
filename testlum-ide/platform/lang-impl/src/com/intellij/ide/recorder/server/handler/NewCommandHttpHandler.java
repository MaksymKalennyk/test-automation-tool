package com.intellij.ide.recorder.server.handler;

import com.intellij.ide.recorder.dto.web.RecordedTag;
import com.intellij.ide.recorder.server.service.ScenarioSyncService;
import com.sun.net.httpserver.HttpExchange;
import java.nio.file.Path;

/**
 * HTTP handler responsible for synchronizing scenario data between the IDE and the recorder.
 * <p>This handler manages the {@code /scenario} endpoint, serving as the core synchronization
 * engine. It tracks the current active scenario path to ensure the recorder remains
 * context-aware of which file is being edited in the IDE.</p>
 *
 * @author Bohdan Shakhov
 */
public final class NewCommandHttpHandler extends BaseHandler {

  private final ScenarioSyncService scenarioSyncService = new ScenarioSyncService();
  private final Path currentScenarioPath;

  public NewCommandHttpHandler(final Path currentScenarioPath) {
    this.currentScenarioPath = currentScenarioPath;
  }

  /**
   * Processes scenario synchronization requests.
   * <p><b>Request Logic:</b>
   * <ul>
   * <li><b>GET:</b> Aggregates project scenario data and checksums to send to the recorder.
   * This allows the recorder to initialize its state and detect if files are out of sync.</li>
   * <li><b>POST:</b> Receives updated scenario data from the recorder. The handler
   * delegates to {@link ScenarioSyncService} to parse the data, handle file deletions,
   * and regenerate the Scenario/Locator files on the IDE side.</li>
   * <li><b>Authentication:</b> Returns a 400 if the incoming POST body is null or invalid,
   * signaling a session timeout or authorization failure.</li>
   * </ul>
   * </p>
   *
   * @param exchange The encapsulated HTTP request/response.
   * @param method   The normalized HTTP method (GET or POST).
   * @throws Exception If I/O or processing errors occur during synchronization.
   */
  @Override
  protected void execute(final HttpExchange exchange, final String method) throws Exception {
    switch (method) {
      case "POST" -> {
        RecordedTag recordedTag = super.mapper.readValue(exchange.getRequestBody(), RecordedTag.class);
        if (recordedTag != null) {
          scenarioSyncService.addNewTag(recordedTag, this.currentScenarioPath);
          sendResponse(exchange, 200, "Recorded command was added successfully");
        } else {
          sendError(exchange, 400, "Bad Request");
        }
      }
      default -> sendError(exchange, 405, "Method not supported");
    }
  }
}
