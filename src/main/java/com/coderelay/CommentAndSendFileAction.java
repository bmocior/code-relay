package com.coderelay;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.SelectionModel;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class CommentAndSendFileAction extends AnAction {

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
        Editor editor = event.getData(CommonDataKeys.EDITOR);
        CodeSelectionContext context;
        if (editor != null) {
            SelectionModel selectionModel = editor.getSelectionModel();
            if (selectionModel.hasSelection()) {
                context = CodeSelectionContext.from(editor.getDocument(), selectionModel, virtualFile.getPath(), basePath);
            } else {
                context = fileContext(virtualFile, basePath);
            }
        } else {
            context = fileContext(virtualFile, basePath);
        }
        CodeRelayActions.showDialogAndSend(event.getProject(), context);
    }

    private static CodeSelectionContext fileContext(VirtualFile virtualFile, String basePath) {
        String fileContent;
        try {
            fileContent = new String(virtualFile.contentsToByteArray(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            fileContent = null;
        }
        return CodeSelectionContext.forFile(virtualFile.getPath(), basePath, fileContent);
    }
}
