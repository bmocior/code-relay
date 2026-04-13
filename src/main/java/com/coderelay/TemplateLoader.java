package com.coderelay;

import java.nio.file.Files;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public final class TemplateLoader {

    private static final Path TEMPLATES_PATH = Path.of(System.getProperty("user.home"), ".code-relay", "templates.txt");
    private static final Pattern HEADER_PATTERN = Pattern.compile("^===\\s*(.+?)\\s*===$");

    public record Template(String name, String content) {}

    public static Path templatesPath() {
        return TEMPLATES_PATH;
    }

    public static List<Template> loadTemplates() {
        try {
            return Files.isReadable(TEMPLATES_PATH) ? parseTemplates(Files.readString(TEMPLATES_PATH)) :
                    Collections.emptyList();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }

    static List<Template> parseTemplates(String text) {
        List<Template> templates = new ArrayList<>();
        String[] lines = text.split("\n");
        String currentName = null;
        StringBuilder currentContent = new StringBuilder();

        for (String line : lines) {
            var matcher = HEADER_PATTERN.matcher(line);
            if (matcher.matches()) {
                addTemplate(templates, currentName, currentContent);
                currentName = matcher.group(1);
                currentContent = new StringBuilder();
            } else if (currentName != null) {
                if (currentContent.length() > 0) {
                    currentContent.append("\n");
                }
                currentContent.append(line);
            }
        }

        addTemplate(templates, currentName, currentContent);
        return templates;
    }

    private static void addTemplate(List<Template> templates, String currentName, StringBuilder currentContent) {
        if (currentName != null) {
            templates.add(new Template(currentName, currentContent.toString().stripTrailing()));
        }
    }
}
