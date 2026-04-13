package com.coderelay;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

public final class SendFileAction extends AnAction {

    @Override
    public void update(@NotNull AnActionEvent event) {
        event.getPresentation().setEnabledAndVisible(event.getData(CommonDataKeys.VIRTUAL_FILE) != null);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent event) {
        VirtualFile virtualFile = event.getData(CommonDataKeys.VIRTUAL_FILE);
        if (virtualFile == null) {
            return;
        }

        String basePath = event.getProject() != null ? event.getProject().getBasePath() : null;
        String text = CodeSelectionContext.forFile(virtualFile.getPath(), basePath, null).fileRef();
        CodeRelayActions.sendQuick(text);
    }
}
