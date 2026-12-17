package com.intellij.ide.recorder.launch;


import com.intellij.ide.recorder.launch.util.ProcessHelper;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * macOS-specific implementation of the {@link RecorderLaunchStrategy}.
 * <p>This strategy utilizes standard macOS system utilities to manage the application lifecycle:
 * <ul>
 * <li><b>open:</b> Used to launch the packaged {@code .app} bundle.</li>
 * <li><b>osascript:</b> Used to send a graceful "quit" signal via AppleScript.</li>
 * <li><b>pkill:</b> Used as a fallback to ensure the process tree is fully terminated.</li>
 * </ul>
 * </p>
 *
 * @author Bohdan Shakhov
 */
public final class MacRecorderLaunchStrategy implements RecorderLaunchStrategy {

  /**
   * Launches the Testlum Recorder using the macOS {@code open} command.
   * <p>The strategy targets the specific path within the Testlum Desktop PE application bundle.
   * By using {@code open -a}, the OS handles application initialization and bringing the
   * window to the foreground if it is already running.</p>
   */
  @Override
  public void start() {
    ProcessHelper.runSilent("open", "-a", "/Applications/Testlum Desktop PE.app/Contents/Testlum Recorder.app");
  }

  /**
   * Terminates the recorder session using a two-stage shutdown process.
   * <p>1. <b>Graceful Shutdown:</b> Executes an AppleScript via {@code osascript} to request
   * that the application quit normally. This allows the recorder to perform internal cleanup
   * or save state if necessary.</p>
   * <p>2. <b>Forced Cleanup:</b> Executes {@code pkill -f} to terminate any remaining
   * background processes matching the recorder's name, ensuring no orphaned processes
   * block future sessions.</p>
   */
  @Override
  public void stop() {
    Optional<ProcessHandle> recorder = findRecorderProcess();

    ProcessHelper.runSilent("osascript", "-e", "tell application \"Testlum Recorder\" to quit");

    recorder.ifPresent(handle -> {
      try {
        handle.onExit().get(5, TimeUnit.SECONDS);
      } catch (TimeoutException e) {
        handle.destroyForcibly();
      } catch (ExecutionException ignored) {

      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    });
  }

  private static Optional<ProcessHandle> findRecorderProcess() {
    return ProcessHandle.allProcesses()
      .filter(process -> process.info().command()
        .map(command -> command.endsWith("Contents/MacOS/Testlum Recorder"))
        .orElse(false))
      .findFirst();
  }


}
