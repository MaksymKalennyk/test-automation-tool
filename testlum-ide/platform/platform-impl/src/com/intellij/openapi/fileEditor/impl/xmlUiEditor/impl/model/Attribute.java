package com.intellij.openapi.fileEditor.impl.xmlUiEditor.impl.model;

import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Objects;

public class Attribute<T> implements Serializable, Comparable<Attribute<?>> {
  private static final long serialVersionUID = 6529685098267757690L;

  private String name;
  private boolean isRequired;
  private T valueType;
  private List<Annotation> annotations;

  public Attribute() {
  }

  public Attribute(String name, boolean isRequired, T valueType, List<Annotation> annotations) {
    this.name = name;
    this.isRequired = isRequired;
    this.valueType = valueType;
    this.annotations = annotations;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public boolean isRequired() {
    return isRequired;
  }

  public void setRequired(boolean required) {
    isRequired = required;
  }

  public T getValueType() {
    return valueType;
  }

  public void setValueType(T valueType) {
    this.valueType = valueType;
  }

  public void setAnnotations(List<Annotation> annotations) {
    this.annotations = annotations;
  }

  public List<Annotation> getAnnotations() {
    return annotations;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) {
      return true;
    }
    if (!(obj instanceof Attribute<?> attr)) {
      return false;
    }
    return attr.getName().equals(getName()) &&
           attr.isRequired() == isRequired() &&
           attr.getValueType().equals(getValueType());
  }

  @Override
  public int hashCode() {
    return Objects.hash(name, isRequired, valueType);
  }

  @Override
  public int compareTo(Attribute<?> other) {
    if ("comment".equals(this.name)) {
      return -1;
    }
    if ("comment".equals(other.name)) {
      return 1;
    }
    return this.name.compareTo(other.name);
  }
}
