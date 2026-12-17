package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util;

import java.nio.file.Path;

/**
 * Utility class for performing hierarchical operations on {@link Path} objects.
 * <p>Provides specialized logic for path manipulation within the XML UI Editor context,
 * specifically for normalizing paths relative to project-defined anchor points.</p>
 *
 * @author Bohdan Shakhov
 */
public final class PathUtil {

  private PathUtil() {

  }

  /**
   * Extracts a sub-path starting immediately after the first occurrence of a specific directory name.
   * <p>This is useful for converting absolute system paths into domain-specific relative paths
   * (e.g., converting a full disk path into a scenario-relative path by slicing after "scenarios").</p>
   *
   * <p><b>Example:</b>
   * <pre>
   * Path full = Paths.get("/Users/project/resources/scenarios/web/scenario.xml");
   * Path result = PathUtil.getRelativePath(full, "scenarios");
   * result is "web/scenario.xml"
   * </pre>
   * </p>
   *
   * @param fullPath  The original absolute or relative path to be processed.
   * @param fromPoint The name of the directory/element to act as the slicing anchor.
   * @return A new {@link Path} representing the tail of the original path after the anchor point;
   * returns the original {@code fullPath} if the anchor point is not found.
   */
  public static Path getRelativePath(final Path fullPath, final String fromPoint) {
    int nameCount = fullPath.getNameCount();

    for (int i = 0; i < nameCount; i++) {
      if (fromPoint.equals(fullPath.getName(i).toString())) {
        return fullPath.subpath(i + 1, nameCount);
      }
    }

    return fullPath;
  }

}
