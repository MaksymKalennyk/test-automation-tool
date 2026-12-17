// Copyright 2000-2022 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.ide.starters.local

import com.intellij.ide.projectWizard.testlumWizardSteps.ConfigCollector
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.api.ApiType
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.aws.AwsTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.db.DBType
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.messaging.MessagingTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.queue.QueueTool
import com.intellij.ide.projectWizard.testlumWizardSteps.dto.searching.SearchingTool
import java.net.URL
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import kotlin.collections.orEmpty

class StandardAssetsProvider {
  val gradleWrapperPropertiesLocation: String
    get() = "gradle/wrapper/gradle-wrapper.properties"

  val mavenWrapperPropertiesLocation: String
    get() = ".mvn/wrapper/maven-wrapper.properties"

  fun getGradlewAssets(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = "gradle/wrapper/gradle-wrapper.jar",
        resource = javaClass.getResource("/assets/gradlew/gradle-wrapper.jar.bin")!!
      ),
      GeneratorResourceFile(
        permissions = setOf(PosixFilePermission.OWNER_EXECUTE, PosixFilePermission.GROUP_EXECUTE, PosixFilePermission.OTHERS_EXECUTE),
        relativePath = "gradlew",
        resource = javaClass.getResource("/assets/gradlew/gradlew.bin")!!
      ),
      GeneratorResourceFile(
        relativePath = "gradlew.bat",
        resource = javaClass.getResource("/assets/gradlew/gradlew.bat.bin")!!
      )
    )
  }

  fun getGradleIgnoreAssets(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = ".gitignore",
        resource = javaClass.getResource("/assets/ignore/gradle.gitignore.txt")!!
      )
    )
  }

  fun getTestlumStructure(pathToCiConfigFileResource: String?): List<GeneratorAsset> {
    return getSchemas() + getCIConfigFile(pathToCiConfigFileResource) + getGitIgnoreFile()
  }

  fun getDefaultStructure(): List<GeneratorAsset> {
    return getResourceFolders()
  }

  private fun getResourceFolders(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = "resources/config/env_0/integration.xml",
        resource = javaClass.getResource("/assets/default_structure/env_0/integration.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/config/env_0/ui.xml",
        resource = javaClass.getResource("/assets/default_structure/env_0/ui.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/global-config.xml",
        resource = javaClass.getResource("/assets/default_structure/global-config.xml")!!
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/scenarios"
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/locators/component"
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/locators/pages"
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/data/variations"
      ),
    )
  }

  private fun getSchemas(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = "schema/ai.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ai.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/ai-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ai-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/api-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/api-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/assert.xsd",
        resource = javaClass.getResource("/assets/schema-professional/assert.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/browserstack-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/browserstack-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/clickhouse.xsd",
        resource = javaClass.getResource("/assets/schema-professional/clickhouse.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/clickhouse-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/clickhouse-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/component.xsd",
        resource = javaClass.getResource("/assets/schema-professional/component.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/condition.xsd",
        resource = javaClass.getResource("/assets/schema-professional/condition.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/dynamo.xsd",
        resource = javaClass.getResource("/assets/schema-professional/dynamo.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/dynamo-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/dynamo-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/elasticsearch.xsd",
        resource = javaClass.getResource("/assets/schema-professional/elasticsearch.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/elasticsearch-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/elasticsearch-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/extent-reports-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/extent-reports-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/global-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/global-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/graphql.xsd",
        resource = javaClass.getResource("/assets/schema-professional/graphql.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/graphql-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/graphql-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/http.xsd",
        resource = javaClass.getResource("/assets/schema-professional/http.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/integration-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/integration-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/kafka.xsd",
        resource = javaClass.getResource("/assets/schema-professional/kafka.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/kafka-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/kafka-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/lambda.xsd",
        resource = javaClass.getResource("/assets/schema-professional/lambda.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/lambda-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/lambda-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/locators.xsd",
        resource = javaClass.getResource("/assets/schema-professional/locators.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/logout.xsd",
        resource = javaClass.getResource("/assets/schema-professional/logout.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/migrate.xsd",
        resource = javaClass.getResource("/assets/schema-professional/migrate.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mobilebrowser.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mobilebrowser.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mobilebrowser-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mobilebrowser-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mongo.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mongo.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mongo-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mongo-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mysql.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mysql.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/mysql-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/mysql-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/native.xsd",
        resource = javaClass.getResource("/assets/schema-professional/native.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/native-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/native-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/oracle.xsd",
        resource = javaClass.getResource("/assets/schema-professional/oracle.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/oracle-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/oracle-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/overview.xsd",
        resource = javaClass.getResource("/assets/schema-professional/overview.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/pages.xsd",
        resource = javaClass.getResource("/assets/schema-professional/pages.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/postgres.xsd",
        resource = javaClass.getResource("/assets/schema-professional/postgres.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/postgres-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/postgres-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/rabbit.xsd",
        resource = javaClass.getResource("/assets/schema-professional/rabbit.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/rabbitmq-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/rabbitmq-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/redis.xsd",
        resource = javaClass.getResource("/assets/schema-professional/redis.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/redis-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/redis-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/report.xsd",
        resource = javaClass.getResource("/assets/schema-professional/report.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/s3.xsd",
        resource = javaClass.getResource("/assets/schema-professional/s3.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/s3-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/s3-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/scenario.xsd",
        resource = javaClass.getResource("/assets/schema-professional/scenario.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sendgrid.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sendgrid.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sendgrid-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sendgrid-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/ses.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ses.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/ses-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ses-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/settings.xsd",
        resource = javaClass.getResource("/assets/schema-professional/settings.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/shared.xsd",
        resource = javaClass.getResource("/assets/schema-professional/shared.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/shared-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/shared-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/shared-restrictions.xsd",
        resource = javaClass.getResource("/assets/schema-professional/shared-restrictions.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/shell.xsd",
        resource = javaClass.getResource("/assets/schema-professional/shell.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/smtp.xsd",
        resource = javaClass.getResource("/assets/schema-professional/smtp.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/smtp-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/smtp-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sqs.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sqs.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sqs-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sqs-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/twilio.xsd",
        resource = javaClass.getResource("/assets/schema-professional/twilio.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/twilio-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/twilio-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/ui-commands.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ui-commands.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/ui-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/ui-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/var.xsd",
        resource = javaClass.getResource("/assets/schema-professional/var.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/wait.xsd",
        resource = javaClass.getResource("/assets/schema-professional/wait.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/web.xsd",
        resource = javaClass.getResource("/assets/schema-professional/web.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/web-config.xsd",
        resource = javaClass.getResource("/assets/schema-professional/web-config.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/websocket.xsd",
        resource = javaClass.getResource("/assets/schema-professional/websocket.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/websocket-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/websocket-integration.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sqlDatabase.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sqlDatabase.xsd")!!
      ),
      GeneratorResourceFile(
        relativePath = "schema/sqlDatabase-integration.xsd",
        resource = javaClass.getResource("/assets/schema-professional/sqlDatabase-integration.xsd")!!
      )
    )
  }
  
  private fun getCIConfigFile(pathToCiConfigFileResource: String?): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = pathToCiConfigFileResource!!.substringAfter("/assets/"),
        resource = javaClass.getResource(pathToCiConfigFileResource)!!
      ),
    )
  }

  private fun getGitIgnoreFile(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = ".gitignore",
        resource = javaClass.getResource("/assets/testlum.gitignore.txt")!!
      ),
    )
  }

  fun getSampleResources(collector: ConfigCollector, projectName: String): List<GeneratorAsset> {
    val selected = selectedScenarioKinds(collector)
    val map = scenarioAssets()

    val scenarios = selected
      .flatMap { kind -> map[kind].orEmpty() }
      .distinctBy { asset ->
        when (asset) {
          is GeneratorResourceFile -> asset.relativePath
          is GeneratorEmptyDirectory -> asset.relativePath
          else -> asset.toString()
        }
      }

    return getSampleStructure(projectName) +
           getSampleLocators() +
           listOf(GeneratorEmptyDirectory(relativePath = "resources/scenarios")) +
           scenarios
  }


  private fun getSampleStructure(projectName: String): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = "resources/config/env_0/integration.xml",
        resource = javaClass.getResource("/assets/sample_structure/env_0/integration.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/config/env_0/ui.xml",
        resource = javaClass.getResource("/assets/sample_structure/env_0/ui.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/global-config.xml",
        resource = globalConfigWithUpdatedProjectName(projectName)
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/data"
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/data/variations"
      ),
    )
  }

  private fun selectedScenarioKinds(c: ConfigCollector): Set<ScenarioKind> = buildSet {
    if (c.webCommonUiFormData != null || c.webUIConfigs.isNotEmpty()) {
      add(ScenarioKind.WEB)
    }
    if (c.mobileBrowserCommonUiFormData != null || c.mobileBrowserDeviceConfigs.isNotEmpty()) {
      add(ScenarioKind.MOBILE_BROWSER)
    }
    if (c.nativeCommonUiFormData != null || c.nativeDeviceConfigs.isNotEmpty()) {
      add(ScenarioKind.NATIVE)
    }
    c.apiConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { api ->
        when (api.apiType) {
          ApiType.HTTP -> add(ScenarioKind.HTTP)
          ApiType.GRAPHQL -> add(ScenarioKind.GRAPHQL)
          ApiType.WEBSOCKET -> add(ScenarioKind.WEBSOCKET)
        }
      }
    c.dbConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { db ->
        when (db.type) {
          DBType.POSTGRES -> add(ScenarioKind.POSTGRES)
          DBType.MYSQL -> add(ScenarioKind.MYSQL)
          DBType.ORACLE -> add(ScenarioKind.ORACLE)
          DBType.DYNAMODB -> add(ScenarioKind.DYNAMO)
          DBType.MONGODB -> add(ScenarioKind.MONGO)
          DBType.REDIS -> add(ScenarioKind.REDIS)
          DBType.CLICKHOUSE -> add(ScenarioKind.CLICKHOUSE)
          DBType.ABSTRACT_DB -> add(ScenarioKind.SQL_DATABASE)
        }
      }
    c.messagingConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { m ->
        when (m.messagingTool) {
          MessagingTool.SENDGRID -> add(ScenarioKind.SENDGRID)
          MessagingTool.SES -> add(ScenarioKind.SES)
          MessagingTool.SMTP -> add(ScenarioKind.SMTP)
          MessagingTool.TWILIO -> add(ScenarioKind.TWILIO)
        }
      }
    c.queueConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { q ->
        when (q.queueTool) {
          QueueTool.KAFKA -> add(ScenarioKind.KAFKA)
          QueueTool.RABBITMQ -> add(ScenarioKind.RABBIT)
          QueueTool.SQS -> add(ScenarioKind.SQS)
        }
      }
    c.awsConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { a ->
        when (a.awsTool) {
          AwsTool.LAMBDA -> add(ScenarioKind.LAMBDA)
          AwsTool.S3 -> add(ScenarioKind.S3)
        }
      }
    c.searchingConfigs
      .asSequence()
      .filter { it.isEnabled }
      .forEach { s ->
        when (s.searchingTool) {
          SearchingTool.ELASTICSEARCH -> add(ScenarioKind.ELASTIC)
        }
      }
    if (c.aiConfigs.isNotEmpty()) add(ScenarioKind.AI)
  }

  private fun getSampleLocators(): List<GeneratorAsset> {
    return listOf(
      GeneratorEmptyDirectory(
        relativePath = "resources/locators/component"
      ),
      GeneratorEmptyDirectory(
        relativePath = "resources/locators/pages"
      ),
    )
  }


  private fun scenarioAssets(): Map<ScenarioKind, List<GeneratorAsset>> = mapOf(
    ScenarioKind.POSTGRES to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/postgres/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/postgres/expected_1.json")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/postgres/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/postgres/scenario.xml")!!
      ),
    ),
    ScenarioKind.MYSQL to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/mysql/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/mysql/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/mysql/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/mysql/expected_1.json")!!
      ),
    ),
    ScenarioKind.MONGO to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/mongo/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/mongo/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/mongo/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/mongo/expected_1.json")!!
      ),
    ),
    ScenarioKind.CLICKHOUSE to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/clickhouse/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/clickhouse/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/clickhouse/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/clickhouse/expected_1.json")!!
      ),
    ),
    ScenarioKind.DYNAMO to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/dynamo/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/dynamo/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/dynamo/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/dynamo/expected_1.json")!!
      ),
    ),
    ScenarioKind.ORACLE to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/oracle/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/oracle/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/oracle/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/oracle/expected_1.json")!!
      ),
    ),
    ScenarioKind.REDIS to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/redis/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/redis/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/redis/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/redis/expected_1.json")!!
      ),
    ),
    ScenarioKind.SQL_DATABASE to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sqlDatabase/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/sqlDatabase/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sqlDatabase/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/sqlDatabase/expected_1.json")!!
      ),
    ),
    ScenarioKind.WEB to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/web/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/web/scenario.xml")!!
      ),
    ),
    ScenarioKind.MOBILE_BROWSER to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/mobileBrowser/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/mobileBrowser/scenario.xml")!!
      ),
    ),
    ScenarioKind.NATIVE to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/native/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/native/scenario.xml")!!
      ),
    ),
    ScenarioKind.HTTP to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/http/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/http/scenario.xml")!!
      ),
    ),
    ScenarioKind.GRAPHQL to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/graphql/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/graphql/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/graphql/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/graphql/expected_1.json")!!
      ),
    ),
    ScenarioKind.WEBSOCKET to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/websocket/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/websocket/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/websocket/body_2.json",
        resource = javaClass.getResource("/assets/scenarios/websocket/body_2.json")!!
      ),
    ),
    ScenarioKind.SENDGRID to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sendgrid/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/sendgrid/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sendgrid/expected_1.json",
        resource = javaClass.getResource("/assets/scenarios/sendgrid/expected_1.json")!!
      ),
    ),
    ScenarioKind.SES to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/ses/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/ses/scenario.xml")!!
      ),
    ),
    ScenarioKind.SMTP to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/smtp/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/smtp/scenario.xml")!!
      ),
    ),
    ScenarioKind.TWILIO to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/twilio/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/twilio/scenario.xml")!!
      ),
    ),
    ScenarioKind.KAFKA to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/kafka/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/kafka/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/kafka/body_2.json",
        resource = javaClass.getResource("/assets/scenarios/kafka/body_2.json")!!
      ),
    ),
    ScenarioKind.RABBIT to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/rabbit/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/rabbit/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/rabbit/body_2.json",
        resource = javaClass.getResource("/assets/scenarios/rabbit/body_2.json")!!
      ),
    ),
    ScenarioKind.SQS to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sqs/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/sqs/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/sqs/body_2.json",
        resource = javaClass.getResource("/assets/scenarios/sqs/body_2.json")!!
      ),
    ),
    ScenarioKind.LAMBDA to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/lambda/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/lambda/scenario.xml")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/lambda/body_1.json",
        resource = javaClass.getResource("/assets/scenarios/lambda/body_1.json")!!
      ),
      GeneratorResourceFile(
        relativePath = "resources/scenarios/lambda/expected_2.json",
        resource = javaClass.getResource("/assets/scenarios/lambda/expected_2.json")!!
      ),
    ),
    ScenarioKind.S3 to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/s3/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/s3/scenario.xml")!!
      ),
    ),
    ScenarioKind.ELASTIC to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/elasticsearch/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/elasticsearch/scenario.xml")!!
      ),
    ),
    ScenarioKind.AI to listOf(
      GeneratorResourceFile(
        relativePath = "resources/scenarios/ai/scenario.xml",
        resource = javaClass.getResource("/assets/scenarios/ai/scenario.xml")!!
      ),
    ),
  )

  fun getMvnwAssets(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = ".mvn/wrapper/maven-wrapper.jar",
        resource = javaClass.getResource("/assets/mvnw/maven-wrapper.jar.bin")!!
      ),
      GeneratorResourceFile(
        permissions = setOf(PosixFilePermission.OWNER_EXECUTE, PosixFilePermission.GROUP_EXECUTE, PosixFilePermission.OTHERS_EXECUTE),
        relativePath = "mvnw",
        resource = javaClass.getResource("/assets/mvnw/mvnw.bin")!!
      ),
      GeneratorResourceFile(
        relativePath = "mvnw.cmd",
        resource = javaClass.getResource("/assets/mvnw/mvnw.cmd.bin")!!
      )
    )
  }

  fun getMavenIgnoreAssets(): List<GeneratorAsset> {
    return listOf(
      GeneratorResourceFile(
        relativePath = ".gitignore",
        resource = javaClass.getResource("/assets/ignore/maven.gitignore.txt")!!
      )
    )
  }

  private fun globalConfigWithUpdatedProjectName(projectName: String): URL {
    val originalResource = javaClass.getResource("/assets/sample_structure/global-config.xml")!!

    val updatedXml = originalResource
      .readText(StandardCharsets.UTF_8)
      .replace(
        Regex("""<extentReports\s+projectName="[^"]*""""),
        """<extentReports projectName="$projectName""""
      )

    val tempFile = Files.createTempFile("global-config", ".xml")
    Files.write(tempFile, updatedXml.toByteArray(StandardCharsets.UTF_8))

    return tempFile.toUri().toURL()
  }

  private enum class ScenarioKind {
    WEB,
    MOBILE_BROWSER,
    NATIVE,
    POSTGRES,
    MYSQL,
    MONGO,
    CLICKHOUSE,
    DYNAMO,
    ORACLE,
    REDIS,
    SQL_DATABASE,
    HTTP,
    GRAPHQL,
    WEBSOCKET,
    SENDGRID,
    SES,
    SMTP,
    TWILIO,
    KAFKA,
    RABBIT,
    SQS,
    LAMBDA,
    S3,
    ELASTIC,
    AI,
  }
}