package com.coderelay;

import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.Nullable;

import java.awt.datatransfer.StringSelection;

final class CodeRelayActions {

    private CodeRelayActions() {
    }

    static void showDialogAndSend(@Nullable Project project, CodeSelectionContext context) {
        CommentAndCopyDialog dialog = new CommentAndCopyDialog(project, context);
        dialog.show();
    }

    static void sendQuick(String text) {
        CopyPasteManager.getInstance().setContents(new StringSelection(text));
        TerminalSender.sendToLastTerminal(text + " ", false);
    }
}
