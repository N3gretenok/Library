package library.app.gui;

import library.app.models.Book;
import library.app.models.Reader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class ReaderBooksDialog extends JDialog {

    private static final Logger log = LogManager.getLogger(ReaderBooksDialog.class);

    public ReaderBooksDialog(JFrame owner, String cardNumber, String fullName, List<Book> books) {
        super(owner, "Книги читателя " + cardNumber, true);
        setLayout(new BorderLayout(8, 8));

        JLabel header = new JLabel("<html><b>" + fullName + "</b>, билет " + cardNumber
                + " — книг на руках: " + books.size() + " из " + Reader.MAX_BOOKS + "</html>");
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        add(header, BorderLayout.NORTH);

        ReadOnlyTableModel model = new ReadOnlyTableModel(
                new String[]{"Шифр", "Название", "Автор", "Год", "Жанр"},
                new Class<?>[]{String.class, String.class, String.class, Integer.class, String.class});
        for (Book book : books) {
            model.addRow(new Object[]{
                    book.getCipher(), book.getTitle(), book.getAuthor(),
                    book.getYear(), book.getGenre()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setRowSorter(new TableRowSorter<>(model));
        table.setPreferredScrollableViewportSize(new Dimension(600, 200));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JLabel hint = new JLabel(books.isEmpty()
                ? "За читателем не закреплено ни одной книги"
                : "Возврат выполняется кнопкой «Вернуть книгу» в главном окне");
        hint.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11f));

        JButton closeButton = new JButton("Закрыть");
        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(closeButton);

        JPanel south = new JPanel(new BorderLayout());
        south.add(hint, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(closeButton);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(owner);
        log.debug("Окно книг читателя построено, строк {}", books.size());
    }
}