// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.openapi.wm.impl.welcomeScreen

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
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.ui.components.panels.Wrapper
import com.intellij.ui.dsl.builder.*
import com.intellij.ui.scale.JBUIScale
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import org.jetbrains.annotations.Nls
import java.awt.Dimension
import java.awt.Font
import javax.swing.JComponent
import javax.swing.plaf.FontUIResource
import javax.swing.plaf.LabelUI
import org.json.JSONObject
import java.awt.Color
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.swing.BorderFactory
import javax.swing.JButton

private val laf get() = LafManager.getInstance()

class TrialTabFactory : WelcomeTabFactory {
  override fun createWelcomeTab(parentDisposable: Disposable): TrialTab = TrialTab(parentDisposable)
}

class TrialTab(parentDisposable: Disposable) : DefaultWelcomeScreenTab(
  IdeBundle.message("welcome.screen.login.trial.tab.title"),
  WelcomeScreenEventCollector.TabType.TabNavCustomize
) {
  private val propertyGraph = PropertyGraph()
  private val lafProperty = propertyGraph.lazyProperty { laf.lookAndFeelReference }
  private val loginDetailsKeeper = LoginDetailsKeeper.getInstance()
  private var emailProperty = ""
  private var firstNameProperty = ""
  private var lastNameProperty = ""
  private val trialPanelWrapper: Wrapper = Wrapper()

  private var trialActiveStatePanel: JComponent = createTrialActiveStatePanel()
  private var trialNotUsedStatePanel: JComponent = createTrialNotUsedStatePanel()
  private var trialAlreadyUsedStatePanel: JComponent = createTrialAlreadyUsedStatePanel()

  private var colorThemeComboBox: ComboBox<LafManager.LafReference>? = null

  private val NAME_REGEX = Regex("^(?![\\s\\-'])[\\p{L}\\s\\-']{3,50}(?<![-'])$")
  private val EMAIL_REGEX = Regex(
    "^(?=.{2,250}@.{2,250}$)[a-zA-Z0-9]+[.]{0,1}+([a-zA-Z0-9-_+][.]{0,1})+(\\.[a-z0-9-+_]+)*+[a-zA-Z0-9]+@[a-zA-Z0-9]+[a-zA-Z0-9-]+(\\.[a-zA-Z0-9]+)*(\\.[A-Za-z]{2,})$"
  )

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
    if (loginDetailsKeeper.trialEndedAt == null) {
      trialPanelWrapper.setContent(trialNotUsedStatePanel)
    }
    else if (loginDetailsKeeper.isTrialActive) {
      trialPanelWrapper.setContent(trialActiveStatePanel)
    }
    else {
      trialPanelWrapper.setContent(trialAlreadyUsedStatePanel)
    }
    return trialPanelWrapper
  }

  private fun createTrialNotUsedStatePanel(): JComponent {

    lateinit var firstNameField: Cell<JBTextField>
    lateinit var lastNameField: Cell<JBTextField>
    lateinit var emailField: Cell<JBTextField>
    lateinit var submitButton: Cell<JButton>

    fun updateButtonState() {
      val firstName = firstNameField.component.text.trim()
      val lastName = lastNameField.component.text.trim()
      val email = emailField.component.text.trim()
      val enabled = NAME_REGEX.matches(firstName) && NAME_REGEX.matches(lastName) && EMAIL_REGEX.matches(email)
      submitButton.component.isEnabled = enabled
    }


    return panel {

      row {
        label("👋")
          .applyToComponent { font = font.deriveFont(Font.BOLD, 36f) }
      }

      row {
        label("Welcome to Testlum Desktop")
          .applyToComponent { font = font.deriveFont(Font.BOLD, 24f) }
      }

      row {
        label("Please provide short information to continue using Testlum")
          .applyToComponent { font = font.deriveFont(Font.PLAIN, 14f); foreground = JBColor.GRAY }
      }

      row {
        firstNameField = textField()
          .validationOnInput {
            if (!NAME_REGEX.matches(it.text)) error("Please enter a valid first name.")
            else null
          }
          .applyToComponent {
            emptyText.text = "First Name"
            document.addDocumentListener(simpleListener {
              firstNameProperty = firstNameField.component.text.trim()
              updateButtonState()
            })
          }
          .columns(18)
          .gap(RightGap.COLUMNS)

        lastNameField = textField()
          .validationOnInput {
            if (!NAME_REGEX.matches(it.text)) error("Please enter a valid last name.")
            else null
          }
          .applyToComponent {
            emptyText.text = "Last Name"
            document.addDocumentListener(simpleListener {
              lastNameProperty = lastNameField.component.text.trim()
              updateButtonState()
            })
          }.columns(18)
      }

      row {
        emailField = textField()
          .validationOnInput {
            if (!EMAIL_REGEX.matches(it.text)) error("Please enter a valid email address.")
            else null
          }
          .applyToComponent {
            emptyText.text = "Email"
            document.addDocumentListener(simpleListener {
              emailProperty = emailField.component.text.trim()
              updateButtonState()
            })
          }
          .columns(41)
      }


      row {
        submitButton = button("Submit And Continue") {
          val client = OkHttpClient()

          val trialSubscriptionUrl = BuildConfigProperties.testlumWebsiteBackendBaseUrl.plus("/subscription/trial")
          val createTrialPayload = """
            {
              "email": "$emailProperty", 
              "firstName": "$firstNameProperty", 
              "lastName": "$lastNameProperty"
            }
          """.trimIndent()
          val mediaType = "application/json; charset=utf-8".toMediaType()
          val requestBody = RequestBody.create(mediaType, createTrialPayload)
          val request = Request.Builder()
            .url(trialSubscriptionUrl)
            .post(requestBody)
            .header("x-api-key", BuildConfigProperties.testlumWebsiteApiKeyHeaderValue)
            .build()

          client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
              if (response.code == 400) {
                Messages.showErrorDialog(
                  "This email has already been used for a trial subscription.",
                  "Trial Access Unavailable"
                )
              }
            }
            else {
              val responseBody = response.body.string()
              val json = JSONObject(responseBody)
              val body = json.getJSONObject("body")
              val expiredAt = body.getString("expiredAt")

              val initialEmail = loginDetailsKeeper.email
              LoginDetailsKeeper.updateLoginDetails(
                emailProperty,
                firstNameProperty,
                //lastNameProperty,
                false,
                true,
                false,
                LocalDateTime.parse(expiredAt),
                null,
                null
              )
              trialActiveStatePanel = createTrialActiveStatePanel()
              trialPanelWrapper.setContent(trialActiveStatePanel)
              trialPanelWrapper.repaint()
              if (initialEmail == null) {
                sendIdeEvent("FIRST_IDE_LAUNCH")
              }
              sendIdeEvent("TRIAL_ACTIVATION")
            }
          }
        }
          .applyToComponent {
            preferredSize = Dimension(222, preferredSize.height)
            isEnabled = false
          }
          .gap(RightGap.COLUMNS)

        button("Cancel And Quit") {
          ApplicationManager.getApplication().exit(true, true, false)
        }
          .applyToComponent {
            preferredSize = Dimension(222, preferredSize.height)
          }
      }
    }
      .withBorder(JBUI.Borders.empty(30, 30, 20, 30))
      .withBackground(WelcomeScreenUIManager.getMainAssociatedComponentBackground())
  }

  private fun createTrialActiveStatePanel(): JComponent {
    return panel {
      row {
        label("🎉").applyToComponent {
          font = font.deriveFont(Font.BOLD, 48f)
        }
      }

      row {
        label("Trial Activated!").applyToComponent {
          font = font.deriveFont(Font.BOLD, 24f)
        }
      }

      if (loginDetailsKeeper.trialEndedAt != null) {
        row {
          label(
            "Your trial is active. ${ChronoUnit.DAYS.between(LocalDateTime.now(), loginDetailsKeeper.trialEndedAt)} day(s) left"
          ).applyToComponent {
            font = font.deriveFont(Font.PLAIN, 16f)
            foreground = JBColor.GRAY
          }
        }
      }

    }.withBorder(JBUI.Borders.empty(23, 30, 20, 20))
      .withBackground(WelcomeScreenUIManager.getMainAssociatedComponentBackground())
  }

  private fun createTrialAlreadyUsedStatePanel(): JComponent {
    return panel {
      row {
        label("Your trial ended").applyToComponent {
          font = font.deriveFont(Font.PLAIN, 16f)
          foreground = JBColor.GRAY
        }
      }

      row {
        label("To continue using Testlum, please upgrade to the full version:").applyToComponent {
          font = font.deriveFont(Font.PLAIN, 14f)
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
                "email": "$emailProperty", 
                "firstName": "$firstNameProperty", 
                "lastName": "$lastNameProperty"     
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

  private fun simpleListener(update: () -> Unit) = object : javax.swing.event.DocumentListener {
    override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = update()
    override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = update()
    override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = update()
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