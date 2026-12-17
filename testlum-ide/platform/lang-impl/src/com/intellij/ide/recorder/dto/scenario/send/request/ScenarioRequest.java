// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.send.request;

import java.util.List;

public class ScenarioRequest {
  private Long id;
  private String name;
  private String description;
  private String jira;
  private String developer;
  private String link;
  private String filePath;
  private String locatorPath;
  private String scenarioTags;
  private String variations;
  private Boolean active;
  private Boolean onlyThis;
  private List<TagResponse> tags;
  private String sender;
  private String timestamp;
  private String url;

  public ScenarioRequest() {
  }

  public ScenarioRequest(Long id,
                         String name,
                         String description,
                         String jira,
                         String developer,
                         String link,
                         String filePath,
                         String scenarioTags,
                         String variations,
                         Boolean active,
                         Boolean onlyThis,
                         List<TagResponse> tags,
                         String sender,
                         String timestamp) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.jira = jira;
    this.developer = developer;
    this.link = link;
    this.filePath = filePath;
    this.scenarioTags = scenarioTags;
    this.variations = variations;
    this.active = active;
    this.onlyThis = onlyThis;
    this.tags = tags;
    this.sender = sender;
    this.timestamp = timestamp;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }

  public String getLocatorPath() {
    return locatorPath;
  }

  public void setLocatorPath(String locatorPath) {
    this.locatorPath = locatorPath;
  }

  public String getScenarioTags() {
    return scenarioTags;
  }

  public void setScenarioTags(String scenarioTags) {
    this.scenarioTags = scenarioTags;
  }

  public Boolean getActive() {
    return active;
  }

  public void setActive(Boolean active) {
    this.active = active;
  }

  public Boolean getOnlyThis() {
    return onlyThis;
  }

  public void setOnlyThis(Boolean onlyThis) {
    this.onlyThis = onlyThis;
  }

  public List<TagResponse> getTags() {
    return tags;
  }

  public void setTags(List<TagResponse> tags) {
    this.tags = tags;
  }

  public String getSender() {
    return sender;
  }

  public void setSender(String sender) {
    this.sender = sender;
  }

  public String getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(String timestamp) {
    this.timestamp = timestamp;
  }

  public String getJira() {
    return jira;
  }

  public void setJira(String jira) {
    this.jira = jira;
  }

  public String getDeveloper() {
    return developer;
  }

  public void setDeveloper(String developer) {
    this.developer = developer;
  }

  public String getLink() {
    return link;
  }

  public void setLink(String link) {
    this.link = link;
  }

  public String getVariations() {
    return variations;
  }

  public void setVariations(String variations) {
    this.variations = variations;
  }

  public String getUrl() {
    return url;
  }

  public void setUrl(String url) { this.url = url; }
}
