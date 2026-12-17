package com.intellij.ide.recorder.launch;

import com.intellij.ide.recorder.launch.util.PathHelper;
import com.intellij.ide.recorder.launch.util.ProcessHelper;

/**
 * Windows-specific implementation of the {@link RecorderLaunchStrategy}.
 * <p>This strategy manages the execution of the Windows executable (.exe) version
 * of the Testlum Recorder. It maintains a direct handle to the child process to
 * ensure that the IDE can monitor and terminate the recorder session reliably.</p>
 *
 * @author Bohdan Shakhov
 */
public final class WindowsRecorderLaunchStrategy implements RecorderLaunchStrategy {

  private Process process;

  /**
   * Locates and launches the Windows recorder binary.
   * <p>Note that on Windows, the binary is expected to be located within the {@code jbr}
   * (JetBrains Runtime) subdirectory of the plugin distribution. This method utilizes
   * {@link ProcessHelper#execute(String)} to spawn the process without a visible
   * console window where possible.</p>
   */
  @Override
  public void start() {
    String pathToExe = PathHelper.constructPath("jbr", "TestlumRecorderWin", "Testlum Recorder.exe");
    this.process = ProcessHelper.execute(pathToExe);
  }

  /**
   * Terminates the Windows recorder process.
   * <p>If a process handle is active, this method sends a termination signal
   * (SIGTERM equivalent) via {@link Process#destroy()}. On Windows, this
   * effectively closes the application and its associated window handles.</p>
   */
  @Override
  public void stop() {
    if (process != null && process.isAlive()) {
      ProcessHelper.runSilent("taskkill", "/F", "/T", "/PID", String.valueOf(process.pid()));
    }
  }

}
