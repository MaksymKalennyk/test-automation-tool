package com.intellij.ide.recorder.launch.util;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.ui.Messages;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

/**
 * Utility class for low-level system process management within the IDE.
 * <p>This helper provides a unified way to spawn external applications,
 * ensuring that working directories are correctly mapped and system streams
 * are handled to prevent resource leaks or process deadlocks.</p>
 *
 * @author Bohdan Shakhov
 */
public final class ProcessHelper {

  private static final Logger log = LoggerFactory.getLogger(ProcessHelper.class);

  /**
   * Spawns a long-running external process for the recorder application.
   * <p><b>Key behaviors:</b>
   * <ul>
   * <li>Sets the working directory to the parent folder of the executable.</li>
   * <li>Merges Error and Output streams to simplify resource management.</li>
   * <li>Discards output to ensure the process doesn't block if the buffer fills up.</li>
   * <li>Displays a UI error dialog if the process fails to launch.</li>
   * </ul>
   * </p>
   *
   * @param path The full command line string (including executable and arguments).
   * @return The {@link Process} handle for the newly started application.
   * @throws RuntimeException If the process fails to start, wrapping the original {@link IOException}.
   */
  public static Process execute(final String path) {
    try {
      File executable = new File(path);
      File workingDir = executable.getParentFile();

      ProcessBuilder pb = new ProcessBuilder(path.split(" "))
        .directory(workingDir)
        .redirectErrorStream(true)
        .redirectOutput(ProcessBuilder.Redirect.DISCARD);
      return pb.start();
    } catch (IOException e) {
      Messages.showErrorDialog(
        ActiveProjectHolder.getActiveProject(),
        e.getMessage(),
        "Failed to Start Recorder"
      );
      throw new RuntimeException("Failed to start process: " + path, e);
    }
  }

  /**
   * Executes a transient system command without blocking the UI or capturing output.
   * * <p>This is primarily used for "fire-and-forget" cleanup tasks like {@code pkill}
   * or {@code osascript} where the result code is less important than the attempt.</p>
   *
   * @param args The command and its arguments as separate strings.
   */
  public static void runSilent(final String... args) {
    try {
      new ProcessBuilder(args)
        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
        .redirectError(ProcessBuilder.Redirect.DISCARD)
        .start()
        .waitFor();
    } catch (Exception e) {
      log.warn("Silent execution failed for: {}", args, e);
    }
  }

}
