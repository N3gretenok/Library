package library.app.gui;

import library.app.exceptions.InvalidDataException;
import library.app.models.Book;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;

public class AddBookDialog extends JDialog {

    private static final Logger log = LogManager.getLogger(AddBookDialog.class);

    private final JTextField cipherField = new JTextField(20);
    private final JTextField titleField = new JTextField(20);
    private final JTextField authorField = new JTextField(20);
    private final JTextField yearField = new JTextField(20);
    private final JTextField genreField = new JTextField(20);

    private Book createdBook;

    public AddBookDialog(JFrame owner) {
        super(owner, "Добавление книги", true);
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "Шифр:", cipherField);
        addRow(formPanel, gbc, 1, "Название:", titleField);
        addRow(formPanel, gbc, 2, "Автор:", authorField);
        addRow(formPanel, gbc, 3, "Год издания:", yearField);
        addRow(formPanel, gbc, 4, "Жанр:", genreField);

        add(formPanel, BorderLayout.CENTER);

        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");
        saveButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> onCancel());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(e -> onCancel(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
        log.debug("Экранная форма добавления книги построена");
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private void onSave() {
        String cipher = cipherField.getText().trim();
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String genre = genreField.getText().trim();

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            log.warn("Добавление книги отклонено: год '{}' не является числом", yearText);
            showWarning("Год издания должен быть целым числом.", yearField);
            return;
        }

        Book book = new Book(cipher, title, author, year, genre.isEmpty() ? null : genre);
        try {
            BookValidator.validateBook(book);
        } catch (InvalidDataException ex) {
            log.warn("Добавление книги отклонено: поле={}, {}", ex.getFieldName(), ex.getMessage());
            showWarning(ex.getMessage(), fieldByName(ex.getFieldName()));
            return;
        }

        createdBook = book;
        log.info("Книга подготовлена к добавлению: шифр={}", cipher);
        dispose();
    }

    private void onCancel() {
        log.debug("Пользователь отказался от добавления книги");
        createdBook = null;
        dispose();
    }

    private JTextField fieldByName(String name) {
        switch (name) {
            case "cipher": return cipherField;
            case "title": return titleField;
            case "author": return authorField;
            case "year": return yearField;
            case "genre": return genreField;
            default: return null;
        }
    }

    private void showWarning(String message, JTextField field) {
        JOptionPane.showMessageDialog(this, message,
                "Некорректные данные", JOptionPane.WARNING_MESSAGE);
        if (field != null) {
            field.requestFocusInWindow();
            field.selectAll();
        }
    }

    public Book getCreatedBook() {
        return createdBook;
    }
}