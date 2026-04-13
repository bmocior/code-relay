package com.coderelay;

import com.intellij.ide.util.PropertiesComponent;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.ide.CopyPasteManager;
import com.intellij.openapi.fileEditor.OpenFileDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.Action;
import javax.swing.BoxLayout;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;

public final class CommentAndCopyDialog extends DialogWrapper {

    private static final String KEY_SUBMIT = "coderelay.submitAfterPaste";
    private static final String KEY_SEND_TO_CONSOLE = "coderelay.sendToConsole";
    private static final String KEY_INCLUDE_SOURCE = "coderelay.includeSource";

    private final CodeSelectionContext selectionContext;
    private final Project project;
    private final JBTextArea noteArea = new JBTextArea(4, 40);
    private final JBCheckBox submitCheckBox;
    private final JBCheckBox sendToConsoleCheckBox;
    private final JBCheckBox includeSourceCheckBox;
    private final JComboBox<String> templateCombo;
    private List<TemplateLoader.Template> templates;

    public CommentAndCopyDialog(@Nullable Project project, @NotNull CodeSelectionContext selectionContext) {
        super(project);
        this.selectionContext = selectionContext;
        this.project = project;
        templates = TemplateLoader.loadTemplates();
        setModal(false);
        PropertiesComponent props = PropertiesComponent.getInstance();
        submitCheckBox = new JBCheckBox("Submit after paste", props.getBoolean(KEY_SUBMIT, true));
        sendToConsoleCheckBox = new JBCheckBox("Send to console", props.getBoolean(KEY_SEND_TO_CONSOLE, true));
        includeSourceCheckBox = new JBCheckBox("Include source", props.getBoolean(KEY_INCLUDE_SOURCE, false));
        
        String[] templateNames = templates.stream().map(TemplateLoader.Template::name).toArray(String[]::new);
        ComboBoxModel<String> templateModel = new DefaultComboBoxModel<>(templateNames);
        templateCombo = new JComboBox<>(templateModel);
        templateCombo.setSelectedIndex(-1);
        templateCombo.addActionListener(e -> {
            int idx = templateCombo.getSelectedIndex();
            if (idx >= 0 && idx < templates.size()) {
                noteArea.setText(templates.get(idx).content());
            }
        });
        
        setTitle("Comment and Copy");
        setOKButtonText("Copy");
        init();
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, JBUI.scale(8)));

        JBLabel selectionLabel = new JBLabel(selectionContext.fileRef());
        panel.add(selectionLabel, BorderLayout.NORTH);

        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setBorder(JBUI.Borders.empty(8));

        noteArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirm");
        noteArea.getActionMap().put("confirm", getOKAction());
        noteArea.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK), "insert-break");

        panel.add(new JBScrollPane(noteArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        
        JPanel templatePanel = new JPanel();
        templatePanel.setLayout(new BoxLayout(templatePanel, BoxLayout.X_AXIS));
        templatePanel.add(new JBLabel("Template:"));
        templatePanel.add(templateCombo);
        
        JButton refreshButton = new JButton(AllIcons.Actions.Refresh);
        refreshButton.setToolTipText("Reload templates");
        refreshButton.addActionListener(e -> {
            templates = TemplateLoader.loadTemplates();
            String[] templateNames = templates.stream().map(TemplateLoader.Template::name).toArray(String[]::new);
            templateCombo.setModel(new DefaultComboBoxModel<>(templateNames));
            templateCombo.setSelectedIndex(-1);
        });
        templatePanel.add(refreshButton);
        
        JButton editButton = new JButton(AllIcons.Actions.Edit);
        editButton.setToolTipText("Edit templates");
        editButton.addActionListener(e -> {
            if (project != null) {
                var virtualFile = LocalFileSystem.getInstance().findFileByPath(
                    TemplateLoader.templatesPath().toString()
                );
                if (virtualFile != null) {
                    new OpenFileDescriptor(project, virtualFile).navigate(true);
                }
            }
        });
        templatePanel.add(editButton);
        
        bottomPanel.add(templatePanel);
        
        JPanel checkboxPanel = new JPanel();
        checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.X_AXIS));
        checkboxPanel.add(sendToConsoleCheckBox);
        checkboxPanel.add(submitCheckBox);
        checkboxPanel.add(includeSourceCheckBox);
        bottomPanel.add(checkboxPanel);
        
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    @Override
    public @Nullable JComponent getPreferredFocusedComponent() {
        return noteArea;
    }

    @Override
    protected Action @NotNull [] createActions() {
        return new Action[]{getOKAction(), getCancelAction()};
    }

    @Override
    protected void doOKAction() {
        onOKPressed();
        copyAndSend();
        super.doOKAction();
    }

    private void copyAndSend() {
        String text = getClipboardText();
        CopyPasteManager.getInstance().setContents(new StringSelection(text));
        if (sendToConsoleCheckBox.isSelected()) {
            boolean submit = submitCheckBox.isSelected();
            TerminalSender.sendToLastTerminal(submit ? text : text + "\n", submit);
        }
    }

    public void onOKPressed() {
        PropertiesComponent props = PropertiesComponent.getInstance();
        props.setValue(KEY_SUBMIT, submitCheckBox.isSelected(), true);
        props.setValue(KEY_SEND_TO_CONSOLE, sendToConsoleCheckBox.isSelected(), true);
        props.setValue(KEY_INCLUDE_SOURCE, includeSourceCheckBox.isSelected(), false);
    }

    public boolean isSubmitAfterPaste() {
        return submitCheckBox.isSelected();
    }

    public boolean isSendToConsole() {
        return sendToConsoleCheckBox.isSelected();
    }

    public @NotNull String getClipboardText() {
        String note = noteArea.getText().strip();
        String fileRef = selectionContext.fileRef();
        String source = selectionContext.sourceContent();
        if (includeSourceCheckBox.isSelected() && source != null) {
            return fileRef + "\n\n" +
                   "```" + selectionContext.relativePath() + "\n" +
                   source.stripTrailing() + "\n" +
                   "```\n\n" +
                   "code remark: " + note;
        }
        return fileRef + "\n\n" + "code remark: " + note;
    }
}
