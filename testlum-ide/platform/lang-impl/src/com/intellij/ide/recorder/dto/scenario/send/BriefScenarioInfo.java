// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.send;

public class BriefScenarioInfo {

  private String scenarioName;
  private String checkSum;
  private boolean isSent;

  public BriefScenarioInfo(String scenarioName, String checkSum, boolean isSent) {
    this.scenarioName = scenarioName;
    this.checkSum = checkSum;
    this.isSent = isSent;
  }

  public String getScenarioName() {
    return scenarioName;
  }

  public void setScenarioName(String scenarioName) {
    this.scenarioName = scenarioName;
  }

  public String getCheckSum() {
    return checkSum;
  }

  public void setCheckSum(String checkSum) {
    this.checkSum = checkSum;
  }

  public boolean isSent() {
    return isSent;
  }

  public void setSent(boolean sent) {
    isSent = sent;
  }
}
