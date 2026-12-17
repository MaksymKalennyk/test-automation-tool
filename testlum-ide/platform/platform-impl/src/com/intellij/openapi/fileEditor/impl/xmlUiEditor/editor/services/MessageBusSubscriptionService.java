// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.services;

import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.EnvChangedListener;
import com.intellij.openapi.fileEditor.impl.globalConfigEditor.editor.event.MultipartFileChangedListener;
import com.intellij.openapi.fileEditor.impl.shared.event.PendingScenarioFileChangesFlushListener;
import com.intellij.openapi.fileEditor.impl.shared.logger.TestlumLogger;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.editor.XmlPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.field.injectedValues.VariableValidationUtil;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ScenarioXmlValidator;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.validation.scenario.ValidationResultsListener;
import com.intellij.openapi.fileEditor.impl.xmlUiEditor.listeners.startup.ActiveProjectHolder;
import com.intellij.openapi.grid.editor.event.CsvColumnRenamedListener;
import com.intellij.util.messages.MessageBusConnection;

import javax.swing.SwingUtilities;
import java.util.List;

public final class MessageBusSubscriptionService {

  public enum MessageBusEvents {
    MULTIPART_FILE_CHANGED,
    ENV_CHANGED
  }

  private final TestlumLogger LOG = TestlumLogger.of(MessageBusSubscriptionService.class);
  private final MessageBusConnection busConnection;

  public MessageBusSubscriptionService(FileEditor fileEditor) {
    this.busConnection = ActiveProjectHolder.getActiveProject().getMessageBus().connect(fileEditor);
  }

  public void subscribeOnCustomMessageBusEvents(final Runnable postIndexingUiUpdate,
                                                final List<MessageBusEvents> events) {
    for (MessageBusEvents event : events) {
      switch (event) {
        case MULTIPART_FILE_CHANGED -> subscribeOnMultipartFileChanged(postIndexingUiUpdate);
        case ENV_CHANGED -> subscribeOnEnvironmentChanged(postIndexingUiUpdate);
      }
    }
  }

  /**
   * Subscribes to the {@link PendingScenarioFileChangesFlushListener#TOPIC} event on the message bus.
   * When the event is triggered, it writes the current state of the XML DOM document.
   *
   * @param fileEditor the {@link XmlPreviewFileEditor} instance to update when the flush event occurs
   */
  public void subscribeOnXmlUiEditorFlush(final XmlPreviewFileEditor fileEditor) {
    busConnection.subscribe(PendingScenarioFileChangesFlushListener.TOPIC, () -> {
      fileEditor.writeDOMDocument();
      LOG.debug().log("XmlPreviewFileEditor flush on PendingScenarioFileChangesFlushListener");
    });
  }

  private void subscribeOnMultipartFileChanged(final Runnable onChange) {
    busConnection.subscribe(MultipartFileChangedListener.TOPIC, () -> {
      onChange.run();
      LOG.debug().log("Event MultipartFileChangedListener run");
    });
  }

  private void subscribeOnEnvironmentChanged(final Runnable onChange) {
    busConnection.subscribe(EnvChangedListener.TOPIC, () -> {
      onChange.run();
      LOG.debug().log("Event EnvChangedListener run");
    });
  }

  public void subscribeOnScenarioXmlValidationCompleted(final XmlPreviewFileEditor editor) {
    busConnection.subscribe(ValidationResultsListener.TOPIC, validatedDoc -> {
      LOG.debug().log("Event ValidationResultsListener run");
      if (validatedDoc == editor.getDOMDocument()) {
        SwingUtilities.invokeLater(() -> {
          editor.getXmlTree().revalidate();
          editor.getXmlTree().repaint();
        });
      } else {
        LOG.debug().log("Event ValidationResultsListener run, but validatedDoc is not equal to editor.getDOMDocument()");
      }
    });
  }

  public void subscribeOnCsvColumnRenamed(final XmlPreviewFileEditor editor) {
    busConnection.subscribe(CsvColumnRenamedListener.TOPIC, virtualFile -> {
      LOG.debug().log("Event CsvColumnRenamedListener run");
      if (VariableValidationUtil.shouldRevalidateInjectedValuesOnColumnRename(editor, virtualFile)) {
        ScenarioXmlValidator.getInstance().validate(editor.getDOMDocument(), editor);
      } else {
        LOG.debug().log("Event CsvColumnRenamedListener run, but virtualFile is not equal to editor.getXmlFile()");
      }
    });
  }

  public MessageBusConnection getBusConnection() {
    return busConnection;
  }
}
