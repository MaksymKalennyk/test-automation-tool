package com.intellij.ide.recorder.server.service;

public record ElementRange(int start, int end) {

  public String contentOf(final String source) {
    return source.substring(start, end).trim();
  }
}
