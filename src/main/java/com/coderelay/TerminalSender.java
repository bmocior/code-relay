package com.coderelay;

import com.intellij.openapi.diagnostic.Logger;

import java.io.BufferedReader;
import java.io.InputStreamReader;

final class TerminalSender {

    private static final Logger LOG = Logger.getInstance(TerminalSender.class);

    private TerminalSender() {
    }

    static void sendToLastTerminal(String text, boolean submit) {
        try {
            String windowId = findLastTerminalWindowId();
            if (windowId == null) {
                LOG.warn("No terminal window found");
                return;
            }
            String payload = text;
            setClipboard(payload);
            exec("xdotool", "windowfocus", "--sync", windowId);
            Thread.sleep(300);
            exec("xdotool", "key", "--window", windowId, "ctrl+v");
            if (submit) {
                Thread.sleep(200);
                exec("xdotool", "key", "--window", windowId, "Return");
            }
        } catch (Exception e) {
            LOG.warn("Failed to send to terminal", e);
        }
    }

    private static void setClipboard(String text) throws Exception {
        Process xclip = new ProcessBuilder("xclip", "-selection", "clipboard").start();
        try (var out = xclip.getOutputStream()) {
            out.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
        xclip.waitFor();
    }

    private static void exec(String... cmd) throws Exception {
        new ProcessBuilder(cmd).start().waitFor();
    }

    private static String findLastTerminalWindowId() throws Exception {
        // Reads _NET_CLIENT_LIST_STACKING from the X11 root window — a list of all open windows
        // ordered by z-order (most recently focused last). We reverse the list with `tac` so we
        // iterate from most-recent to oldest, then return the first window whose WM_CLASS matches
        // a known terminal emulator.
        Process process = new ProcessBuilder(
                "bash", "-c",
                "xprop -root _NET_CLIENT_LIST_STACKING 2>/dev/null | tr ',' '\\n' | grep -o '0x[0-9a-f]*' | tac | while read wid; do " +
                "id=$((wid)); " +
                "class=$(xprop -id $id WM_CLASS 2>/dev/null | grep -o '\"[^\"]*\"' | head -1 | tr -d '\"'); " +
                "if [ \"$class\" = \"terminator\" ] || [ \"$class\" = \"konsole\" ] || [ \"$class\" = \"xterm\" ] || [ \"$class\" = \"alacritty\" ] || [ \"$class\" = \"kitty\" ]; then " +
                "echo $id; break; fi; done"
        ).start();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line = reader.readLine();
            return line != null && !line.isBlank() ? line.trim() : null;
        }
    }
}
