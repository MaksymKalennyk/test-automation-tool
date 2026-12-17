package com.intellij.ide.recorder;

import com.intellij.ide.recorder.launch.*;

import java.util.Arrays;

/**
 * Enumeration representing the host operating system, used to provide
 * platform-specific execution logic for the Scenario Recorder.
 * * <p>This enum acts as a Factory for {@link RecorderLaunchStrategy},
 * ensuring that the correct binary execution commands are used for
 * Windows, macOS, or Linux environments.</p>
 *
 * @author Bohdan Shakhov
 */
public enum OperatingSystem {

  WINDOWS("win"),
  LINUX("lin"),
  MAC("mac"),
  UNKNOWN("");

  /**
   * Cached reference to the current host operating system.
   * Determined once during class initialization.
   */
  private static final OperatingSystem CURRENT = detect();

  /** A partial string fragment found in the "os.name" system property
   * used to identify the platform.
   */
  private final String keyword;

  OperatingSystem(final String keyword) {
    this.keyword = keyword;
  }

  /**
   * Returns the detected operating system of the current JVM host.
   * @return The {@link OperatingSystem} constant representing the host environment.
   */
  public static OperatingSystem getCurrent() {
    return CURRENT;
  }

  /**
   * Provides the appropriate execution strategy for the current platform.
   * <p><b>Implementation Note:</b> This method uses a switch expression to
   * instantiate strategies lazily. This prevents the JVM from loading all
   * platform-specific classes (e.g., Mac-specific classes on Windows),
   * which significantly improves IDE startup performance.</p>
   *
   * @return A concrete implementation of {@link RecorderLaunchStrategy}
   * tailored for the current OS.
   */
  public RecorderLaunchStrategy getLaunchStrategy() {
    return switch (this) {
      case WINDOWS -> new WindowsRecorderLaunchStrategy();
      case LINUX -> new LinuxRecorderLaunchStrategy();
      case MAC -> new MacRecorderLaunchStrategy();
      default -> new UnsupportedRecorderLaunchStrategy();
    };
  }

  /**
   * Detects the host OS by inspecting the {@code os.name} system property.
   * @return The matching {@link OperatingSystem} or {@link #UNKNOWN} if no match is found.
   */
  private static OperatingSystem detect() {
    String osName = System.getProperty("os.name").toLowerCase();
    return Arrays.stream(values())
      .filter(os -> !os.keyword.isEmpty() && osName.contains(os.keyword))
      .findFirst()
      .orElse(UNKNOWN);
  }

}
