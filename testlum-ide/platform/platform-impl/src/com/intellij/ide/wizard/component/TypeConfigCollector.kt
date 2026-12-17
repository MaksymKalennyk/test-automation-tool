// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.wizard.component

enum class TypeConfigCollector (val checkboxLabel: String) {
  WEB("Web"),
  API("API"),
  DATABASE("Database"),
  AI("AI"),
  MOBILE("Mobile browser"),
  NATIVE("Native"),
  MESSAGING("Messaging"),
  QUEUE("Queue"),
  AWS("AWS"),
  SEARCHING("Searching");

  var isSelected: Boolean = false

  companion object {
    fun fromLabel(label: String): TypeConfigCollector? {
      return enumValues<TypeConfigCollector>().find { it.checkboxLabel == label }
    }
  }
}