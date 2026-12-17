// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.updateSettings.impl;

import com.intellij.execution.process.ProcessIOExecutorService;
import com.intellij.ide.AppLifecycleListener;
import com.intellij.ide.IdeBundle;
import com.intellij.ide.actions.WhatsNewAction;
import com.intellij.ide.plugins.IdeaPluginDescriptor;
import com.intellij.ide.plugins.InstalledPluginsState;
import com.intellij.ide.plugins.PluginManagerConfigurable;
import com.intellij.ide.plugins.PluginManagerCore;
import com.intellij.ide.util.PropertiesComponent;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationAction;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.application.*;
import com.intellij.openapi.application.ex.ApplicationInfoEx;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.extensions.ExtensionNotApplicableException;
import com.intellij.openapi.extensions.PluginId;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.fileEditor.FileEditorManagerListener;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManager;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.StartupActivity;
import com.intellij.openapi.updateSettings.UpdateStrategyCustomization;
import com.intellij.openapi.updateSettings.impl.core.*;
import com.intellij.openapi.updateSettings.impl.installers.LinuxUpdateApplier;
import com.intellij.openapi.updateSettings.impl.installers.MacUpdateApplier;
import com.intellij.openapi.updateSettings.impl.installers.WindowsUpdateApplier;
import com.intellij.openapi.util.BuildNumber;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.SystemInfo;
import com.intellij.openapi.util.text.HtmlBuilder;
import com.intellij.openapi.util.text.HtmlChunk;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties;
import com.intellij.util.concurrency.AppExecutorUtil;
import com.intellij.util.io.HttpRequests;
import com.intellij.util.text.DateFormatUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;
import software.amazon.awssdk.regions.Region;

import javax.swing.event.HyperlinkEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.lang.Math.max;

@SuppressWarnings("LightServiceMigrationCode")
final class UpdateCheckerService {
  public static UpdateCheckerService getInstance() {
    return ApplicationManager.getApplication().getService(UpdateCheckerService.class);
  }

  static final String SELF_UPDATE_STARTED_FOR_BUILD_PROPERTY = "ide.self.update.started.for.build";

  private static final Logger LOG = Logger.getInstance(UpdateCheckerService.class);

  private static final long CHECK_INTERVAL = DateFormatUtil.DAY;
  private static final String ERROR_LOG_FILE_NAME = "idea_updater_error.log"; // must be equal to 'com.intellij.updater.Runner.ERROR_LOG_FILE_NAME'
  private static final String PREVIOUS_BUILD_NUMBER_PROPERTY = "ide.updates.previous.build.number";
  private static final String OLD_DIRECTORIES_SCAN_SCHEDULED = "ide.updates.old.dirs.scan.scheduled";
  private static final int OLD_DIRECTORIES_SCAN_DELAY_DAYS = 7;
  private static final int OLD_DIRECTORIES_SHELF_LIFE_DAYS = 180;
  private static final String S3_KEY_PREFIX = "";
  private static final Region S3_REGION = Region.of("eu-north-1");
  private static final String CHANGELOG_FILENAME = "changelog.md";
  private static final String DMG_PREFIX = "TestlumIDE_";
  private static final long EXTERNAL_CHECK_INTERVAL_MS = DateFormatUtil.DAY;
  private static final String LAST_EXTERNAL_CHECK_PROPERTY = "ide.last.external.update.check";

  private volatile ScheduledFuture<?> myScheduledCheck;
  private final UpdateProvider provider = new S3UpdateProvider(
    BuildConfigProperties.INSTANCE.getS3UpdateBucket(), S3_REGION, CHANGELOG_FILENAME, DMG_PREFIX, S3_KEY_PREFIX
  );
  private final UpdateDownloader downloader = new HttpUpdateDownloader();

  private UpdateApplier selectInstaller() {
    if (SystemInfo.isMac) return new MacUpdateApplier();
    if (SystemInfo.isWindows) return new WindowsUpdateApplier();
    return new LinuxUpdateApplier();
  }

  static final class MyAppLifecycleListener implements AppLifecycleListener {
    @Override
    public void appStarted() {
      Application app = ApplicationManager.getApplication();
      if (!(app.isCommandLine() || app.isHeadlessEnvironment() || app.isUnitTestMode())) {
        getInstance().appStarted();
      }
    }
  }

  public void queueNextCheck() {
    queueNextCheck(CHECK_INTERVAL);
  }

