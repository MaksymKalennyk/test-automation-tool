package org.jetbrains.idea.svn.actions;

import com.intellij.execution.ExecutionBundle;
import com.intellij.icons.ExpUiIcons;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.ex.AnActionListener;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vcs.VcsException;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import git4idea.commands.Git;
import git4idea.commands.GitCommand;
import git4idea.commands.GitCommandResult;
import git4idea.commands.GitLineHandler;
import git4idea.repo.GitRepository;
import git4idea.repo.GitRepositoryManager;
import org.jetbrains.annotations.NotNull;

import static com.intellij.openapi.ui.Messages.showErrorDialog;

public class RunTestsInCloudAction extends AnAction implements DumbAware, AnActionListener {

  @Override
  public void update(@NotNull AnActionEvent e) {
    Presentation presentation = e.getPresentation();
    presentation.setText(ExecutionBundle.message("run.cloud.start.action.text"));
    presentation.setDescription(ExecutionBundle.message("run.cloud.start.action.text.description"));
    presentation.setIcon(ExpUiIcons.Run.RunInCloud);

    if (!LoginDetailsKeeper.getInstance().isHasActiveSubscription() && !LoginDetailsKeeper.getInstance().isTrialActive()) {
        presentation.setEnabled(false);
      }
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    Project project = e.getProject();
    if (project == null) {
      return;
    }

    ApplicationManager.getApplication().executeOnPooledThread(() -> {
      GitRepositoryManager repositoryManager = GitRepositoryManager.getInstance(project);
      GitRepository repository = repositoryManager.getRepositories().stream().findFirst().orElse(null);

      if (repository == null) {
        ApplicationManager.getApplication()
          .invokeLater(() -> showErrorDialog("No Git repository found in the current project.", "Error")
          );
        return;
      }

      try {
        commitChanges(project, repository);
        pushChanges(project, repository);
      }
      catch (VcsException ex) {
        ApplicationManager.getApplication()
          .invokeLater(() -> showErrorDialog("Failed to commit and push changes: " + ex.getMessage(), "Error")
          );
      }
    });
  }

  @Override
  public @NotNull ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.BGT;
  }

  private static void commitChanges(Project project, GitRepository repository) throws VcsException {
    String commitMessage = "Committing changes via IntelliJ plugin";

    GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), GitCommand.COMMIT);
    handler.addParameters("-m", commitMessage);

    GitCommandResult result = Git.getInstance().runCommand(handler);

    if (!result.success()) {
      throw new VcsException("Failed to commit changes: " + result.getErrorOutputAsJoinedString());
    }

    ApplicationManager.getApplication()
      .invokeLater(() -> Messages.showInfoMessage("Commit successful.", "Success"));
  }

  private static void pushChanges(Project project, GitRepository repository) throws VcsException {
    GitLineHandler handler = new GitLineHandler(project, repository.getRoot(), GitCommand.PUSH);
    handler.addParameters("origin", repository.getCurrentBranchName());

    GitCommandResult result = Git.getInstance().runCommand(handler);

    if (!result.success()) {
      throw new VcsException("Failed to push changes: " + result.getErrorOutputAsJoinedString());
    }

    ApplicationManager.getApplication()
      .invokeLater(() -> Messages.showInfoMessage("Push successful.", "Success"));
  }
}
