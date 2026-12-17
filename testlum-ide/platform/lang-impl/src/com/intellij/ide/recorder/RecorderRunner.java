package com.intellij.ide.recorder;

import com.intellij.ide.recorder.launch.RecorderLaunchStrategy;
import com.intellij.ide.recorder.server.RecorderHttpServer;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.recorder.RecorderController;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Concrete implementation of {@link RecorderController} that manages the execution
 * lifecycle of the Scenario Recorder.
 * <p>The runner acts as an orchestrator between the IDE and the external recorder
 * application by managing two primary subsystems:
 * <ul>
 * <li><b>Communication:</b> An internal {@link RecorderHttpServer} that handles data
 * exchange with the recorder.</li>
 * <li><b>Execution:</b> An OS-specific {@link RecorderLaunchStrategy} that handles
 * the native process lifecycle.</li>
 * </ul>
 * </p>
 * <p>This class is designed as a platform service, ensuring that only one
 * recording session can be active at any given time.</p>
 *
 * @author Bohdan Shakhov
 */
public final class RecorderRunner implements RecorderController {

  /**
   * The OS-specific strategy used to launch the recorder binary.
   * Determined at class-loading time via {@link OperatingSystem}.
   */
  private static final RecorderLaunchStrategy LAUNCH_STRATEGY = OperatingSystem.getCurrent().getLaunchStrategy();

  /**
   * The background server service that listens for incoming recording events.
   */
  private final RecorderHttpServer recorderHttpServer = ApplicationManager.getApplication().getService(RecorderHttpServer.class);

  /**
   * The path to the file currently being recorded.
   * Acts as the primary state indicator for {@link #isRunning()}.
   */
  private Path recordingScenarioPath;

  /**
   * {@inheritDoc}
   * <p> Returns true if a file path is currently registered as being recorded. </p>
   */
  @Override
  public boolean isRunning() {
    return recordingScenarioPath != null;
  }

  /**
   * Starts a recording session.
   * <p>This method executes the following sequence:
   * <ol>
   * <li>Initializes and starts the internal HTTP server context for the given file.</li>
   * <li>Triggers the native OS command to launch the recorder application.</li>
   * <li>Sets the internal state to reflect the active recording path.</li>
   * </ol>
   * </p>
   * @param scenarioPath The path to the XML scenario to be populated.
   * @throws IOException If the server fails to bind or the native process fails to start.
   */
  @Override
  public void start(final Path scenarioPath) throws IOException {
    recorderHttpServer.runServer(scenarioPath);
    LAUNCH_STRATEGY.start();
    this.recordingScenarioPath = scenarioPath;
  }

  /**
   * Stops the current recording session and performs cleanup.
   * <p>Gracefully shuts down the HTTP server and attempts to terminate
   * the native recorder process. Finally, resets the internal state to IDLE.</p>
   */
  @Override
  public void stop() {
    if (this.recordingScenarioPath != null) {
      recorderHttpServer.stopServer();
      LAUNCH_STRATEGY.stop();
      this.recordingScenarioPath = null;
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<Path> getLaunchedScenarioPath() {
    return Optional.ofNullable(this.recordingScenarioPath);
  }

}
