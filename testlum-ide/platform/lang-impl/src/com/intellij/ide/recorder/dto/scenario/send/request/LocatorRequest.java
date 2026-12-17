// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.send.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LocatorRequest {

  private String locatorFile;
  private String locatorId;
  private List<String> values;
  private String url;
  private boolean isDeleted;

  public LocatorRequest() {
  }

  public LocatorRequest(String locatorFile, String locatorId, List<String> values, String url, boolean deleted) {
    this.locatorFile = locatorFile;
    this.locatorId = locatorId;
    this.values = values;
    this.url = url;
    isDeleted = deleted;
  }

  public String getLocatorFile() {
    return locatorFile;
  }

  public void setLocatorFile(String locatorFile) {
    this.locatorFile = locatorFile;
  }

  public String getLocatorId() {
    return locatorId;
  }

  public void setLocatorId(String locatorId) {
    this.locatorId = locatorId;
  }

  public List<String> getValues() {
    return values;
  }

  public void setValues(List<String> values) {
    this.values = values;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) {
    this.url = url;
  }

  public boolean isDeleted() {
    return isDeleted;
  }

  public void setDeleted(boolean deleted) {
    isDeleted = deleted;
  }
}
