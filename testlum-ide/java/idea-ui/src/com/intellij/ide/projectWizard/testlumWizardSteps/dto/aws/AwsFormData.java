// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws;

import com.intellij.ide.projectWizard.testlumWizardSteps.dto.FormData;
import com.intellij.ide.projectWizard.testlumWizardSteps.stepGenerators.utils.WizardUiBundle;

import static com.intellij.ide.projectWizard.testlumWizardSteps.constant.GeneralWizardConstants.DEFAULT_ALIAS_VALUE;

public class AwsFormData extends FormData {

  private String alias = DEFAULT_ALIAS_VALUE;
  private boolean enabled = true;
  private boolean truncate;
  private AwsTool awsTool = AwsTool.LAMBDA;
  private String region = WizardUiBundle.message("generator.default.aws.region");
  private String endpoint = WizardUiBundle.message("generator.default.aws.endpoint");
  private String accessKeyId;
  private String secretAccessKey;

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public boolean isEnabled() {
    return enabled;
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public boolean isTruncate() {
    return truncate;
  }

  public void setTruncate(boolean truncate) {
    this.truncate = truncate;
  }

  public AwsTool getAwsTool() {
    return awsTool;
  }

  public void setAwsTool(AwsTool awsTool) {
    this.awsTool = awsTool;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public String getEndpoint() {
    return endpoint;
  }

  public void setEndpoint(String endpoint) {
    this.endpoint = endpoint;
  }

  public String getAccessKeyId() {
    return accessKeyId;
  }

  public void setAccessKeyId(String accessKeyId) {
    this.accessKeyId = accessKeyId;
  }

  public String getSecretAccessKey() {
    return secretAccessKey;
  }

  public void setSecretAccessKey(String secretAccessKey) {
    this.secretAccessKey = secretAccessKey;
  }
}
