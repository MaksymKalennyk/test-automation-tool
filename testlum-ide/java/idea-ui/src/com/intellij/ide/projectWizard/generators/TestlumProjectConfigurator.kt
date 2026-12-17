// Copyright 2000-2026 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.projectWizard.generators

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.ApiType
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingTool
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.exists
import kotlin.io.path.isRegularFile

object TestlumProjectConfigurator {

  fun patchProjectFiles(contentRootPath: String, collector: ConfigCollector) {
    val root = Paths.get(contentRootPath)
    if (!root.exists()) return

    val activeConfigs = collectActiveConfigurations(collector)
    val tagsToKeep = activeConfigs.keys
    patchGlobalConfigTags(root, tagsToKeep)
    val aliases = activeConfigs.filterValues { it.isNotEmpty() }
    if (aliases.isNotEmpty()) {
      patchScenarioAliases(root, aliases)
    }
  }

  private fun patchGlobalConfigTags(root: Path, keepTags: Set<String>) {
    val filePath = root.resolve("resources/global-config.xml")
    if (!filePath.exists()) return

    val lines = Files.readAllLines(filePath, StandardCharsets.UTF_8)
    val tagNameRegex = Regex("""<tag\s+.*name="([^"]+)".*/>""")
    val parentTagRegex = Regex("""(<runScenariosByTag\s+.*enabled=")([^"]+)(".*>)""")

    var keptTagsCount = 0
    val processedLines = mutableListOf<String>()

    for (line in lines) {
      val match = tagNameRegex.find(line)
      if (match != null) {
        val tagName = match.groupValues[1]
        if (tagName in keepTags) {
          processedLines.add(line)
          keptTagsCount++
        }
      } else {
        processedLines.add(line)
      }
    }

    val isEnabled = keptTagsCount > 0
    val finalLines = processedLines.map { line ->
      if (line.contains("runScenariosByTag")) {
        line.replace(parentTagRegex) {
          "${it.groupValues[1]}$isEnabled${it.groupValues[3]}"
        }
      } else {
        line
      }
    }
    Files.write(filePath, finalLines, StandardCharsets.UTF_8)
  }

  private fun patchScenarioAliases(root: Path, aliasMap: Map<String, String>) {
    val scenariosRoot = root.resolve("resources/scenarios")
    if (!scenariosRoot.exists()) return

    val aliasRegex = Regex("""(<([A-Za-z0-9_-]+)\b[^>]*\balias\s*=\s*")([^"]*)(")""")

    Files.walk(scenariosRoot).use { stream ->
      stream
        .filter { it.isRegularFile() && it.toString().endsWith(".xml") }
        .forEach { file ->
          val text = Files.readString(file, StandardCharsets.UTF_8)

          val updated = aliasRegex.replace(text) { m ->
            val tagName = m.groupValues[2]
            val newAlias = aliasMap[tagName] ?: return@replace m.value
            m.groupValues[1] + newAlias + m.groupValues[4]
          }

          if (updated != text) {
            Files.writeString(file, updated, StandardCharsets.UTF_8)
          }
        }
    }
  }


  private fun collectActiveConfigurations(c: ConfigCollector): Map<String, String> = buildMap {
    if (c.webCommonUiFormData != null || c.webUIConfigs.isNotEmpty()) put("web", "")
    if (c.mobileBrowserCommonUiFormData != null || c.mobileBrowserDeviceConfigs.isNotEmpty()) put("mobileBrowser", "")
    if (c.nativeCommonUiFormData != null || c.nativeDeviceConfigs.isNotEmpty()) put("native", "")

    c.aiConfigs.filter { it.isEnabled }.forEach { put("ai", it.alias) }

    c.apiConfigs.filter { it.isEnabled }.forEach {
      val tag = when (it.apiType) {
        ApiType.HTTP -> "http"
        ApiType.GRAPHQL -> "graphql"
        ApiType.WEBSOCKET -> "websocket"
        else -> null
      }
      if (tag != null) put(tag, it.alias)
    }

    c.dbConfigs.filter { it.isEnabled }.forEach {
      val tag = when (it.type) {
        DBType.POSTGRES -> "postgres"
        DBType.MYSQL -> "mysql"
        DBType.MONGODB -> "mongo"
        DBType.DYNAMODB -> "dynamo"
        DBType.CLICKHOUSE -> "clickhouse"
        DBType.ORACLE -> "oracle"
        DBType.REDIS -> "redis"
        DBType.ABSTRACT_DB -> "sqlDatabase"
        else -> null
      }
      if (tag != null) put(tag, it.alias)
    }

    c.messagingConfigs.filter { it.isEnabled }.forEach {
      val tag = when (it.messagingTool) {
        MessagingTool.SENDGRID -> "sendgrid"
        MessagingTool.SES -> "ses"
        MessagingTool.SMTP -> "smtp"
        MessagingTool.TWILIO -> "twilio"
        else -> null
      }
      if (tag != null) put(tag, it.alias)
    }

    c.queueConfigs.filter { it.isEnabled }.forEach {
      val tag = when (it.queueTool) {
        QueueTool.KAFKA -> "kafka"
        QueueTool.SQS -> "sqs"
        QueueTool.RABBITMQ -> "rabbit"
        else -> null
      }
      if (tag != null) put(tag, it.alias)
    }

    c.awsConfigs.filter { it.isEnabled }.forEach {
      val tag = when (it.awsTool) {
        AwsTool.LAMBDA -> "lambda"
        AwsTool.S3 -> "s3"
        else -> null
      }
      if (tag != null) put(tag, it.alias)
    }

    c.searchingConfigs.filter { it.isEnabled }.forEach {
      if (it.searchingTool == SearchingTool.ELASTICSEARCH) put("elasticsearch", it.alias)
    }
  }
}