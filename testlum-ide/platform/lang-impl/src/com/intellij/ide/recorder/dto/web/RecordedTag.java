package com.intellij.ide.recorder.dto.web;

import java.util.List;

public record RecordedTag(
  String tagName,
  String comment,
  String value,
  List<RecordedAttribute> attributes,
  List<RecordedTag> subTags,
  List<RecordedLocator> locators
) {
}
