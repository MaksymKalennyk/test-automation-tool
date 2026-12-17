package com.intellij.ide.recorder.server.handler;

import com.intellij.ide.recorder.dto.scenario.send.request.LocatorRequest;
import com.intellij.ide.recorder.server.service.LocatorSyncService;
import com.sun.net.httpserver.HttpExchange;
import java.util.List;

/**
 * HTTP handler responsible for retrieving and synchronizing UI locators.
 * <p>This handler provides the {@code /locator/locators} endpoint used by the
 * external recorder to understand the existing Page Object structure within
 * the current project. It delegates the complex task of scanning and parsing
 * XML locator files to the {@link LocatorSyncService}.</p>
 *
 * @author Bohdan Shakhov
 */
public final class LocatorHttpHandler extends BaseHandler {

  private final LocatorSyncService locatorSyncService = new LocatorSyncService();

  @Override
  protected void execute(final HttpExchange exchange, final String method) throws Exception {
    if ("GET".equals(method)) {
      List<LocatorRequest> locatorRequestList = locatorSyncService.buildLocatorsRequest();
      if (!locatorRequestList.isEmpty()) {
        sendResponse(exchange, 200, locatorRequestList);
      }
      else {
        sendResponse(exchange, 200, List.of());
      }
    } else {
      sendError(exchange, 405, "Method not supported");
    }
  }
}
