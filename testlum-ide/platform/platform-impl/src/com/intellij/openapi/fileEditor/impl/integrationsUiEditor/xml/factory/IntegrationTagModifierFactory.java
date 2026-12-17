// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.factory;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.editor.IntegrationsPreviewFileEditor;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.UiTagSelectable;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.*;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.AbstractIntegrationTagModifier;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.xml.modifier.impl.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;

public class IntegrationTagModifierFactory {

  private static Map<Class<?>, BiFunction<UiTagSelectable, IntegrationsPreviewFileEditor, AbstractIntegrationTagModifier<?>>>
    XML_MODIFIER_FACTORIES = new HashMap<>();

  static {
    registerModifier(DatabaseTag.class, DatabaseTagIntegrationTagModifier::new);
    registerModifier(ApiTag.class, ApiIntegrationTagModifier::new);
    registerModifier(AiTag.class, AiIntegrationTagModifier::new);
    registerModifier(QueueTag.class, QueueIntegrationTagModifier::new);
    registerModifier(MessagingTag.class, MessagingIntegrationTagModifier::new);
    registerModifier(AwsTag.class, AwsIntegrationTagModifier::new);
    registerModifier(SearchingTag.class, SearchingIntegrationTagModifier::new);
  }

  public static Optional<AbstractIntegrationTagModifier<?>> getModifier(Class<?> tagClas, UiTagSelectable tag, IntegrationsPreviewFileEditor editor) {
    var factory = XML_MODIFIER_FACTORIES.get(tagClas);
    if (factory != null) {
      return Optional.of(factory.apply(tag, editor));
    }
    System.err.println("Cannot find proper renderer");
    return Optional.empty();
  }

  private static <T extends Enum<T> & UiTagSelectable> void registerModifier(Class<T> key,
                                                                             BiFunction<T, IntegrationsPreviewFileEditor, AbstractIntegrationTagModifier<T>> factory) {
    XML_MODIFIER_FACTORIES.put(key, (tag, editor) -> factory.apply(key.cast(tag), editor));
  }

}
