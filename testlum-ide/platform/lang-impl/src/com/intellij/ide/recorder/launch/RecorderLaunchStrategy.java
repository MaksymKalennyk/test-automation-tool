package com.intellij.ide.recorder.launch;

/**
 * Defines the contract for launching and terminating the external recorder application.
 * <p>Implementations of this interface handle the platform-specific complexities
 * of process execution, such as command-line arguments, environment variables,
 * and native process handles for Windows, macOS, and Linux.</p>
 * <p>This strategy is typically retrieved via {@link com.intellij.ide.recorder.OperatingSystem#getLaunchStrategy()}.</p>
 *
 * @author Bohdan Shakhov
 */
public interface RecorderLaunchStrategy {

  void start();

  void stop();

}
