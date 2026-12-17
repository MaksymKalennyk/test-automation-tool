package com.intellij.ide.recorder.launch;

import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.ui.Messages;

/**
 * A fallback implementation of {@link RecorderLaunchStrategy} used when the host
 * operating system cannot be identified or is not supported.
 * <p>This class follows the <b>Null Object Pattern</b>. Instead of returning {@code null}
 * from the {@link com.intellij.ide.recorder.OperatingSystem} factory, this strategy
 * is used to provide a consistent interface while notifying the user of the
 * compatibility issue via IDE dialogs.</p>
 *
 * @author Bohdan Shakhov
 */
public final class UnsupportedRecorderLaunchStrategy implements RecorderLaunchStrategy {

  @Override
  public void start() {
    Messages.showErrorDialog(
      ActiveProjectHolder.getActiveProject(),
      "Unable to determine OS",
      "Failed to Start Recorder"
    );
  }

  @Override
  public void stop() {
    Messages.showErrorDialog(
      ActiveProjectHolder.getActiveProject(),
      "Unable to determine OS",
      "Failed to Stop Recorder"
    );
  }

}
