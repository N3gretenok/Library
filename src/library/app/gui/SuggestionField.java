package library.app.gui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SuggestionField extends JPanel {

    public static final class Suggestion {

        private final String value;
        private final String label;

        public Suggestion(String value, String label) {
            this.value = value;
            this.label = label;
        }

        public String getValue() {
            return value;
        }

        public String getLabel() {
            return label;
        }
    }

    private final JTextField editor = new JTextField();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);
    private final JPopupMenu popup = new JPopupMenu();
    private final List<String> shownValues = new ArrayList<>();

    private List<Suggestion> items = new ArrayList<>();
    private boolean updating;
    private Runnable onTextChanged = () -> { };
    private Runnable escapeAction = () -> { };

    public SuggestionField(int columns) {
        setLayout(new BorderLayout());
        setOpaque(false);
        editor.setColumns(columns);
        add(editor, BorderLayout.CENTER);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setVisibleRowCount(8);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int index = list.locationToIndex(e.getPoint());
                if (index >= 0) {
                    accept(index);
                }
            }
        });

        popup.setFocusable(false);
        popup.setBorder(BorderFactory.createLineBorder(new Color(170, 170, 170)));
        popup.add(new JScrollPane(list));

        editor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                changed();
            }
        });

        editor.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                hidePopup();
            }
        });

        bindKey("DOWN", () -> move(1));
        bindKey("UP", () -> move(-1));
        bindKey("ESCAPE", () -> {
            if (popup.isVisible()) {
                hidePopup();
            } else {
                escapeAction.run();
            }
        });
    }

    private void bindKey(String key, Runnable action) {
        String name = "suggestion." + key;
        editor.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key), name);
        editor.getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void changed() {
        if (updating) {
            return;
        }
        onTextChanged.run();
        refresh();
    }

    private void refresh() {
        String query = editor.getText().trim().toLowerCase();
        listModel.clear();
        shownValues.clear();
        for (Suggestion suggestion : items) {
            if (query.isEmpty()
                    || suggestion.getValue().toLowerCase().contains(query)
                    || suggestion.getLabel().toLowerCase().contains(query)) {
                listModel.addElement(suggestion.getLabel());
                shownValues.add(suggestion.getValue());
            }
        }
        if (listModel.isEmpty() || !editor.hasFocus()) {
            hidePopup();
            return;
        }
        list.setSelectedIndex(0);
        int rows = Math.min(8, listModel.size());
        int width = Math.max(editor.getWidth(), 340);
        int height = rows * 22 + 8;
        popup.setVisible(false);
        popup.setPopupSize(width, height);
        popup.show(editor, 0, editor.getHeight());
    }

    private void move(int delta) {
        if (!popup.isVisible()) {
            refresh();
            if (!popup.isVisible()) {
                return;
            }
        }
        int size = shownValues.size();
        if (size == 0) {
            return;
        }
        int index = (list.getSelectedIndex() + delta + size) % size;
        list.setSelectedIndex(index);
        list.ensureIndexIsVisible(index);
        updating = true;
        editor.setText(shownValues.get(index));
        editor.setCaretPosition(editor.getText().length());
        updating = false;
        onTextChanged.run();
    }

    private void accept(int index) {
        if (index < 0 || index >= shownValues.size()) {
            return;
        }
        updating = true;
        editor.setText(shownValues.get(index));
        editor.setCaretPosition(editor.getText().length());
        updating = false;
        hidePopup();
        onTextChanged.run();
    }

    private void hidePopup() {
        popup.setVisible(false);
    }

    public void setItems(List<Suggestion> newItems) {
        this.items = new ArrayList<>(newItems);
        if (editor.hasFocus()) {
            refresh();
        }
    }

    public String getText() {
        return editor.getText().trim();
    }

    public void setText(String text) {
        updating = true;
        editor.setText(text);
        updating = false;
        hidePopup();
    }

    public void setOnTextChanged(Runnable action) {
        this.onTextChanged = action;
    }

    public void setEscapeAction(Runnable action) {
        this.escapeAction = action;
    }

    public void setHint(String hint) {
        editor.setToolTipText(hint);
    }

    public void focusEditor() {
        editor.requestFocusInWindow();
    }
}