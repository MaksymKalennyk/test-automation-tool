package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.action;

import com.intellij.concurrency.JobScheduler;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.tree.xmlTree.util.PathUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.suggestion.commons.CommonSuggestionConstants;
import com.intellij.openapi.ui.MessageDialogBuilder;
import com.intellij.openapi.ui.Messages;
import com.intellij.recorder.RecorderController;
import com.intellij.testlum.impl.TestlumComponentNamesBundle;

import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Action handler for initiating or terminating the recorder session via a mouse click
 * on a specific tree node area within the Scenario Tree.
 * <p>This class implements {@link ScenarioTreeClickAction} to provide a custom hit-testing
 * mechanism that detects clicks within a specific coordinate offset relative to a tree
 * node's bounds, effectively acting as a "Run/Stop" button for the recording process.</p>
 * <p>The action interacts with the {@link RecorderController} to manage the lifecycle
 * of the recorder process and ensures only one scenario is recorded at a time.</p>
 *
 * @author Bohdan Shakhov
 */
public final class RunRecorderClickAction implements ScenarioTreeClickAction {

  /**
   * The reference size used to calculate the relative position of the hit-box.
   */
  private static final int RUN_RECORDER_BUTTON_SIZE = 100;

  /**
   * Application-level service used to control the external recorder process.
   * @see <a href="../../../../../../../../../../../../../platform/platform-resources/src/META-INF/LangExtensions.xml">LangExtension.xml</a>
   */
  private final RecorderController recorderController = ApplicationManager.getApplication()
    .getService(RecorderController.class);

  /**
   * Determines if a mouse event occurred within the virtual 'Run Recorder' button area
   * associated with a tree node.
   *
   * @param event       The mouse event containing click coordinates.
   * @param bounds      The bounding rectangle of the specific tree node.
   * @param clickedNode The node object being evaluated (unused in this implementation).
   * @return true if the click falls within the designated hit-box; false otherwise.
   */
  @Override
  public boolean isHit(final MouseEvent event, final Rectangle bounds, final DefaultMutableTreeNode clickedNode) {
    return isClickInsideRunRecorderButtonArea(event.getX(), bounds);
  }

  /**
   * Executes the recorder logic based on the current state of the {@link RecorderController}.
   * <p>Logic Flow:
   * <ul>
   * <li>If the recorder is not running: Attempts to start recording for the current file.</li>
   * <li>If the recorder is running on the <b>same</b> file: Stops the recorder.</li>
   * <li>If the recorder is running on a <b>different</b> file: Displays an error message
   * to the user to prevent multi-file recording conflicts.</li>
   * </ul>
   * </p>
   *
   * @param clickedNode The tree node that was clicked.
   * @param fileEditor  The editor instance containing the file context for the recorder.
   */
  @Override
  public void execute(final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    Path currentPath = Paths.get(fileEditor.getFile().getPath());
    if (!recorderController.isRunning()) {
      startRecorder(currentPath);
      fileEditor.getXmlTree().repaint();
      return;
    }

    recorderController.getLaunchedScenarioPath().ifPresent(activePath -> {
      if (activePath.equals(currentPath)) {
        recorderController.stop();
        fileEditor.getXmlTree().repaint();
      } else {
        showYesNoDialogForRelaunch(activePath, currentPath, fileEditor);
      }
    });
  }

  @Override
  public void execute(final MouseEvent e, final DefaultMutableTreeNode clickedNode, final XmlPreviewFileEditor fileEditor) {
    this.execute(clickedNode, fileEditor);
  }

  @Override
  public Optional<String> getToolTipText() {
    return Optional.of(TestlumComponentNamesBundle.message("tooltip.run.recorder.show"));
  }

  /**
   * Performs coordinate-based hit testing to determine if the user clicked the specific
   * UI region dedicated to the recorder toggle.
   * * <p>Note: This method uses hardcoded offsets (-35 to 0 for X, 100 to 120 for Y)
   * relative to the node bounds. These offsets represent the visual 'Run' icon position.</p>
   *
   * @param clickX The X coordinate of the mouse click.
   * @param bounds The visual bounds of the tree node.
   * @return true if the coordinates match the hit-box.
   */
  private static boolean isClickInsideRunRecorderButtonArea(final int clickX, final Rectangle bounds) {
    int nodeRightX = bounds.x + bounds.width;
    int x = nodeRightX - RUN_RECORDER_BUTTON_SIZE;
    int clickedAreaX = clickX - x;
    boolean insideByX = clickedAreaX > -35 && clickedAreaX < 0;
    int nodeTopY = bounds.y;
    int clickedAreaY = nodeTopY + RUN_RECORDER_BUTTON_SIZE;

    boolean insideByY = clickedAreaY > 100 && clickedAreaY < 120;

    return insideByX && insideByY;
  }

  private void startRecorder(final Path currentScenarioPath) {
    try {
      recorderController.start(currentScenarioPath);
    } catch (IOException e) {
      Messages.showErrorDialog(ActiveProjectHolder.getActiveProject(), e.getMessage(), "Error While Launching Recorder");
    }
  }

  private void showYesNoDialogForRelaunch(final Path alreadyOpenedScenarioInRecorderPath, final Path currentScenarioPath,
                                          final XmlPreviewFileEditor fileEditor) {
    String message = """
      Recorder already opened for scenario:
      %s
      Do You want to re-open recorder for current scenario?
      """.formatted(PathUtil.getRelativePath(alreadyOpenedScenarioInRecorderPath, CommonSuggestionConstants.SCENARIOS_FOLDER_NAME));

    boolean needToReopenRecorder = MessageDialogBuilder.yesNo("Recorder Already Opened", message, Messages.getQuestionIcon())
      .ask(ActiveProjectHolder.getActiveProject());

    if (needToReopenRecorder) {
      recorderController.stop();
      JobScheduler.getScheduler().schedule(() -> {
        ApplicationManager.getApplication().invokeLater(() -> {
          this.startRecorder(currentScenarioPath);
          fileEditor.getXmlTree().repaint();
        });
      }, 2000, TimeUnit.MILLISECONDS);
    }
  }
}