  public void cancelChecks() {
    ScheduledFuture<?> future = myScheduledCheck;
    if (future != null) future.cancel(false);
  }

  private void appStarted() {
    UpdateSettings settings = UpdateSettings.getInstance();
    updateDefaultChannel(settings);
    if (settings.isCheckNeeded() || settings.isPluginsCheckNeeded()) {
      scheduleFirstCheck(settings);
    }
    scheduleExternalCheck();
  }

  private static void updateDefaultChannel(UpdateSettings settings) {
    ChannelStatus current = settings.getSelectedChannelStatus();
    LOG.info("channel: " + current.getCode());

    UpdateStrategyCustomization customization = UpdateStrategyCustomization.getInstance();
    ChannelStatus changedChannel = customization.changeDefaultChannel(current);
    if (changedChannel != null) {
      settings.setSelectedChannelStatus(changedChannel);
      LOG.info("channel set to '" + changedChannel.getCode() + "' by " + customization.getClass().getName());
      return;
    }

    var appInfo = ApplicationInfoEx.getInstanceEx();

    if (appInfo.isMajorEAP() && current != ChannelStatus.EAP && customization.forceEapUpdateChannelForEapBuilds()) {
      settings.setSelectedChannelStatus(ChannelStatus.EAP);
      LOG.info("channel forced to 'eap'");
      if (!ConfigImportHelper.isFirstSession()) {
        String title = IdeBundle.message("updates.notification.title", ApplicationNamesInfo.getInstance().getFullProductName());
        String message = IdeBundle.message("update.channel.enforced", ChannelStatus.EAP);
        //UpdateChecker.getNotificationGroup()
        //  .createNotification(title, message, NotificationType.INFORMATION)
        //  .setDisplayId("ide.update.channel.switched")
        //  .notify(null);
      }
    }

    if (!appInfo.isEAP() && !appInfo.isPreview() && current == ChannelStatus.EAP && ConfigImportHelper.isConfigImported()) {
      settings.setSelectedChannelStatus(ChannelStatus.RELEASE);
      LOG.info("channel set to 'release'");
    }
  }

  private void scheduleFirstCheck(UpdateSettings settings) {
    BuildNumber currentBuild = ApplicationInfo.getInstance().getBuild();
    BuildNumber lastBuildChecked = BuildNumber.fromString(settings.getLastBuildChecked());
    long timeSinceLastCheck = max(System.currentTimeMillis() - settings.getLastTimeChecked(), 0);

    if (lastBuildChecked == null || currentBuild.compareTo(lastBuildChecked) > 0 || timeSinceLastCheck >= CHECK_INTERVAL) {
      checkUpdates();
    }
    else {
      queueNextCheck(CHECK_INTERVAL - timeSinceLastCheck);
    }
  }

  private void queueNextCheck(long delay) {
    myScheduledCheck = AppExecutorUtil.getAppScheduledExecutorService().schedule(() -> checkUpdates(), delay, TimeUnit.MILLISECONDS);
  }

  private void checkUpdates() {
    UpdateSettings settings = UpdateSettings.getInstance();
    if (settings.isCheckNeeded() || settings.isPluginsCheckNeeded()) {
      UpdateChecker.updateAndShowResult().doWhenProcessed(() -> queueNextCheck());
    }
    checkExternalUpdate();
  }

  private void scheduleExternalCheck() {
    AppExecutorUtil.getAppScheduledExecutorService().scheduleWithFixedDelay(
      this::checkExternalUpdate, 10_000, EXTERNAL_CHECK_INTERVAL_MS, TimeUnit.MILLISECONDS
    );
  }

  private void checkExternalUpdate() {
    long now = System.currentTimeMillis();

    PropertiesComponent properties = PropertiesComponent.getInstance();
    long lastCheck = properties.getLong(LAST_EXTERNAL_CHECK_PROPERTY, 0L);

    if (now - lastCheck < EXTERNAL_CHECK_INTERVAL_MS) {
      return;
    }

    properties.setValue(LAST_EXTERNAL_CHECK_PROPERTY, String.valueOf(now));

    AppExecutorUtil.getAppExecutorService().execute(() -> {
      try {
        String buildString = ApplicationInfo.getInstance().getBuild().asString();
        String currentVersion = extractBuildVersion(buildString);

        List<String> versions = provider.listVersions();
        String latestVersion = versions.isEmpty() ? null : versions.get(versions.size() - 1);

        if (latestVersion != null && isVersionGreater(latestVersion, currentVersion)) {
          ReleaseInfo release = provider.getRelease(latestVersion);
          String changelog = HttpRequests.request(release.changelogUrl()).readString();
          UpdateInfo info = new UpdateInfo(release.version(), release.artifactUrl(), changelog);
          showExternalUpdateNotification(info);
        }
      }
      catch (Exception e) {
        LOG.warn("External update check failed", e);
      }
    });
  }

