package com.intellij.ide.recorder.launch.util;

import static java.io.File.separator;

/**
 * Utility class for resolving absolute file system paths to external binaries
 * bundled within the plugin or IDE distribution.
 * <p>This helper specifically handles "upward-then-downward" path resolution,
 * allowing the recorder to locate executables relative to a specific ancestor
 * directory rather than the current working directory.</p>
 *
 * @author Bohdan Shakhov
 */
public final class PathHelper {

  /**
   * Constructs an absolute path by traversing up from the current user directory
   * to a specified marker, then descending into the target folder and file.
   * <p><b>Example Logic:</b><br>
   * If {@code user.dir} is {@code /home/user/idea/bin}, calling
   * {@code constructPath("bin", "tools", "recorder.sh")} will:
   * <ol>
   * <li>Find the last index of "/bin".</li>
   * <li>Strip the path to {@code /home/user/idea}.</li>
   * <li>Append the new segments to produce {@code /home/user/idea/tools/recorder.sh}.</li>
   * </ol>
   * </p>
   *
   * @param stopAt         The directory name used as the "anchor" for upward traversal
   * (e.g., "bin" or "plugins").
   * @param folderName     The target sub-directory containing the binary.
   * @param executableName The name of the binary file (including extension if applicable).
   * @return A fully qualified absolute path string.
   * @throws StringIndexOutOfBoundsException if the {@code stopAt} marker is not
   * found in the current {@code user.dir}.
   */
  public static String constructPath(final String stopAt, final String folderName, final String executableName) {
    String userDir = System.getProperty("user.dir");
    return userDir.substring(0, userDir.lastIndexOf(separator.concat(stopAt)))
      .concat(separator)
      .concat(folderName)
      .concat(separator)
      .concat(executableName);
  }

}
