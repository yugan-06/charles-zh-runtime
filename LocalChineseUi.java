package com.charlesproxy.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.EventQueue;
import java.awt.Frame;
import java.awt.Window;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.MenuSelectionManager;
import javax.swing.Timer;
import javax.swing.border.TitledBorder;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

public final class LocalChineseUi {
    private static boolean installed;
    private final Map<String, String> words;

    private LocalChineseUi(Map<String, String> words) {
        this.words = words;
    }

    public static void install() {
        EventQueue.invokeLater(() -> {
            if (installed) return;
            installed = true;
            try {
                var ui = new LocalChineseUi(loadTranslations());
                var menus = MenuSelectionManager.defaultManager();
                menus.addChangeListener(event -> EventQueue.invokeLater(() -> {
                    for (var selected : menus.getSelectedPath()) {
                        if (selected.getComponent() instanceof JPopupMenu popup) ui.visit(popup);
                    }
                }));
                new Timer(350, event -> ui.refreshWindows()).start();
                System.err.println("[Charles 中文] 界面翻译已加载");
            } catch (IOException | RuntimeException error) {
                System.err.println("[Charles 中文] 界面翻译未加载：" + error.getMessage());
            }
        });
    }

    private static Map<String, String> loadTranslations() throws IOException {
        var stream = LocalChineseUi.class.getResourceAsStream("charles-zh.tsv");
        if (stream == null) throw new IOException("找不到中文词表");
        var result = new HashMap<String, String>();
        try (var reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int separator = line.indexOf('\t');
                if (separator > 0) result.put(normalize(line.substring(0, separator)), line.substring(separator + 1));
            }
        }
        return result;
    }

    private static String normalize(String english) {
        return english.strip().replace("...", "…").toLowerCase(Locale.ROOT);
    }

    private String translated(String original) {
        if (original == null || original.isBlank()) return original;
        var key = normalize(original);
        var exact = words.get(key);
        if (exact != null) return exact;
        if (key.endsWith("…")) {
            var base = words.get(key.substring(0, key.length() - 1));
            if (base != null) return base + "…";
        }
        if (key.endsWith(":")) {
            var label = words.get(key.substring(0, key.length() - 1).stripTrailing());
            if (label != null) return label + "：";
        }
        if (original.startsWith("Stop Recording (")) {
            return "停止录制" + original.substring("Stop Recording".length());
        }
        if (original.startsWith("Registered to ")) {
            return "授权给 " + original.substring("Registered to ".length());
        }
        return original;
    }

    private void translate(String original, Consumer<String> setter) {
        var localized = translated(original);
        if (!Objects.equals(original, localized)) setter.accept(localized);
    }

    private void refreshWindows() {
        for (Window window : Window.getWindows()) {
            if (window.isShowing()) visit(window);
        }
    }

    private void visit(Component component) {
        if (component instanceof AbstractButton button) {
            // For icon-only toolbar buttons, the text is empty and stays empty.
            // Retain the original command when Swing derives it from the label.
            translate(button.getText(), localized -> {
                if (button.getModel().getActionCommand() == null) {
                    button.setActionCommand(button.getActionCommand());
                }
                button.setText(localized);
            });
        } else if (component instanceof JLabel label) {
            translate(label.getText(), label::setText);
        } else if (component instanceof Dialog dialog) {
            translate(dialog.getTitle(), dialog::setTitle);
        } else if (component instanceof Frame frame) {
            translate(frame.getTitle(), frame::setTitle);
        } else if (component instanceof JTableHeader header) {
            var columns = header.getColumnModel().getColumns();
            while (columns.hasMoreElements()) {
                var column = columns.nextElement();
                if (column.getHeaderValue() instanceof String label) {
                    translate(label, localized -> {
                        // Swing falls back to the header as the identifier when none is set.
                        column.setIdentifier(column.getIdentifier());
                        column.setHeaderValue(localized);
                        header.repaint();
                    });
                }
            }
        } else if (component instanceof JTextField field) {
            String key = "JTextField.placeholderText";
            if (field.getClientProperty(key) instanceof String placeholder) {
                translate(placeholder, localized -> field.putClientProperty(key, localized));
            }
        }
        if (component instanceof JTextComponent explanation && !explanation.isEditable()
                && "Forward local TCP and UDP ports to remote servers.".equals(explanation.getText().strip())) {
            translate(explanation.getText(), explanation::setText);
        }
        if (component instanceof JComponent widget) {
            translate(widget.getToolTipText(), widget::setToolTipText);
            if (widget.getBorder() instanceof TitledBorder border) {
                translate(border.getTitle(), localized -> {
                    border.setTitle(localized);
                    widget.revalidate();
                    widget.repaint();
                });
            }
        }
        if (component instanceof JMenu menu) {
            for (var item : menu.getMenuComponents()) visit(item);
        } else if (component instanceof Container container) {
            for (var child : container.getComponents()) visit(child);
        }
    }

}
