package com.intellij.ide.recorder.dto.web;

public record WebConfig(
  String projectBasePath,
  String scenarioPath,
  String baseUrl
) {

}
