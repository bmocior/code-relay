package com.coderelay;

import com.intellij.openapi.util.IconLoader;

import javax.swing.Icon;

public final class CodeRelayIcons {
    public static final Icon Send = IconLoader.getIcon("/icons/codeRelaySend.svg", CodeRelayIcons.class);
    public static final Icon CommentSend = IconLoader.getIcon("/icons/codeRelayCommentSend.svg", CodeRelayIcons.class);

    private CodeRelayIcons() {
    }
}