  private static String extractBuildVersion(String buildString) {
    Pattern pattern = Pattern.compile("IC-([\\d.]+)");
    Matcher matcher = pattern.matcher(buildString);
    if (matcher.find()) return matcher.group(1);
    return "";
  }

  private int compareVersions(String a, String b) {
    String[] as = a.split("\\.");
    String[] bs = b.split("\\.");
    int len = max(as.length, bs.length);
    for (int i = 0; i < len; i++) {
      int ai = i < as.length ? Integer.parseInt(as[i]) : 0;
      int bi = i < bs.length ? Integer.parseInt(bs[i]) : 0;
      if (ai != bi) return ai - bi;
    }
    return 0;
  }

  private boolean isVersionGreater(String a, String b) {
    return compareVersions(a, b) > 0;
  }

  private void showExternalUpdateNotification(UpdateInfo info) {
    Notification notification = new Notification(
      IdeBundle.message("updates.notify.group"),
      IdeBundle.message("updates.available.title"),
      IdeBundle.message("updates.available.text", info.version),
      NotificationType.INFORMATION
    );

    notification.addAction(NotificationAction.createSimple(
      IdeBundle.message("updates.available.action"),
      () -> {
        Notifications.Bus.notify(new Notification(
          IdeBundle.message("updates.notify.group"),
          IdeBundle.message("updates.notify.download.title"),
          IdeBundle.message("updates.notify.download.text"),
          NotificationType.INFORMATION
        ));
        ApplicationManager.getApplication().executeOnPooledThread(() -> downloadAndInstall(info));
      }
    ));

    Notifications.Bus.notify(notification);
  }

  private void downloadAndInstall(UpdateInfo info) {
    ProgressManager.getInstance().run(new Task.Backgroundable(null, "Downloading Testlum IDE update", true) {
      @Override
      public void run(@NotNull ProgressIndicator indicator) {
        try {
          String suffix = SystemInfo.isMac ? ".dmg" : (SystemInfo.isWindows ? ".exe" : ".AppImage");
          Path artifact = downloader.downloadArtifact(info.url, suffix, indicator);

          Path changelogPath = Paths.get(PathManager.getConfigPath(), "changelog-after-update.md");
          Files.writeString(changelogPath, info.changelog);
          LOG.info("[Changelog] written to " + changelogPath + " (size=" + Files.size(changelogPath) + ")");

          UpdateApplier applier = selectInstaller();
          Path helper = Paths.get(
            IdeBundle.message("updates.app.dir"),
            IdeBundle.message("updates.app.name") + IdeBundle.message("updates.script.relative.path")
          );
          applier.install(new InstallRequest(
            artifact,
            helper,
            IdeBundle.message("updates.app.dir"),
            IdeBundle.message("updates.mac.prompt")
          ));
        }
        catch (Exception e) {
          LOG.warn("Update failed", e);
          Notifications.Bus.notify(new Notification(
            IdeBundle.message("updates.notify.group"),
            IdeBundle.message("updates.notify.error.title"),
            IdeBundle.message("updates.notify.error.text", e.getMessage()),
            NotificationType.ERROR
          ));
        }
      }
    });
  }

