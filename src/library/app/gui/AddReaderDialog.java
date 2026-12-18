package library.app.gui;

import library.app.exceptions.InvalidDataException;
import library.app.models.Reader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;

public class AddReaderDialog extends JDialog {

    private static final Logger log = LogManager.getLogger(AddReaderDialog.class);

    private final JTextField cardField = new JTextField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField surnameField = new JTextField(20);

    private Reader createdReader;

    public AddReaderDialog(JFrame owner) {
        super(owner, "Регистрация читателя", true);
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        addRow(formPanel, gbc, 0, "Номер билета:", cardField);
        addRow(formPanel, gbc, 1, "Имя:", nameField);
        addRow(formPanel, gbc, 2, "Фамилия:", surnameField);

        JLabel hint = new JLabel("Номер билета — только цифры, не менее 3 символов");
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(hint, gbc);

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
        log.debug("Экранная форма регистрации читателя построена");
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
        String cardNumber = cardField.getText().trim();
        String name = nameField.getText().trim();
        String surname = surnameField.getText().trim();

        Reader reader = new Reader(cardNumber, name, surname);
        try {
            BookValidator.validateReader(reader);
        } catch (InvalidDataException ex) {
            log.warn("Регистрация читателя отклонена: поле={}, {}",
                    ex.getFieldName(), ex.getMessage());
            showWarning(ex.getMessage(), fieldByName(ex.getFieldName()));
            return;
        }

        createdReader = reader;
        log.info("Читатель подготовлен к регистрации: билет={}", cardNumber);
        dispose();
    }

    private void onCancel() {
        log.debug("Пользователь отказался от регистрации читателя");
        createdReader = null;
        dispose();
    }

    private JTextField fieldByName(String name) {
        switch (name) {
            case "studentCardNumber": return cardField;
            case "name": return nameField;
            case "surname": return surnameField;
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

    public Reader getCreatedReader() {
        return createdReader;
    }
}