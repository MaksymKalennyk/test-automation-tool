package com.intellij.ide.actions.support;

import com.intellij.icons.AllIcons;
import com.intellij.ide.BrowserUtil;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.wm.impl.welcomeScreen.config.BuildConfigProperties;
import com.intellij.openapi.wm.impl.welcomeScreen.subscription.LoginDetailsKeeper;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

public class ContactSupportAction extends AnAction {

  private final AesEncryptor aesEncryptor = new AesEncryptor();

  public ContactSupportAction() {
    super("Contact Support", "Contact Support", AllIcons.Actions.ContactSupport);
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent e) {
    String frontendBaseUrl = BuildConfigProperties.INSTANCE.getTestlumFrontendBaseUrl();
    LoginDetailsKeeper loginDetailsKeeper = LoginDetailsKeeper.getInstance();
    String userEmail = loginDetailsKeeper.getEmail();
    if (StringUtils.isNotBlank(userEmail)) {
      String encrypt = aesEncryptor.encryptEmail(userEmail);
      BrowserUtil.browse(frontendBaseUrl + "/account/help?data=" + encrypt);
    } else {
      BrowserUtil.browse(frontendBaseUrl + "/account/help");
    }
  }

  @Override
  public void update(@NotNull AnActionEvent e) {
    super.update(e);
    e.getPresentation().setEnabledAndVisible(true);
  }

  @Override
  public boolean displayTextInToolbar() {
    return true;
  }

  @Override
  public boolean useSmallerFontForTextInToolbar() {
    return true;
  }
}