  public static void showChangelogIfExists(@Nullable Project project) {
    Path changelogPath = Paths.get(PathManager.getConfigPath(), "changelog-after-update.md");
    try {
      if (!Files.exists(changelogPath)) return;

      Runnable deleteNow = () -> ApplicationManager.getApplication().executeOnPooledThread(() -> {
        try {
          Files.deleteIfExists(changelogPath);
          var vf = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(changelogPath);
          if (vf != null) vf.refresh(false, false);
        } catch (IOException e) {
          LOG.warn("[Changelog] delete failed", e);
        }
      });

      if (project != null && !project.isDisposed()) {
        var vFile = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(changelogPath);
        if (vFile != null) {
          AtomicBoolean deleted = new AtomicBoolean(false);
          var connection = project.getMessageBus().connect(project);
          connection.subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, new FileEditorManagerListener() {
            @Override
            public void fileClosed(@NotNull FileEditorManager manager, @NotNull VirtualFile closedFile) {
              Project p = manager.getProject();
              if (p.isDisposed()) return;
              if (!closedFile.equals(vFile)) return;
              if (deleted.compareAndSet(false, true)) {
                deleteNow.run();
                Disposer.dispose(connection);
              }
            }
          });

          ApplicationManager.getApplication().invokeLater(() -> {
            new OpenFileDescriptor(project, vFile).navigateInEditor(project, true);
          });
        }
      }
    }
    catch (Exception e) {
      LOG.warn("[Changelog] Failed to show changelog", e);
    }
  }

  public void checkForUpdatesManually(@Nullable Project project) {
    ProgressManager.getInstance().run(new Task.Backgroundable(project, IdeBundle.message("updates.checking.task.title"),
                                                              false) {
      @Override
      public void run(@NotNull ProgressIndicator indicator) {
        indicator.setText(IdeBundle.message("updates.checking.task.text"));
        try {
          String buildString = ApplicationInfo.getInstance().getBuild().asString();
          String currentVersion = extractBuildVersion(buildString);

          List<String> versions = provider.listVersions();
          String latestVersion = versions.isEmpty() ? null : versions.get(versions.size() - 1);

          ApplicationManager.getApplication().invokeLater(() -> {
            if (latestVersion != null && isVersionGreater(latestVersion, currentVersion)) {
              try {
                ReleaseInfo release = provider.getRelease(latestVersion);
                String changelog = HttpRequests.request(release.changelogUrl()).readString();
                UpdateInfo info = new UpdateInfo(release.version(), release.artifactUrl(), changelog);
                showExternalUpdateNotification(info);
              } catch (Exception e) {
                Notifications.Bus.notify(new Notification(
                  IdeBundle.message("updates.notify.group"),
                  IdeBundle.message("updates.check.failed"),
                  IdeBundle.message("updates.check.failed.details", e.getMessage()),
                  NotificationType.ERROR
                ), project);
              }
            } else {
              Notifications.Bus.notify(new Notification(
                IdeBundle.message("updates.notify.group"),
                IdeBundle.message("updates.check.no.updates.title"),
                IdeBundle.message("updates.check.no.updates"),
                NotificationType.INFORMATION
              ), project);
            }
          });
        } catch (Exception e) {
          ApplicationManager.getApplication()
            .invokeLater(() ->
                           Notifications.Bus.notify(new Notification(
                             IdeBundle.message("updates.notify.group"),
                             IdeBundle.message("updates.check.failed"),
                             IdeBundle.message("updates.check.failed.details", e.getMessage()),
                             NotificationType.ERROR), project));
        }
      }
    });
  }

  private static class UpdateInfo {
    final String version;
    final String url;
    final String changelog;
    UpdateInfo(String v, String u, String c) { version = v; url = u; changelog = c; }
  }

  static final class MyActivity implements StartupActivity.DumbAware {
    private static final AtomicBoolean ourStarted = new AtomicBoolean(false);

    MyActivity() {
      Application app = ApplicationManager.getApplication();
      if (app.isCommandLine() || app.isHeadlessEnvironment() || app.isUnitTestMode()) {
        throw ExtensionNotApplicableException.create();
      }
    }

    @Override
    public void runActivity(@NotNull Project project) {
      if (ourStarted.getAndSet(true)) return;

      BuildNumber current = ApplicationInfo.getInstance().getBuild();
      checkIfPreviousUpdateFailed(current);
      showWhatsNew(project, current);
      showSnapUpdateNotification(project, current);

      cleanupObsoleteCustomRepositories();

      showUpdatedPluginsNotification(project);

      ProcessIOExecutorService.INSTANCE.execute(() -> UpdateInstaller.cleanupPatch());

      showChangelogIfExists(project);

      deleteOldApplicationDirectories();
    }
  }

  private static void checkIfPreviousUpdateFailed(BuildNumber current) {
    PropertiesComponent properties = PropertiesComponent.getInstance();
    if (current.asString().equals(properties.getValue(SELF_UPDATE_STARTED_FOR_BUILD_PROPERTY)) &&
        new File(PathManager.getLogPath(), ERROR_LOG_FILE_NAME).length() > 0) {
      IdeUpdateUsageTriggerCollector.UPDATE_FAILED.log();
      LOG.info("The previous IDE update failed");
    }
    properties.unsetValue(SELF_UPDATE_STARTED_FOR_BUILD_PROPERTY);
  }

  private static void showWhatsNew(Project project, BuildNumber current) {
    String url = ApplicationInfoEx.getInstanceEx().getWhatsNewUrl();
    if (url != null && WhatsNewAction.isAvailable() && shouldShowWhatsNew(current, ApplicationInfoEx.getInstanceEx().isMajorEAP())) {
      if (UpdateSettings.getInstance().isShowWhatsNewEditor()) {
        ApplicationManager.getApplication().invokeLater(() -> WhatsNewAction.openWhatsNewPage(project, url));
        IdeUpdateUsageTriggerCollector.majorUpdateHappened(true);
      }
      else {
        IdeUpdateUsageTriggerCollector.majorUpdateHappened(false);
      }
    }
  }

  @VisibleForTesting
  static boolean shouldShowWhatsNew(@NotNull BuildNumber current, boolean majorEap) {
    UpdateSettings settings = UpdateSettings.getInstance();

    int lastShownFor = settings.getWhatsNewShownFor();
    if (lastShownFor == 0) {
      // migration from `PropertiesComponent`; safe to drop around 2024.2
      String fallbackProperty = "ide.updates.whats.new.shown.for";
      PropertiesComponent properties = PropertiesComponent.getInstance();
      lastShownFor = properties.getInt(fallbackProperty, 0);
      if (lastShownFor != 0) {
        properties.unsetValue(fallbackProperty);
        settings.setWhatsNewShownFor(lastShownFor);
      }
    }
    if (lastShownFor == 0) {
      // this ensures that the "what's new" page is shown _only_ for users who have updated from a previous version
      // (to detect updates, the method relies on imported settings; users starting from scratch are out of luck)
      settings.setWhatsNewShownFor(current.getBaselineVersion());
      return false;
    }

    if (!majorEap && lastShownFor < current.getBaselineVersion()) {
      Product product = loadProductData();
      if (product != null) {
        // checking whether the actual "what's new" page is relevant to the current release
        int lastRelease = product.getChannels().stream()
          .filter(channel -> channel.getLicensing() == UpdateChannel.Licensing.RELEASE && channel.getStatus() == ChannelStatus.RELEASE)
          .flatMap(channel -> channel.getBuilds().stream())
          .mapToInt(build -> build.getNumber().getBaselineVersion())
          .max().orElse(0);
        if (lastRelease == current.getBaselineVersion()) {
          settings.setWhatsNewShownFor(current.getBaselineVersion());
          return true;
        }
      }
    }

    return false;
  }

  private static void showSnapUpdateNotification(Project project, BuildNumber current) {
    if (ExternalUpdateManager.ACTUAL != ExternalUpdateManager.SNAP) return;

    PropertiesComponent properties = PropertiesComponent.getInstance();
    BuildNumber previous = BuildNumber.fromString(properties.getValue(PREVIOUS_BUILD_NUMBER_PROPERTY));
    properties.setValue(PREVIOUS_BUILD_NUMBER_PROPERTY, current.asString());
    if (previous == null || current.equals(previous)) return;

    String blogPost = null;
    Product product = loadProductData();
    if (product != null) {
      blogPost = product.getChannels().stream()
        .flatMap(channel -> channel.getBuilds().stream())
        .filter(build -> current.equals(build.getNumber()))
        .findFirst().map(BuildInfo::getBlogPost).orElse(null);
    }

    String title = IdeBundle.message("updates.notification.title", ApplicationNamesInfo.getInstance().getFullProductName());
    String message = IdeBundle.message("update.snap.message");
    //var notification = UpdateChecker.getNotificationGroupForIdeUpdateResults()
    //  .createNotification(title, message, NotificationType.INFORMATION)
    //  .setDisplayId("ide.updated.by.snap");
    //if (blogPost != null) {
    //  var url = StringUtil.escapeXmlEntities(blogPost);
    //  notification.addAction(NotificationAction.createSimpleExpiring(IdeBundle.message("update.snap.blog.post.action"), () -> BrowserUtil.browse(url)));
    //}
    //notification.notify(project);
  }

  private static @Nullable Product loadProductData() {
    try {
      return UpdateChecker.loadProductData(null);
    }
    catch (Exception ignored) {
      return null;
    }
  }

  private static void showUpdatedPluginsNotification(Project project) {
    ApplicationManager.getApplication().getMessageBus().connect().subscribe(AppLifecycleListener.TOPIC, new AppLifecycleListener() {
      @Override
      public void appWillBeClosed(boolean isRestart) {
        Collection<PluginId> plugins = InstalledPluginsState.getInstance().getUpdatedPlugins();
        if (plugins.isEmpty()) return;

        Set<String> idStrings = getUpdatedPlugins();
        for (PluginId plugin : plugins) {
          idStrings.add(plugin.getIdString());
        }
        try {
          Files.write(getUpdatedPluginsFile(), idStrings);
        }
        catch (IOException e) {
          LOG.warn(e);
        }
      }
    });

    List<HtmlChunk.Element> links = new ArrayList<>();
    for (String id : getUpdatedPlugins()) {
      PluginId pluginId = PluginId.findId(id);
      if (pluginId != null) {
        IdeaPluginDescriptor descriptor = PluginManagerCore.getPlugin(pluginId);
        if (descriptor != null) {
          links.add(HtmlChunk.link(id, descriptor.getName()));
        }
      }
    }
    if (links.isEmpty()) return;

    String title = IdeBundle.message("update.installed.notification.title");
    String text = new HtmlBuilder().appendWithSeparators(HtmlChunk.text(", "), links).wrapWith("html").toString();
    //noinspection deprecation
    //UpdateChecker.getNotificationGroupForPluginUpdateResults()
    //  .createNotification(title, text, NotificationType.INFORMATION)
    //  .setListener((__, e) -> showPluginConfigurable(e, project))  // benign leak - notifications are disposed of on project close
    //  .setDisplayId("plugins.updated.after.restart")
    //  .notify(project);
  }

  private static void showPluginConfigurable(HyperlinkEvent event, Project project) {
    String id = event.getDescription();
    if (id != null) {
      PluginId pluginId = PluginId.findId(id);
      if (pluginId != null) {
        PluginManagerConfigurable.showPluginConfigurable(project, List.of(pluginId));
      }
    }
  }

  private static Set<String> getUpdatedPlugins() {
    try {
      Path file = getUpdatedPluginsFile();
      if (Files.isRegularFile(file)) {
        List<String> list = Files.readAllLines(file);
        Files.delete(file);
        return new HashSet<>(list);
      }
    }
    catch (IOException e) {
      LOG.warn(e);
    }
    return new HashSet<>();
  }

  private static Path getUpdatedPluginsFile() {
    return Path.of(PathManager.getConfigPath(), ".updated_plugins_list");
  }

  private static void deleteOldApplicationDirectories() {
    if (ConfigImportHelper.isConfigImported()) {
      long scheduledAt = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(OLD_DIRECTORIES_SCAN_DELAY_DAYS);
      LOG.info("scheduling old directories scan after " + DateFormatUtil.formatDateTime(scheduledAt));
      PropertiesComponent.getInstance().setValue(OLD_DIRECTORIES_SCAN_SCHEDULED, Long.toString(scheduledAt));
      OldDirectoryCleaner.Stats.scheduled();
    }
    else {
      long scheduledAt = PropertiesComponent.getInstance().getLong(OLD_DIRECTORIES_SCAN_SCHEDULED, 0L), now;
      if (scheduledAt != 0 && (now = System.currentTimeMillis()) >= scheduledAt) {
        OldDirectoryCleaner.Stats.started((int)TimeUnit.MILLISECONDS.toDays(now - scheduledAt) + OLD_DIRECTORIES_SCAN_DELAY_DAYS);
        LOG.info("starting old directories scan");
        long expireAfter = now - TimeUnit.DAYS.toMillis(OLD_DIRECTORIES_SHELF_LIFE_DAYS);
        ProcessIOExecutorService.INSTANCE.execute(() -> new OldDirectoryCleaner(expireAfter).seekAndDestroy(null, null));
        PropertiesComponent.getInstance().unsetValue(OLD_DIRECTORIES_SCAN_SCHEDULED);
        LOG.info("old directories scan complete");
      }
    }
  }

  private static void cleanupObsoleteCustomRepositories() {
    UpdateSettings settings = UpdateSettings.getInstance();
    if (settings.isObsoleteCustomRepositoriesCleanNeeded()) {
      boolean cleaned = settings.getStoredPluginHosts().removeIf(host -> host.startsWith("https://secure.feed.toolbox.app/plugins"));
      if (cleaned) {
        LOG.info("Some obsolete TBE custom repositories have been removed");
      }
      settings.setObsoleteCustomRepositoriesCleaned(false);
    }
  }
}
