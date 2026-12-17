// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.shared.logger;

import com.intellij.ide.authentication.util.BuildOptionsDelegate;
import com.intellij.ide.authentication.util.Environment;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.diagnostic.Logger;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A logging utility class for logging a given class.
 * It wraps around an inner logger and allows creation of log events with levels of severity
 * (DEBUG, INFO, WARN, ERROR), supporting key-value context and optional exceptions.
 * <p>
 * To enable logging for local development, set VM option -Dtestlum.log.console=true
 */
public final class TestlumLogger {

  private static final String PREFIX = "[Testlum]";
  private final Logger innerLogger;
  private final String loggedClass;

  private TestlumLogger(final Class<?> ownerClass) {
    this.innerLogger = Logger.getInstance(ownerClass);
    this.loggedClass = ownerClass.getSimpleName();
  }

  public static TestlumLogger of(final Class<?> ownerClass) {
    return new TestlumLogger(ownerClass);
  }

  public Event debug() {
    return new Event(Level.DEBUG);
  }

  public Event info() {
    return new Event(Level.INFO);
  }

  public Event warn() {
    return new Event(Level.WARN);
  }

  public Event error() {
    return new Event(Level.ERROR);
  }

  private enum Level {
    DEBUG,
    INFO,
    WARN,
    ERROR
  }

  public final class Event {
    private final Level level;
    private final Map<String, Object> context = new LinkedHashMap<>();
    private Throwable cause;

    private Event(final Level level) {
      this.level = level;
    }

    public Event with(final String key, final Object value) {
      context.put(key, value);
      return this;
    }

    public Event cause(final Throwable t) {
      this.cause = t;
      return this;
    }

    public void log(final String message) {
      if (level == Level.DEBUG && !isDevProfile()) {
        return;
      }
      logMessage(message);
    }

    private boolean isDevProfile() {
      BuildOptionsDelegate buildOptionsProvider = ApplicationManager.getApplication().getService(BuildOptionsDelegate.class);
      if (buildOptionsProvider == null) {
        return false;
      }
      return buildOptionsProvider.getProfile() == Environment.DEV;
    }

    private boolean shouldEchoToConsole() {
      return isDevProfile() && Boolean.getBoolean("testlum.log.console");
    }

    private void logMessage(final String message) {
      final String line = formatLog(message);
      if (shouldEchoToConsole()) {
        echoToConsole(line);
        return;
      }
      switch (level) {
        case DEBUG, INFO -> innerLogger.info(line, cause);
        case WARN  -> innerLogger.warn(line, cause);
        case ERROR -> innerLogger.error(line, cause);
      }
    }

    private void echoToConsole(String line) {
      switch (level) {
        case DEBUG, INFO -> System.out.println(line);
        case WARN, ERROR  -> System.err.println(line);
      }
      if (cause != null) {
        cause.printStackTrace(System.out);
      }
    }

    private String formatLog(final String message) {
      final StringBuilder sb = new StringBuilder(PREFIX)
        .append('[').append(loggedClass).append("] ")
        .append(message);
      if (!context.isEmpty()) {
        sb.append(" |");
        context.forEach((k, v) -> sb.append(' ').append(k).append('=').append(v));
      }
      return sb.toString();
    }
  }
}