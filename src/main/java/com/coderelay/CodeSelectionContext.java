package com.coderelay;

import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.SelectionModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

record CodeSelectionContext(String relativePath, int startLine, int endLine, @Nullable String sourceContent) {

    static @NotNull CodeSelectionContext from(@NotNull Document document, @NotNull SelectionModel selectionModel,
                                              @NotNull String fileAbsolutePath, @Nullable String projectBasePath) {
        int startOffset = selectionModel.getSelectionStart();
        int endOffset = selectionModel.getSelectionEnd();
        int startLine = document.getLineNumber(startOffset) + 1;
        int endLineOffset = Math.max(startOffset, endOffset - 1);
        int endLine = document.getLineNumber(endLineOffset) + 1;
        String relativePath = toRelativePath(fileAbsolutePath, projectBasePath);
        return new CodeSelectionContext(relativePath, startLine, endLine, selectionModel.getSelectedText());
    }

    static @NotNull CodeSelectionContext forFile(@NotNull String fileAbsolutePath, @Nullable String projectBasePath,
                                                 @Nullable String fileContent) {
        return new CodeSelectionContext(toRelativePath(fileAbsolutePath, projectBasePath), 0, 0, fileContent);
    }

    private static String toRelativePath(String absolutePath, @Nullable String basePath) {
        if (basePath != null && absolutePath.startsWith(basePath)) {
            String rel = absolutePath.substring(basePath.length());
            return rel.startsWith("/") ? rel.substring(1) : rel;
        }
        return absolutePath;
    }

    @NotNull String fileRef() {
        if (startLine == 0) {
            return "@" + relativePath;
        }
        String lineRef = startLine == endLine ? "#L" + startLine : "#L" + startLine + "-" + endLine;
        return "@" + relativePath + lineRef;
    }
}
