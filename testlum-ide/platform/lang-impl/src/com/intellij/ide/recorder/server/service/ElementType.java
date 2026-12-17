package com.intellij.ide.recorder.server.service;

public enum ElementType {

  CLICK {
    @Override
    public boolean matches(final String content) {
      return content.startsWith("<click ") || content.equals("<click/>");
    }
  },
  WAIT_DECORATOR {
    @Override
    public boolean matches(final String content) {
      return content.startsWith("<wait ") || content.equals("<wait/>");
    }

    @Override
    public boolean isDecorator() { return true; }
  },
  IMAGE_DECORATOR {
    @Override
    public boolean matches(final String content) {
      return content.startsWith("<image ") && content.contains("<fullScreen");
    }

    @Override
    public boolean isDecorator() { return true; }
  },
  OTHER {
    @Override
    public boolean matches(final String content) { return false; }
  };

  public abstract boolean matches(String content);

  public boolean isDecorator() { return false; }

  public static ElementType classify(final String content) {
    for (ElementType type : values()) {
      if (type != OTHER && type.matches(content)) return type;
    }
    return OTHER;
  }

  public static int maxDecoratorCount() {
    int count = 0;
    for (ElementType type : values()) {
      if (type.isDecorator()) count++;
    }
    return count;
  }
}
