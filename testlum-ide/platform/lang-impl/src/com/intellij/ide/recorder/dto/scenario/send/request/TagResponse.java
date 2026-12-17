// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.recorder.dto.scenario.send.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TagResponse {

  private Long id;
  private String command;
  private String index;
  private String parentIndex;
  private String comment;
  private String value;
  private List<TagResponse> tags;
  private List<AttributeResponse> attributes;
  private LocatorRequest locator;

  public TagResponse() {
  }

  public TagResponse(Long id,
                     String command,
                     String index,
                     String parentIndex,
                     String comment,
                     String value,
                     List<TagResponse> tags,
                     List<AttributeResponse> attributes,
                     LocatorRequest locator) {
    this.id = id;
    this.command = command;
    this.index = index;
    this.parentIndex = parentIndex;
    this.comment = comment;
    this.value = value;
    this.tags = tags;
    this.attributes = attributes;
    this.locator = locator;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getCommand() {
    return command;
  }

  public void setCommand(String command) {
    this.command = command;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public String getValue() {
    return value;
  }

  public void setValue(String value) {
    this.value = value;
  }

  public List<TagResponse> getTags() {
    return tags;
  }

  public void setTags(List<TagResponse> tags) {
    this.tags = tags;
  }

  public List<AttributeResponse> getAttributes() {
    return attributes;
  }

  public void setAttributes(List<AttributeResponse> attributes) {
    this.attributes = attributes;
  }

  public LocatorRequest getLocator() {
    return locator;
  }

  public void setLocator(LocatorRequest locator) {
    this.locator = locator;
  }

  public String getIndex() {
    return index;
  }

  public void setIndex(String index) {
    this.index = index;
  }

  public String getParentIndex() {
    return parentIndex;
  }

  public void setParentIndex(String parentIndex) {
    this.parentIndex = parentIndex;
  }
}
