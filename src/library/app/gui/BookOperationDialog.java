package library.app.gui;

import library.app.models.Book;
import library.app.models.Reader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BookOperationDialog extends JDialog {

    public enum Mode { ISSUE, RETURN }

    private static final Logger log = LogManager.getLogger(BookOperationDialog.class);

    private final Mode mode;
    private final List<Book> books;
    private final List<Reader> readers;

    private final SuggestionField cardField = new SuggestionField(20);
    private final SuggestionField cipherField = new SuggestionField(20);
    private final JLabel readerInfo = new JLabel(" ");
    private final JLabel bookInfo = new JLabel(" ");

    private boolean confirmed;
    private String cipher;
    private String cardNumber;

    public BookOperationDialog(JFrame owner, Mode mode, List<Book> books, List<Reader> readers) {
        super(owner, mode == Mode.ISSUE ? "Выдача книги читателю" : "Возврат книги в библиотеку", true);
        this.mode = mode;
        this.books = books;
        this.readers = readers;

        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Номер билета:"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(cardField, c);

        c.gridx = 1;
        c.gridy = 1;
        form.add(readerInfo, c);

        c.gridx = 0;
        c.gridy = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Шифр книги:"), c);
        c.gridx = 1;
        c.gridy = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(cipherField, c);

        c.gridx = 1;
        c.gridy = 3;
        form.add(bookInfo, c);

        add(form, BorderLayout.CENTER);

        Font small = readerInfo.getFont().deriveFont(Font.ITALIC, 11f);
        readerInfo.setFont(small);
        readerInfo.setForeground(new Color(90, 104, 136));
        bookInfo.setFont(small);
        bookInfo.setForeground(new Color(90, 104, 136));

        JLabel hint = new JLabel("Начните вводить — появится список подсказок. Стрелки выбирают вариант, Enter подтверждает.");
        hint.setFont(small);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JButton okButton = new JButton(mode == Mode.ISSUE ? "Выдать" : "Принять возврат");
        JButton cancelButton = new JButton("Отмена");
        okButton.addActionListener(e -> onOk());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(okButton);
        buttons.add(cancelButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(hint, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        cardField.setHint("Только цифры, например 531409");
        cipherField.setHint("Например К-001; можно искать по названию книги");
        cardField.setOnTextChanged(this::updateReaderInfo);
        cipherField.setOnTextChanged(this::updateBookInfo);
        cardField.setEscapeAction(this::dispose);
        cipherField.setEscapeAction(this::dispose);

        cardField.setItems(buildCardSuggestions());
        cipherField.setItems(buildCipherSuggestions(null));
        updateReaderInfo();
        updateBookInfo();

        getRootPane().setDefaultButton(okButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
        SwingUtilities.invokeLater(cardField::focusEditor);

        log.debug("Окно операции {} построено: книг в каталоге {}, читателей {}",
                mode, books.size(), readers.size());
    }

    private List<SuggestionField.Suggestion> buildCardSuggestions() {
        List<SuggestionField.Suggestion> result = new ArrayList<>();
        for (Reader reader : readers) {
            if (mode == Mode.ISSUE && !reader.canBorrowMore()) {
                continue;
            }
            if (mode == Mode.RETURN && reader.getBorrowedBooks().isEmpty()) {
                continue;
            }
            String label = reader.getStudentCardNumber() + " — " + reader.getSurname()
                    + " " + reader.getName()
                    + " (" + reader.getBorrowedCount() + "/" + Reader.MAX_BOOKS + ")";
            result.add(new SuggestionField.Suggestion(reader.getStudentCardNumber(), label));
        }
        return result;
    }

    private List<SuggestionField.Suggestion> buildCipherSuggestions(String card) {
        List<SuggestionField.Suggestion> result = new ArrayList<>();
        if (mode == Mode.ISSUE) {
            for (Book book : books) {
                if (book.getAvailableCopies() <= 0) {
                    continue;
                }
                String label = book.getCipher() + " — " + book.getTitle()
                        + " (свободно " + book.getAvailableCopies() + " из " + book.getTotalCopies() + ")";
                result.add(new SuggestionField.Suggestion(book.getCipher(), label));
            }
        } else {
            Reader reader = findReader(card);
            if (reader != null) {
                for (Book book : reader.getBorrowedBooks()) {
                    String label = book.getCipher() + " — " + book.getTitle()
                            + " (" + book.getAuthor() + ")";
                    result.add(new SuggestionField.Suggestion(book.getCipher(), label));
                }
            }
        }
        return result;
    }

    private Reader findReader(String card) {
        if (card == null || card.isEmpty()) {
            return null;
        }
        for (Reader reader : readers) {
            if (reader.getStudentCardNumber().equals(card)) {
                return reader;
            }
        }
        return null;
    }

    private Book findBook(String code) {
        if (code == null || code.isEmpty()) {
            return null;
        }
        for (Book book : books) {
            if (book.getCipher().equals(code)) {
                return book;
            }
        }
        return null;
    }

    private void updateReaderInfo() {
        Reader reader = findReader(cardField.getText());
        if (reader == null) {
            readerInfo.setText("читатель не выбран");
        } else {
            readerInfo.setText(reader.getSurname() + " " + reader.getName()
                    + ", книг на руках " + reader.getBorrowedCount() + " из " + Reader.MAX_BOOKS);
        }
        if (mode == Mode.RETURN) {
            cipherField.setItems(buildCipherSuggestions(cardField.getText()));
            updateBookInfo();
        }
    }

    private void updateBookInfo() {
        Book book = findBook(cipherField.getText());
        if (book == null) {
            bookInfo.setText(mode == Mode.RETURN
                    ? "сначала выберите читателя, затем книгу из его списка"
                    : "книга не выбрана");
        } else {
            bookInfo.setText(book.getTitle() + ", " + book.getAuthor()
                    + ", свободно " + book.getAvailableCopies() + " из " + book.getTotalCopies());
        }
    }

    private void onOk() {
        String card = cardField.getText();
        String code = cipherField.getText();
        if (card.isEmpty() || code.isEmpty()) {
            log.warn("Операция отклонена: не заполнены номер билета или шифр");
            JOptionPane.showMessageDialog(this,
                    "Заполните номер билета и шифр книги.",
                    "Некорректные данные", JOptionPane.WARNING_MESSAGE);
            return;
        }
        this.cardNumber = card;
        this.cipher = code;
        this.confirmed = true;
        log.info("Пользователь подтвердил {}: билет={}, шифр={}",
                mode == Mode.ISSUE ? "выдачу" : "возврат", card, code);
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getCipher() {
        return cipher;
    }

    public String getCardNumber() {
        return cardNumber;
    }
}