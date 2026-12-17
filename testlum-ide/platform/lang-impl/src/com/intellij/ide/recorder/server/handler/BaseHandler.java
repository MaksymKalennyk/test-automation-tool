package com.intellij.ide.recorder.server.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellij.ide.recorder.dto.xml.parser.LocatorXMLParser;
import com.intellij.ide.recorder.file.FileExtractor;
import com.intellij.ide.recorder.file.FolderExtractor;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

/**
 * An abstract foundation for all HTTP handlers within the Scenario Recorder server.
 * <p>This class provides a standardized request-response lifecycle, automatic JSON
 * serialization using Jackson, and centralized exception handling. By extending this
 * class, concrete handlers can focus solely on business logic while inheriting
 * common utilities for file extraction and XML parsing.</p>
 *
 * @author Bohdan Shakhov
 */
public abstract class BaseHandler implements HttpHandler {

  protected final ObjectMapper mapper = new ObjectMapper();
  protected final FolderExtractor folderExtractor = FolderExtractor.getInstance();
  protected final LocatorXMLParser locatorXmlParser = new LocatorXMLParser();
  protected final FileExtractor fileExtractor = new FileExtractor();

  /**
   * Orchestrates the standard HTTP exchange lifecycle.
   * <p>This method extracts the HTTP method, delegates logic to {@link #execute(HttpExchange, String)},
   * catches unhandled exceptions to prevent server crashes, and ensures the
   * {@link HttpExchange} is closed in the {@code finally} block.</p>
   * @param exchange The encapsulated HTTP request/response object.
   * @throws IOException If a low-level I/O error occurs during the exchange.
   */
  @Override
  public void handle(final HttpExchange exchange) throws IOException {
    try {
      String method = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
      execute(exchange, method);
    } catch (Exception e) {
      sendError(exchange, 500, "Internal Server Error: " + e.getMessage());
    } finally {
      exchange.close();
    }
  }

  /**
   * Abstract method to be implemented by subclasses to handle specific API logic.
   * @param exchange The current HTTP exchange.
   * @param method   The normalized (uppercase) HTTP method (GET, POST, etc.).
   * @throws Exception Any exception occurring during business logic, which will
   * be caught by the base handler and returned as a 500 error.
   */
  protected abstract void execute(HttpExchange exchange, String method) throws Exception;

  /**
   * Sends a JSON-formatted response to the client.
   * <p>If the {@code body} provided is already a String, it is sent as-is;
   * otherwise, it is automatically serialized to JSON using the {@link #mapper}.</p>
   * @param exchange The current HTTP exchange.
   * @param code     The HTTP status code (e.g., 200, 201).
   * @param body     The data object to be sent as the response body.
   * @throws IOException If writing to the response stream fails.
   */
  protected void sendResponse(final HttpExchange exchange, final int code, final Object body) throws IOException {
    String json = (body instanceof String)
                  ? (String) body
                  : mapper.writeValueAsString(body);
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.sendResponseHeaders(code, bytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(bytes);
    }
  }

  /**
   * Helper method to send a standardized error response.
   * @param exchange The current HTTP exchange.
   * @param code     The HTTP error status code (e.g., 400, 404, 500).
   * @param message  The descriptive error message to include in the JSON body.
   * @throws IOException If writing the error response fails.
   */
  protected void sendError(final HttpExchange exchange, final int code, final String message) throws IOException {
    sendResponse(exchange, code, Map.of("error", message));
  }
}
