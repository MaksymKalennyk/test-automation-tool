package com.intellij.ide.recorder.launch;

import com.intellij.ide.recorder.launch.util.PathHelper;
import com.intellij.ide.recorder.launch.util.ProcessHelper;

/**
 * Linux-specific implementation of the {@link RecorderLaunchStrategy}.
 * <p>Unlike the macOS strategy which delegates to the system 'open' command,
 * this implementation directly manages the recorder process handle. It also
 * handles Linux-specific sandbox requirements and cleanup of associated
 * WebDriver binaries.</p>
 *
 * @author Bohdan Shakhov
 */
public final class LinuxRecorderLaunchStrategy implements RecorderLaunchStrategy {

  private Process process;

  /**
   * Constructs the execution path and launches the Linux binary.
   * <p>The launch command includes the {@code --no-sandbox} flag, which is
   * frequently required in Linux environments (especially within containers
   * or certain desktop distributions) to allow the underlying Chromium
   * engine to initialize correctly.</p>
   */
  @Override
  public void start() {
    String path = PathHelper.constructPath("bin", "TestlumRecorderLin", "@seleniumhqselenium-ide --no-sandbox");
    process = ProcessHelper.execute(path);
  }

  /**
   * Terminates the recorder process and cleans up driver orphans.
   * <p>This implementation performs a two-step cleanup:
   * <ol>
   * <li>Destroys the main recorder process handle captured during {@link #start()}.</li>
   * <li>Forcefully kills any orphaned {@code chromedriver} processes that may
   * have been spawned by the recorder and failed to close gracefully.</li>
   * </ol>
   * </p>
   */
  @Override
  public void stop() {
    if (process != null) {
      process.destroy();
      ProcessHelper.runSilent("killall", "chromedriver");
    }
  }

}
