package com.intellij.ide.recorder.server.handler;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.recorder.RecorderController;
import com.sun.net.httpserver.HttpExchange;

public final class WebRecorderQuitHttpHandler extends BaseHandler{

  private final RecorderController recorderController = ApplicationManager.getApplication()
    .getService(RecorderController.class);

  @Override
  protected void execute(final HttpExchange exchange, final String method) throws Exception {
    switch (method) {
      case "POST" ->  this.recorderController.stop();
      default -> sendError(exchange, 405, "Method not supported");
    }

  }
}
