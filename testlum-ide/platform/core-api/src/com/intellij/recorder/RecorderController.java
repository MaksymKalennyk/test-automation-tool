package com.intellij.recorder;


import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Controller interface for managing the lifecycle of the Scenario Recorder.
 * <p>This service is responsible for launching, monitoring, and terminating
 * the external recorder process associated with specific scenario files.</p>
 * <p><b>Lifecycle State Machine:</b>
 * <ul>
 * <li><b>IDLE:</b> {@link #isRunning()} is {@code false}, {@link #getLaunchedScenarioPath()} is empty.</li>
 * <li><b>RECORDING:</b> {@link #isRunning()} is {@code true}, {@link #getLaunchedScenarioPath()} contains the active file.</li>
 * </ul>
 * </p>
 *
 * @author Bohdan Shakhov
 */
public interface RecorderController {

  /**
   * Checks if the recorder process is currently active.
   *
   * @return {@code true} if a recording session is currently in progress;
   * {@code false} otherwise.
   */
  boolean isRunning();

  /**
   * Initiates a new recording session for the specified scenario file.
   * * <p>Pre-condition: {@link #isRunning()} must be {@code false}. Starting
   * a new session while one is already active may result in an
   * {@link IllegalStateException} depending on the implementation.</p>
   *
   * @param scenarioPath The absolute file system path to the scenario XML file
   * where the recorded steps will be saved.
   * @throws IOException If the recorder process fails to launch or if the
   * scenario path is inaccessible.
   */
  void start(Path scenarioPath) throws IOException;

  /**
   * Gracefully terminates the currently active recording session.
   * <p>If no session is active, this method performs no action.
   * Upon completion, {@link #isRunning()} will return {@code false}.</p>
   */
  void stop();

  /**
   * Returns the file system path of the scenario currently being recorded.
   * <p>This provides context to the UI, allowing it to highlight the active
   * file or prevent conflicts (e.g., trying to record two files at once).</p>
   *
   * @return An {@link Optional} containing the {@link Path} of the active
   * scenario, or an empty Optional if the recorder is idle.
   */
  Optional<Path> getLaunchedScenarioPath();

}
