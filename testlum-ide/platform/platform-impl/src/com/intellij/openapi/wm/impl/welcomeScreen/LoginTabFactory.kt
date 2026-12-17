// Copyright 2000-2024 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen

import com.fasterxml.jackson.databind.ObjectMapper
import com.intellij.ide.IdeBundle
import com.intellij.ide.actions.QuickChangeLookAndFeel
import com.intellij.ide.ui.LafManager
import com.intellij.ide.ui.LafManagerListener
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.observable.properties.GraphProperty
import com.intellij.openapi.observable.properties.PropertyGraph
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.WelcomeTabFactory
import com.intellij.openapi.wm.impl.welcomeScreen.TabbedWelcomeScreen.DefaultWelcomeScreenTab
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionDetailsResponse
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.dto.SubscriptionType
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.data.DataUtil
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.util.encryption.EncryptionUtils
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.validator.SubscriptionValidator
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.panels.Wrapper
import com.intellij.ui.dsl.builder.*
import com.intellij.ui.scale.JBUIScale
import com.intellij.util.ui.JBUI
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jetbrains.annotations.Nls
import java.awt.Dimension
import java.awt.Font
import java.io.IOException
import java.time.LocalDateTime
import javax.swing.JComponent
import javax.swing.JPasswordField
import javax.swing.JTextField
import javax.swing.plaf.FontUIResource
import javax.swing.plaf.LabelUI

private val laf get() = LafManager.getInstance()

class LoginTabFactory : WelcomeTabFactory {
  override fun createWelcomeTab(parentDisposable: Disposable): LoginTab = LoginTab(parentDisposable)
}

