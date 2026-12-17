package com.intellij.ide.recorder.dto.web;

import java.util.List;

public record RecordedLocator(
  String fileName,
  String id,
  List<String> values,
  String url
) {
}
