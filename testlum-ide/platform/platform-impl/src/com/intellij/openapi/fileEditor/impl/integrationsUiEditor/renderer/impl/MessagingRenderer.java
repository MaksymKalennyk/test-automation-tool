// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.impl;

import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.AbstractIntegrationRenderer;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.factory.RendererContext;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.AbstractUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging.SendGridUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging.SesUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging.SmtpUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.strategy.impl.messaging.TwilioUiBuildStrategy;
import com.intellij.openapi.fileEditor.impl.integrationsUiEditor.renderer.tag.impl.MessagingTag;

import java.util.Map;

public class MessagingRenderer extends AbstractIntegrationRenderer<MessagingTag> {

  private final Map<MessagingTag, AbstractUiBuildStrategy> UI_BUILD_STRATEGIES = Map.of(
    MessagingTag.SENDGRID, new SendGridUiBuildStrategy(tagModifier, validator),
    MessagingTag.SES, new SesUiBuildStrategy(tagModifier, validator),
    MessagingTag.SMTP, new SmtpUiBuildStrategy(tagModifier, validator),
    MessagingTag.TWILIO, new TwilioUiBuildStrategy(tagModifier, validator)
  );

  public MessagingRenderer(final RendererContext<MessagingTag> rendererContext) {
    super(rendererContext);
  }

  @Override
  protected Map<MessagingTag, AbstractUiBuildStrategy> getUiBuildStrategies() {
    return UI_BUILD_STRATEGIES;
  }
}