class LoginTab(parentDisposable: Disposable) : DefaultWelcomeScreenTab(
  IdeBundle.message("welcome.screen.login.title"),
  WelcomeScreenEventCollector.TabType.TabNavCustomize
) {
  private val propertyGraph = PropertyGraph()
  private val lafProperty = propertyGraph.lazyProperty { laf.lookAndFeelReference }
  private val loginDetailsKeeper = LoginDetailsKeeper.getInstance()
  private var usernameProperty = ""
  private var passwordProperty = ""
  private val loginPanelWrapper: Wrapper = Wrapper()

  private var logInStatePanel: JComponent = createLoginStatePanel()
  private var loggedInStatePanel: JComponent = createLoggedInStatePanel()

  private var colorThemeComboBox: ComboBox<LafManager.LafReference>? = null

  init {
    lafProperty.afterChange(parentDisposable) {
      val newLaf = laf.findLaf(it)
      if (laf.currentLookAndFeel == newLaf) return@afterChange
      ApplicationManager.getApplication().invokeLater {
        QuickChangeLookAndFeel.switchLafAndUpdateUI(laf, newLaf, true)
        WelcomeScreenEventCollector.logLafChanged(newLaf, laf.autodetect)
      }
    }

    val busConnection = ApplicationManager.getApplication().messageBus.connect(parentDisposable)
    busConnection.subscribe(LafManagerListener.TOPIC, LafManagerListener {
      updateProperty(lafProperty) { laf.lookAndFeelReference }
      updateLafs()
    })
  }

  private fun <T> updateProperty(property: GraphProperty<T>, settingGetter: () -> T) {
    val value = settingGetter()
    if (property.get() != value) {
      property.set(value)
    }
  }

  override fun buildComponent(): JComponent {
    if (!loginDetailsKeeper.isLoggedIn) {
      loginPanelWrapper.setContent(logInStatePanel)
      loginPanelWrapper.repaint()
    }
    else {
      loginPanelWrapper.setContent(loggedInStatePanel)
      loginPanelWrapper.repaint()
    }
    return loginPanelWrapper
  }

  private fun createLoginStatePanel(): JComponent {
    return panel {
      header(IdeBundle.message("welcome.screen.login.header"), true)
      row {
        comment(IdeBundle.message("welcome.screen.login.helper.text"))
      }

      row {
        label(IdeBundle.message("welcome.screen.login.username.field.label"))
      }

      row {
        cell(createTextField()).applyToComponent {
          document.addDocumentListener(object : javax.swing.event.DocumentListener {
            override fun insertUpdate(e: javax.swing.event.DocumentEvent?) { usernameProperty = text }
            override fun removeUpdate(e: javax.swing.event.DocumentEvent?) { usernameProperty = text }
            override fun changedUpdate(e: javax.swing.event.DocumentEvent?) { usernameProperty = text }
          })
        }
      }

      row {
        label(IdeBundle.message("welcome.screen.login.password.field.label"))
      }

      row {
        cell(createPasswordField()).applyToComponent {
          document.addDocumentListener(object : javax.swing.event.DocumentListener {
            override fun insertUpdate(e: javax.swing.event.DocumentEvent?) { passwordProperty = String(password) }
            override fun removeUpdate(e: javax.swing.event.DocumentEvent?) { passwordProperty = String(password) }
            override fun changedUpdate(e: javax.swing.event.DocumentEvent?) { passwordProperty = String(password) }
          })
        }
      }

      row {
        button(IdeBundle.message("welcome.screen.login.login.button.text")) {
          val client = OkHttpClient()

          val loginUrl = BuildConfigProperties.testlumWebsiteBackendBaseUrl.plus("/auth/login")
          val userKeyType: String = if (usernameProperty.startsWith("+")) "PHONE_NUMBER" else "EMAIL"
          val loginPayload = """
            {
              "userKey": "$usernameProperty", 
              "password": "$passwordProperty", 
              "userKeyType": "$userKeyType"
            }
          """.trimIndent()
          val mediaType = "application/json; charset=utf-8".toMediaType()
          val requestBody = RequestBody.create(mediaType, loginPayload)
          val request = Request.Builder()
            .url(loginUrl)
            .post(requestBody)
            .build()

          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
              Messages.showErrorDialog("Unable to login with provided credentials", "Bad Credentials")
            } else {
              sendStatisticLoginRequest(client)
              val subscriptionDetailsResponse = sendSubscriptionCheckRequest(client, usernameProperty)
              if (subscriptionDetailsResponse == null) {
                Messages.showErrorDialog("There is no active subscription in your account", "No active subscription")
              }  else {
                val validationResult = SubscriptionValidator.validateSubscription(subscriptionDetailsResponse)

                if (validationResult == null) {
                  Messages.showErrorDialog("Unable to login with provided credentials", "Bad Credentials")
                } else {
                  if (validationResult.isValid) {
                    val initialEmail = loginDetailsKeeper.email
                    val type = SubscriptionType.fromValue(subscriptionDetailsResponse?.body?.status)
                    val expiredAt = subscriptionDetailsResponse?.body?.expiredAt?.let { LocalDateTime.parse(it) }
                    val loginDetailsKeeper = LoginDetailsKeeper.getInstance()
                    LoginDetailsKeeper.updateLoginDetails(
                      usernameProperty,
                      loginDetailsKeeper.fullName,
                      true,
                      loginDetailsKeeper.isTrialActive,
                      true,
                      loginDetailsKeeper.trialEndedAt,
                      expiredAt,
                      type
                    )
                    loggedInStatePanel = createLoggedInStatePanel()
                    loginPanelWrapper.setContent(loggedInStatePanel)
                    loginPanelWrapper.repaint()
                    Messages.showInfoMessage(
                      "You have successfully signed into your account. ${validationResult.message}",
                      "Login Successful"
                    )
                    if (initialEmail == null) {
                      sendIdeEvent("FIRST_IDE_LAUNCH")
                    }
                    sendIdeEvent("LOGIN_WITH_SUBSCRIPTION")
                  } else {
                    Messages.showErrorDialog(validationResult.message, "Subscription Required")
                  }
                }
              }

            }
          }
        }
      }
    }.withBorder(JBUI.Borders.empty(23, 30, 20, 20))
      .withBackground(WelcomeScreenUIManager.getMainAssociatedComponentBackground())
  }

  private fun sendSubscriptionCheckRequest(client: OkHttpClient, username: String): SubscriptionDetailsResponse? {
    val subscriptionCheckUrl = BuildConfigProperties.testlumWebsiteBackendBaseUrl.plus("/statistics/subscription/ide/status")

    val request = Request.Builder()
      .url(subscriptionCheckUrl)
      .get()
      .header("x-api-key", EncryptionUtils.encryptEmail(username))
      .build()

    return try {
      client.newCall(request).execute().use { response ->
        if (response.code == 200) {
          val jsonResponse = response.body.string()
          return ObjectMapper().readValue(jsonResponse, SubscriptionDetailsResponse::class.java)
        } else {
          null
        }
      }
    } catch (e: IOException) {
      Messages.showErrorDialog("Server is temporarily unavailable", "Internal server error")
      null
    }
  }

  private fun sendStatisticLoginRequest(client: OkHttpClient) {
    val loginStatisticUrl = BuildConfigProperties.testlumWebsiteBackendBaseUrl.plus("/statistics/testlum/loginHistory")
    val loginStatisticPayload = """
                    {
                      "userKey": "$usernameProperty"
                    }
                  """.trimIndent()

    val mediaType = "application/json; charset=utf-8".toMediaType()

    val requestBody = RequestBody.create(mediaType, loginStatisticPayload)

    val request = Request.Builder()
      .url(loginStatisticUrl)
      .post(requestBody)
      .header("x-api-key", BuildConfigProperties.testlumWebsiteApiKeyHeaderValue)
      .build()

    client.newCall(request).execute().use { response ->

    }
  }

  private fun createLoggedInStatePanel(): JComponent {
    return panel {
      header(IdeBundle.message("welcome.screen.login.success.header"), true)
      row {
        comment(IdeBundle.message("welcome.screen.login.success.info.text"))
          .bold()
      }
      row {
        comment(IdeBundle.message("welcome.screen.login.success.helper.text", loginDetailsKeeper.email))
      }
      row {
        if (loginDetailsKeeper.subscriptionType != null) {
          var daysLeft = DataUtil.countSubscriptionDaysLeft(loginDetailsKeeper.subscriptionEnd).toInt()
          if (daysLeft < 0) {
            daysLeft = 0
          }
          comment(IdeBundle.message("welcome.screen.login.success.info.subscription.details.text", loginDetailsKeeper.subscriptionType.formatMessage(
            daysLeft
          )))
        }
      }
      row {
        button(IdeBundle.message("welcome.screen.login.success.logout.button.text")) {
          val loginDetailsKeeper = LoginDetailsKeeper.getInstance()
          usernameProperty = ""
          passwordProperty = ""
          LoginDetailsKeeper.updateLoginDetails(
            loginDetailsKeeper.email,
            loginDetailsKeeper.fullName,
            false,
            loginDetailsKeeper.isTrialActive,
            false,
            loginDetailsKeeper.trialEndedAt,
            null,
            null
          )
          logInStatePanel = createLoginStatePanel()
          loginPanelWrapper.setContent(logInStatePanel)
          loginPanelWrapper.repaint()
          sendIdeEvent("LOGOUT_WITH_SUBSCRIPTION")
        }
      }
    }.withBorder(JBUI.Borders.empty(23, 30, 20, 20))
      .withBackground(WelcomeScreenUIManager.getMainAssociatedComponentBackground())
  }

  private fun sendIdeEvent(event: String) {
    val client = OkHttpClient()
    val statisticsEventUrl = BuildConfigProperties.testlumWebsiteBackendBaseUrl.plus("/statistics/ide/event")
    val trialActivationEventRequest = """
            {
              "userDetails": {
                "email": "${loginDetailsKeeper.email}",
              },
              "eventType": "$event"
            }
          """.trimIndent()
    val mediaType = "application/json; charset=utf-8".toMediaType()
    val requestBody = RequestBody.create(mediaType, trialActivationEventRequest)
    val request = Request.Builder()
      .url(statisticsEventUrl)
      .post(requestBody)
      .header("x-api-key", BuildConfigProperties.testlumWebsiteApiKeyHeaderValue)
      .build()

    client.newCall(request).execute().use { _ ->

    }
  }

  private fun updateLafs() {
    colorThemeComboBox?.apply {
      model = laf.lafComboBoxModel
      selectedItem = lafProperty.get()
    }
  }

  private fun Panel.header(@Nls title: String, firstHeader: Boolean = false) {
    val row = row {
      cell(HeaderLabel(title))
    }.bottomGap(BottomGap.SMALL)
    if (!firstHeader) {
      row.topGap(TopGap.MEDIUM)
    }
  }

  private fun createTextField(): JTextField {
    val textField = JTextField()
    textField.preferredSize = Dimension(300, textField.preferredSize.height)
    return textField
  }

  private fun createPasswordField(): JPasswordField {
    val passwordField = JPasswordField()
    passwordField.preferredSize = Dimension(300, passwordField.preferredSize.height)
    return passwordField
  }

  private class HeaderLabel(@Nls title: String) : JBLabel(title) {
    override fun setUI(ui: LabelUI?) {
      super.setUI(ui)
      if (font != null) {
        font = FontUIResource(font.deriveFont(font.size2D + JBUIScale.scale(3)).deriveFont(Font.BOLD))
      }
    }
  }
}