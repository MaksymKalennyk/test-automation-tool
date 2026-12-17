package com.intellij.ide.recorder.server;

import com.intellij.ide.recorder.server.handler.LocatorHttpHandler;
import com.intellij.ide.recorder.server.handler.NewCommandHttpHandler;
import com.intellij.ide.recorder.server.handler.WebConfigHttpHandler;
import com.intellij.ide.recorder.server.handler.WebRecorderQuitHttpHandler;
import com.intellij.openapi.components.Service;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;

/**
 * An application-level service that manages the lifecycle of the internal HTTP server.
 * <p>This server facilitates communication between the IDE and the external Scenario Recorder
 * by exposing REST-like endpoints. It runs on a fixed port (50000) and uses a multi-threaded
 * executor to handle incoming requests from the recorder without blocking the IDE's UI thread.</p>
 * <p><b>Endpoints:</b>
 * <ul>
 * <li>{@code /scenario}: Managed by {@link NewCommandHttpHandler} to sync scenario state.</li>
 * <li>{@code /locator/locators}: Managed by {@link LocatorHttpHandler} to fetch and update UI locators.</li>
 * </ul>
 * </p>
 *
 * @author Bohdan Shakhov
 */
@Service(Service.Level.APP)
public final class RecorderHttpServer {

  private static final int SERVER_PORT = 50000;

  private HttpServer recorderHttpServer;

  /**
   * Initializes and starts the HTTP server if it is not already running.
   * <p>The server is configured with a fixed thread pool of 5 threads, ensuring that
   * concurrent requests from the recorder (e.g., simultaneous locator lookups and
   * scenario saves) are handled efficiently.</p>
   * @param currentScenarioPath The path to the scenario file being recorded,
   * passed to the scenario handler for context.
   * @throws IOException If the server fails to bind to the specified port.
   */
  public void runServer(final Path currentScenarioPath) throws IOException {
    if (this.recorderHttpServer != null) {
      return;
    }

    this.recorderHttpServer = HttpServer.create(new InetSocketAddress(SERVER_PORT), 0);
    this.recorderHttpServer.createContext("/web/config", new WebConfigHttpHandler(currentScenarioPath));
    this.recorderHttpServer.createContext("/web/command", new NewCommandHttpHandler(currentScenarioPath));
    this.recorderHttpServer.createContext("/web/quit", new WebRecorderQuitHttpHandler());
    this.recorderHttpServer.setExecutor(Executors.newFixedThreadPool(5));
    this.recorderHttpServer.start();
  }

  /**
   * Gracefully shuts down the HTTP server.
   * <p>The shutdown is immediate (1-second delay). After stopping, the server
   * instance is cleared to allow for a clean restart in subsequent recording sessions.</p>
   */
  public void stopServer() {
    if (this.recorderHttpServer == null) {
      return;
    }
    this.recorderHttpServer.stop(1);
    this.recorderHttpServer = null;
  }


}
