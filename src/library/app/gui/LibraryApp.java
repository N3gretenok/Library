package library.app.gui;

import library.app.exceptions.*;
import library.app.models.Book;
import library.app.models.Library;
import library.app.models.Reader;
import library.app.models.HibernateUtil;
import library.app.models.LibraryStatistics;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleHtmlReportConfiguration;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;


import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.XMLConstants;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import net.sf.jasperreports.engine.*;
import java.io.File;
import java.util.ArrayList;
import javax.swing.SwingWorker;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.awt.event.ActionEvent;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableModel;
import java.util.LinkedHashSet;
import java.util.List;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;

public class LibraryApp {
    private JFrame frame;
    private DefaultTableModel bookTableModel;
    private DefaultTableModel readerTableModel;
    private JTable bookTable;
    private JTable readerTable;
    private JTextField searchField;
    private JComboBox<String> scopeCombo;
    private JComboBox<String> fieldCombo;
    private Library library;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private ExecutorService executorService;
    private static final Logger log = LogManager.getLogger(LibraryApp.class);
    private JComboBox<String> genreFilterCombo;
    private JComboBox<String> statusFilterCombo;
    private JTextField yearFromField;
    private JTextField yearToField;
    private JComboBox<String> borrowedFilterCombo;
    private boolean suppressViewEvents;
    private TableRowSorter<DefaultTableModel> bookSorter;
    private TableRowSorter<DefaultTableModel> readerSorter;
    private CollapsiblePanel queryPanel;


    public LibraryApp() {
        this.library = new Library("Городская библиотека №1");
        this.executorService = Executors.newFixedThreadPool(3);
    }

    public void show() {
        log.info("Запуск приложения «Управление библиотекой»");
        frame = new JFrame("Управление библиотекой");
        frame.setSize(1450, 600);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                executorService.shutdown();
                try {
                    if (!executorService.awaitTermination(3, TimeUnit.SECONDS)) {
                        executorService.shutdownNow();
                    }
                } catch (InterruptedException ex) {
                    executorService.shutdownNow();
                }
                HibernateUtil.shutdown();
                log.info("Пользователь закрыл приложение, выполняется освобождение ресурсов");
                System.exit(0);
            }
        });
        buildUi();
        refreshBookTable();
        refreshReaderTable();
        log.debug("Главная экранная форма построена и готова к отображению");
        frame.setVisible(true);
    }

    private void setStatus(String message, boolean showProgress) {
        statusLabel.setText(message);
        progressBar.setVisible(showProgress);
    }

    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar("Панель инструментов");
        toolBar.setFloatable(false);

        JButton addButton = new JButton("Добавить книгу");
        JButton deleteButton = new JButton("Удалить книгу");
        JButton issueButton = new JButton("Выдать читателю");
        JButton returnButton = new JButton("Вернуть книгу");
        JButton addReaderButton = new JButton("Добавить читателя");
        JButton removeReaderButton = new JButton("Удалить читателя");
        JButton saveButton = new JButton("Сохранить в файл");
        JButton loadButton = new JButton("Загрузить из файла");
        JButton reportButton = new JButton("Сформировать отчёт");
        JButton changeCipherButton = new JButton("Изменить шифр");
        JButton readerBooksButton = new JButton("Книги читателя");

        toolBar.addSeparator();

        toolBar.addSeparator();
        toolBar.add(reportButton);
        toolBar.add(addButton);
        toolBar.add(deleteButton);
        toolBar.addSeparator();
        toolBar.add(issueButton);
        toolBar.add(returnButton);
        toolBar.addSeparator();
        toolBar.add(addReaderButton);
        toolBar.add(removeReaderButton);
        toolBar.addSeparator();
        toolBar.add(saveButton);
        toolBar.add(loadButton);
        toolBar.addSeparator();

        reportButton.addActionListener(e -> onGenerateReport());
        addButton.addActionListener(e -> onAddBook());
        deleteButton.addActionListener(e -> onDeleteBook());
        issueButton.addActionListener(e -> onIssueBook());
        returnButton.addActionListener(e -> onReturnBook());
        addReaderButton.addActionListener(e -> onAddReader());
        removeReaderButton.addActionListener(e -> onRemoveReader());
        saveButton.addActionListener(e -> onSaveToFile());
        loadButton.addActionListener(e -> onLoadFromFile());
        toolBar.add(readerBooksButton);
        readerBooksButton.addActionListener(e -> onShowReaderBooks());
        toolBar.add(changeCipherButton);
        changeCipherButton.addActionListener(e -> onChangeBookCipher());

        return toolBar;
    }

    private void buildUi() {
        initTables();

        JPanel queryContent = new JPanel();
        queryContent.setOpaque(false);
        queryContent.setLayout(new BoxLayout(queryContent, BoxLayout.Y_AXIS));
        queryContent.add(createSearchPanel());
        queryContent.add(createFilterPanel());

        queryPanel = new CollapsiblePanel("Поиск и фильтры", queryContent);
        queryPanel.setClearAction(this::onResetAll);

        JPanel northPanel = new JPanel();
        northPanel.setLayout(new BoxLayout(northPanel, BoxLayout.Y_AXIS));
        northPanel.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        northPanel.add(createToolBar());
        northPanel.add(Box.createVerticalStrut(6));
        northPanel.add(queryPanel);
        frame.add(northPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Книги", new JScrollPane(bookTable));
        tabs.addTab("Читатели", new JScrollPane(readerTable));
        frame.add(tabs, BorderLayout.CENTER);

        createBottomPanel();

        JRootPane root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control F"), "focusQuery");
        root.getActionMap().put("focusQuery", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                queryPanel.setExpanded(true, true);
                SwingUtilities.invokeLater(() -> searchField.requestFocusInWindow());
            }
        });
    }

    private JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 11f));
        label.setForeground(new Color(90, 104, 136));
        return label;
    }

    private JPanel createSearchPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));

        scopeCombo = new JComboBox<>(new String[]{"Книги", "Читатели"});
        fieldCombo = new JComboBox<>();
        searchField = new JTextField(18);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, 6);

        c.gridx = 0;
        panel.add(mutedLabel("Искать в"), c);
        c.gridx = 1;
        panel.add(scopeCombo, c);
        c.gridx = 2;
        panel.add(mutedLabel("по полю"), c);
        c.gridx = 3;
        panel.add(fieldCombo, c);

        c.gridx = 4;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(searchField, c);

        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JButton searchButton = new JButton("Найти");
        JButton resetButton = new JButton("Сброс");
        c.gridx = 5;
        panel.add(searchButton, c);
        c.gridx = 6;
        c.insets = new Insets(0, 0, 0, 0);
        panel.add(resetButton, c);

        updateFieldCombo();

        scopeCombo.addActionListener(e -> onScopeChanged());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        resetButton.addActionListener(e -> onResetSearch());

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    private void onScopeChanged() {
        suppressViewEvents = true;
        updateFieldCombo();
        suppressViewEvents = false;
        applyBookView();
        applyReaderView();
        updateViewCount();
        log.info("Область поиска изменена на {}", scopeCombo.getSelectedItem());
    }

    private void updateFieldCombo() {
        String[] fields = scopeCombo.getSelectedIndex() == 0
                ? new String[]{"Шифр", "Название", "Автор", "Жанр", "Год", "Свободно", "Всего"}
                : new String[]{"Номер билета", "Имя", "Фамилия", "Книг на руках"};
        fieldCombo.setModel(new DefaultComboBoxModel<>(fields));
        log.debug("Область поиска: {}, доступно полей {}",
                scopeCombo.getSelectedItem(), fields.length);
    }

    private int columnIndex(String field, boolean books) {
        if (books) {
            switch (field) {
                case "Шифр": return 0;
                case "Название": return 1;
                case "Автор": return 2;
                case "Год": return 3;
                case "Жанр": return 4;
                case "Свободно": return 5;
                case "Всего": return 6;
                default: return -1;
            }
        }
        switch (field) {
            case "Номер билета": return 0;
            case "Имя": return 1;
            case "Фамилия": return 2;
            case "Книг на руках": return 3;
            default: return -1;
        }
    }

    private boolean isNumericField(String field) {
        return "Год".equals(field) || "Книг на руках".equals(field)
                || "Свободно".equals(field) || "Всего".equals(field);
    }


    private void createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEtchedBorder());

        statusLabel = new JLabel("Готово");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(150, 16));
        progressBar.setVisible(false);
        bottomPanel.add(progressBar, BorderLayout.EAST);

        frame.add(bottomPanel, BorderLayout.SOUTH);
    }

    private void onDeleteBook() {
        int viewRow = bookTable.getSelectedRow();
        if (viewRow == -1) {
            log.warn("Списание отклонено: пользователь не выбрал строку в таблице книг");
            JOptionPane.showMessageDialog(frame,
                    "Пожалуйста, выберите книгу в таблице.",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookTable.convertRowIndexToModel(viewRow);
        String cipher = (String) bookTableModel.getValueAt(modelRow, 0);
        String title = (String) bookTableModel.getValueAt(modelRow, 1);
        int free = toInt(bookTableModel.getValueAt(modelRow, 5));
        int total = toInt(bookTableModel.getValueAt(modelRow, 6));
        int issued = total - free;

        log.debug("Списание: шифр={}, строка экрана {}, строка модели {}, свободно {} из {}",
                cipher, viewRow, modelRow, free, total);

        if (free <= 0) {
            log.warn("Списание отклонено: у книги '{}' все {} экз. у читателей", cipher, total);
            JOptionPane.showMessageDialog(frame,
                    "Книга \"" + title + "\" (" + cipher + ") не может быть списана:\n"
                            + "все " + total + " экз. находятся у читателей.\n"
                            + "Сначала примите возвраты.",
                    "Списание невозможно", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String singleOption = "Списать один экземпляр";
        String allOption = "Списать все экземпляры";
        String cancelOption = "Отмена";

        List<String> optionList = new ArrayList<>();
        optionList.add(singleOption);
        if (issued == 0) {
            optionList.add(allOption);
        }
        optionList.add(cancelOption);
        Object[] options = optionList.toArray();

        String message = "Книга: " + title
                + "\nШифр: " + cipher
                + "\nЭкземпляров: всего " + total + ", свободно " + free + ", у читателей " + issued
                + (issued > 0 ? "\nСписание всех экземпляров недоступно: часть книг на руках." : "");

        int choice = JOptionPane.showOptionDialog(frame, message, "Подтверждение списания",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, cancelOption);

        if (choice < 0 || cancelOption.equals(options[choice])) {
            log.info("Пользователь отменил списание книги {}", cipher);
            return;
        }

        boolean removeSingle = singleOption.equals(options[choice]);

        try {
            if (removeSingle) {
                library.removeBookCopy(cipher);
            } else {
                library.removeBook(cipher);
            }
            refreshBookTable(() -> JOptionPane.showMessageDialog(frame,
                    removeSingle
                            ? "Один экземпляр книги " + cipher + " списан."
                            : "Книга " + cipher + " списана полностью.",
                    "Успех", JOptionPane.INFORMATION_MESSAGE));
        } catch (BookNotFoundException ex) {
            log.warn("Списание невозможно: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Книга не найдена", JOptionPane.WARNING_MESSAGE);
        } catch (LibraryException ex) {
            log.warn("Списание запрещено правилами: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Ошибка операции", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при списании книги {}", cipher, ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int toInt(Object value) {
        return value instanceof Integer ? (Integer) value : 0;
    }

    private void onAddBook() {
        log.info("Пользователь открыл диалог добавления книги");
        AddBookDialog dialog = new AddBookDialog(frame);
        dialog.setVisible(true);

        Book book = dialog.getCreatedBook();
        if (book == null) {
            log.debug("Пользователь отказался от добавления книги");
            return;
        }
        try {
            library.addBook(book);
            onResetFilters();
            refreshBookTable(() -> {
                log.info("Книга добавлена пользователем: шифр={}", book.getCipher());
                JOptionPane.showMessageDialog(frame, "Книга успешно добавлена!",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            });
        } catch (InvalidDataException ex) {
            log.warn("Данные книги отклонены: поле={}, {}", ex.getFieldName(), ex.getMessage());
            JOptionPane.showMessageDialog(frame,
                    "Ошибка валидации: " + ex.getMessage(),
                    "Некорректные данные", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при добавлении книги", ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onIssueBook() {
        openBookOperation(BookOperationDialog.Mode.ISSUE);
    }

    private void onReturnBook() {
        openBookOperation(BookOperationDialog.Mode.RETURN);
    }

    private void openBookOperation(BookOperationDialog.Mode mode) {
        log.info("Пользователь запросил {}",
                mode == BookOperationDialog.Mode.ISSUE ? "выдачу книги" : "возврат книги");
        setStatus("Загрузка данных для операции...", true);

        SwingWorker<CatalogSnapshot, Void> worker = new SwingWorker<CatalogSnapshot, Void>() {
            @Override
            protected CatalogSnapshot doInBackground() {
                return new CatalogSnapshot(library.getAllBooks(), library.getAllReaders());
            }

            @Override
            protected void done() {
                try {
                    CatalogSnapshot snapshot = get();
                    setStatus("Готово", false);
                    BookOperationDialog dialog = new BookOperationDialog(
                            frame, mode, snapshot.books, snapshot.readers);
                    dialog.setVisible(true);
                    if (!dialog.isConfirmed()) {
                        log.info("Пользователь отменил операцию");
                        return;
                    }
                    performBookOperation(mode, dialog.getCipher(), dialog.getCardNumber());
                } catch (Exception ex) {
                    log.error("Не удалось загрузить данные для операции", ex);
                    setStatus("Ошибка загрузки данных", false);
                    JOptionPane.showMessageDialog(frame,
                            "Ошибка загрузки данных: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        executorService.execute(worker);
    }

    private void performBookOperation(BookOperationDialog.Mode mode, String cipher, String cardNumber) {
        try {
            if (mode == BookOperationDialog.Mode.ISSUE) {
                library.issueBook(cipher, cardNumber);
            } else {
                library.returnBook(cipher, cardNumber);
            }
            refreshBookTable();
            refreshReaderTable(() -> JOptionPane.showMessageDialog(frame,
                    mode == BookOperationDialog.Mode.ISSUE
                            ? "Книга успешно выдана."
                            : "Книга успешно возвращена.",
                    "Успех", JOptionPane.INFORMATION_MESSAGE));
        } catch (LibraryException ex) {
            log.warn("Операция отклонена: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Ошибка операции", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при операции с книгой {}", cipher, ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onAddReader() {
        log.info("Пользователь открыл диалог регистрации читателя");
        AddReaderDialog dialog = new AddReaderDialog(frame);
        dialog.setVisible(true);

        Reader reader = dialog.getCreatedReader();
        if (reader == null) {
            log.debug("Пользователь отказался от регистрации читателя");
            return;
        }
        try {
            library.addReader(reader);
            onResetFilters();
            refreshReaderTable(() -> {
                log.info("Читатель зарегистрирован пользователем: билет={}",
                        reader.getStudentCardNumber());
                JOptionPane.showMessageDialog(frame, "Читатель успешно зарегистрирован!",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            });
        } catch (InvalidDataException ex) {
            log.warn("Данные читателя отклонены: поле={}, {}", ex.getFieldName(), ex.getMessage());
            JOptionPane.showMessageDialog(frame,
                    "Ошибка валидации: " + ex.getMessage(),
                    "Некорректные данные", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при регистрации читателя", ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void onRemoveReader() {
        int viewRow = readerTable.getSelectedRow();
        if (viewRow == -1) {
            log.warn("Удаление отклонено: пользователь не выбрал строку в таблице читателей");
            JOptionPane.showMessageDialog(frame,
                    "Пожалуйста, выберите читателя в таблице для удаления.",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = readerTable.convertRowIndexToModel(viewRow);
        String cardNumber = (String) readerTableModel.getValueAt(modelRow, 0);
        String name = (String) readerTableModel.getValueAt(modelRow, 1);
        String surname = (String) readerTableModel.getValueAt(modelRow, 2);
        int borrowed = toInt(readerTableModel.getValueAt(modelRow, 3));
        log.debug("Удаление: билет={}, строка экрана {}, строка модели {}, книг на руках {}",
                cardNumber, viewRow, modelRow, borrowed);

        int confirm = JOptionPane.showConfirmDialog(frame,
                "Удалить читателя " + surname + " " + name + " (билет " + cardNumber + ")?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            log.info("Пользователь отменил удаление читателя {}", cardNumber);
            return;
        }

        try {
            library.removeReader(cardNumber);
            refreshReaderTable(() -> {
                log.info("Читатель удалён пользователем: билет={}", cardNumber);
                JOptionPane.showMessageDialog(frame, "Читатель успешно удалён.",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            });
            refreshBookTable();
        } catch (ReaderNotFoundException ex) {
            log.warn("Удаление невозможно: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Читатель не найден", JOptionPane.WARNING_MESSAGE);
        } catch (LibraryException ex) {
            log.warn("Удаление запрещено правилами: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Ошибка операции", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при удалении читателя {}", cardNumber, ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onSaveToFile() {
        String[] dataTypes = {"Только книги", "Только читатели", "Всё вместе"};
        String dataType = (String) JOptionPane.showInputDialog(
                frame, "Что сохранить в XML-файл?", "Тип данных",
                JOptionPane.QUESTION_MESSAGE, null, dataTypes, dataTypes[2]);
        if (dataType == null) {
            log.info("Пользователь отменил выбор типа данных");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Сохранение данных в XML-файл");
        fileChooser.setSelectedFile(new File("library_data.xml"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("XML файлы", "xml"));
        if (fileChooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            log.info("Пользователь отменил выбор файла");
            return;
        }
        String fileName = fileChooser.getSelectedFile().getAbsolutePath();
        if (!fileName.toLowerCase().endsWith(".xml")) {
            fileName = fileName + ".xml";
        }
        String target = fileName;

        setStatus("Сохранение в файл...", true);
        progressBar.setIndeterminate(true);

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.newDocument();
                Element root = doc.createElement("library");
                doc.appendChild(root);

                if ("Только книги".equals(dataType) || "Всё вместе".equals(dataType)) {
                    List<Book> books = library.getAllBooks();
                    Element booksElement = doc.createElement("books");
                    root.appendChild(booksElement);
                    publish("Сохранение книг: " + books.size());
                    for (int i = 0; i < books.size(); i++) {
                        Book book = books.get(i);
                        Element bookElement = doc.createElement("book");
                        bookElement.setAttribute("cipher", book.getCipher());
                        appendText(doc, bookElement, "title", book.getTitle());
                        appendText(doc, bookElement, "author", book.getAuthor());
                        appendText(doc, bookElement, "year", String.valueOf(book.getYear()));
                        appendText(doc, bookElement, "genre",
                                book.getGenre() == null ? "" : book.getGenre());
                        appendText(doc, bookElement, "total", String.valueOf(book.getTotalCopies()));
                        appendText(doc, bookElement, "availableCopies",
                                String.valueOf(book.getAvailableCopies()));
                        booksElement.appendChild(bookElement);
                        publish("Сохранена книга " + (i + 1) + " из " + books.size());
                    }
                }

                if ("Только читатели".equals(dataType) || "Всё вместе".equals(dataType)) {
                    List<Reader> readers = library.getAllReaders();
                    Element readersElement = doc.createElement("readers");
                    root.appendChild(readersElement);
                    publish("Сохранение читателей: " + readers.size());
                    for (int i = 0; i < readers.size(); i++) {
                        Reader reader = readers.get(i);
                        Element readerElement = doc.createElement("reader");
                        readerElement.setAttribute("studentCardNumber", reader.getStudentCardNumber());
                        appendText(doc, readerElement, "name", reader.getName());
                        appendText(doc, readerElement, "surname", reader.getSurname());
                        appendText(doc, readerElement, "borrowedCount",
                                String.valueOf(reader.getBorrowedCount()));
                        readersElement.appendChild(readerElement);
                        publish("Сохранён читатель " + (i + 1) + " из " + readers.size());
                    }
                }

                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                transformerFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                Transformer transformer = transformerFactory.newTransformer();
                transformer.setOutputProperty(OutputKeys.INDENT, "yes");
                transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
                transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
                transformer.transform(new DOMSource(doc), new StreamResult(new File(target)));
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                setStatus(chunks.get(chunks.size() - 1), true);
            }

            @Override
            protected void done() {
                progressBar.setIndeterminate(false);
                progressBar.setVisible(false);
                try {
                    get();
                    setStatus("Сохранение завершено", false);
                    log.info("Данные сохранены в файл {}, тип {}", target, dataType);
                    JOptionPane.showMessageDialog(frame,
                            "Данные успешно сохранены в XML-файл:\n" + target + "\nТип: " + dataType,
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    log.error("Сбой сохранения данных в файл {}", target, ex);
                    setStatus("Ошибка сохранения", false);
                    JOptionPane.showMessageDialog(frame,
                            "Ошибка сохранения: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        executorService.execute(worker);
    }

    private static void appendText(Document doc, Element parent, String tag, String value) {
        Element element = doc.createElement(tag);
        element.setTextContent(value);
        parent.appendChild(element);
    }

    private void onLoadFromFile() {
        String[] dataTypes = {"Только книги", "Только читатели", "Всё вместе"};
        String dataType = (String) JOptionPane.showInputDialog(
                frame, "Что загрузить из XML-файла?", "Тип данных",
                JOptionPane.QUESTION_MESSAGE, null, dataTypes, dataTypes[2]);
        if (dataType == null) {
            log.info("Пользователь отменил выбор типа данных");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Загрузка данных из XML-файла");
        fileChooser.setFileFilter(new FileNameExtensionFilter("XML файлы", "xml"));
        if (fileChooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            log.info("Пользователь отменил выбор файла");
            return;
        }
        String fileName = fileChooser.getSelectedFile().getAbsolutePath();

        setStatus("Загрузка из файла...", true);
        progressBar.setIndeterminate(true);

        SwingWorker<Void, String> worker = new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setNamespaceAware(true);
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);
                DocumentBuilder builder = factory.newDocumentBuilder();
                Document doc = builder.parse(new File(fileName));
                doc.getDocumentElement().normalize();
                Element root = doc.getDocumentElement();
                if (!"library".equals(root.getTagName())) {
                    throw new Exception("Ожидается корневой элемент <library>.");
                }

                if ("Только книги".equals(dataType) || "Всё вместе".equals(dataType)) {
                    NodeList booksList = doc.getElementsByTagName("book");
                    publish("Найдено книг: " + booksList.getLength());
                    for (int i = 0; i < booksList.getLength(); i++) {
                        Element bookElement = (Element) booksList.item(i);
                        String cipher = bookElement.getAttribute("cipher");
                        String title = elementText(bookElement, "title");
                        String author = elementText(bookElement, "author");
                        int year = Integer.parseInt(elementText(bookElement, "year").trim());
                        String genre = elementText(bookElement, "genre");
                        int total = 1;
                        NodeList totalNodes = bookElement.getElementsByTagName("total");
                        if (totalNodes.getLength() > 0) {
                            try {
                                total = Integer.parseInt(totalNodes.item(0).getTextContent().trim());
                            } catch (NumberFormatException ex) {
                                total = 1;
                            }
                        }
                        if (total < 1) {
                            total = 1;
                        }
                        library.addBook(new Book(cipher, title, author, year, genre, total));
                        publish("Загружена книга " + (i + 1) + " из " + booksList.getLength());
                    }
                }

                if ("Только читатели".equals(dataType) || "Всё вместе".equals(dataType)) {
                    NodeList readersList = doc.getElementsByTagName("reader");
                    publish("Найдено читателей: " + readersList.getLength());
                    for (int i = 0; i < readersList.getLength(); i++) {
                        Element readerElement = (Element) readersList.item(i);
                        String cardNumber = readerElement.getAttribute("studentCardNumber");
                        String name = elementText(readerElement, "name");
                        String surname = elementText(readerElement, "surname");
                        library.addReader(new Reader(cardNumber, name, surname));
                        publish("Загружен читатель " + (i + 1) + " из " + readersList.getLength());
                    }
                }
                return null;
            }

            @Override
            protected void process(List<String> chunks) {
                setStatus(chunks.get(chunks.size() - 1), true);
            }

            @Override
            protected void done() {
                progressBar.setIndeterminate(false);
                progressBar.setVisible(false);
                try {
                    get();
                    refreshBookTable();
                    refreshReaderTable();
                    setStatus("Загрузка завершена", false);
                    log.info("Данные загружены из файла {}, тип {}", fileName, dataType);
                    JOptionPane.showMessageDialog(frame,
                            "Данные успешно загружены из XML-файла:\n" + fileName + "\nТип: " + dataType,
                            "Успех", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    log.error("Сбой загрузки данных из файла {}", fileName, ex);
                    setStatus("Ошибка загрузки", false);
                    refreshBookTable();
                    refreshReaderTable();
                    JOptionPane.showMessageDialog(frame,
                            "Ошибка загрузки: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        executorService.execute(worker);
    }

    private static String elementText(Element parent, String tag) throws Exception {
        NodeList nodes = parent.getElementsByTagName(tag);
        if (nodes.getLength() == 0) {
            throw new Exception("В элементе <" + parent.getTagName()
                    + "> отсутствует обязательный элемент <" + tag + ">.");
        }
        return nodes.item(0).getTextContent();
    }


    private void refreshGenreFilter() {
        Object selected = genreFilterCombo.getSelectedItem();
        LinkedHashSet<String> genres = new LinkedHashSet<>();
        genres.add(ViewFilter.ALL);
        for (int i = 0; i < bookTableModel.getRowCount(); i++) {
            Object value = bookTableModel.getValueAt(i, 4);
            if (value != null && !value.toString().trim().isEmpty()) {
                genres.add(value.toString().trim());
            }
        }
        String kept = null;
        if (selected != null && !ViewFilter.ALL.equals(selected.toString())
                && !genres.contains(selected.toString())) {
            kept = selected.toString();
            genres.add(kept);
        }
        suppressViewEvents = true;
        try {
            genreFilterCombo.setModel(new DefaultComboBoxModel<>(genres.toArray(new String[0])));
            if (selected != null && genres.contains(selected.toString())) {
                genreFilterCombo.setSelectedItem(selected);
            }
        } finally {
            suppressViewEvents = false;
        }
        if (kept != null) {
            log.info("Жанр '{}' сохранён в фильтре, хотя книг с ним больше нет", kept);
        }
        log.debug("Список жанров обновлён, вариантов {}", genres.size());
    }

    private void onChangeBookCipher() {
        int viewRow = bookTable.getSelectedRow();
        if (viewRow == -1) {
            log.warn("Смена шифра отклонена: пользователь не выбрал строку в таблице книг");
            JOptionPane.showMessageDialog(frame,
                    "Пожалуйста, выберите книгу в таблице.",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookTable.convertRowIndexToModel(viewRow);
        String oldCipher = (String) bookTableModel.getValueAt(modelRow, 0);

        String input = JOptionPane.showInputDialog(frame,
                "Новый шифр для книги " + oldCipher + ":", oldCipher);
        if (input == null) {
            log.info("Пользователь отменил смену шифра книги {}", oldCipher);
            return;
        }

        String newCipher = input.trim();
        if (newCipher.equals(oldCipher)) {
            log.debug("Смена шифра не выполнена: новый шифр совпадает со старым");
            return;
        }

        try {
            library.changeBookCipher(oldCipher, newCipher);
            refreshBookTable(() -> {
                log.info("Шифр книги изменён пользователем: '{}' -> '{}'", oldCipher, newCipher);
                JOptionPane.showMessageDialog(frame,
                        "Шифр книги успешно изменён на " + newCipher + ".",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            });
        } catch (BookNotFoundException ex) {
            log.warn("Смена шифра невозможна: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Книга не найдена", JOptionPane.WARNING_MESSAGE);
        } catch (InvalidDataException ex) {
            log.warn("Смена шифра отклонена: поле={}, {}", ex.getFieldName(), ex.getMessage());
            JOptionPane.showMessageDialog(frame,
                    "Ошибка валидации: " + ex.getMessage(),
                    "Некорректные данные", JOptionPane.WARNING_MESSAGE);
        } catch (LibraryException ex) {
            log.warn("Смена шифра запрещена правилами: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Ошибка операции", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Непредвиденный сбой при смене шифра книги {}", oldCipher, ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onFilterChanged() {
        if (suppressViewEvents) {
            return;
        }
        if (!ViewFilter.isBoundValid(yearFromField.getText())
                || !ViewFilter.isBoundValid(yearToField.getText())) {
            log.warn("Фильтр по году отклонён: границы '{}' и '{}' должны быть целыми числами",
                    yearFromField.getText(), yearToField.getText());
            JOptionPane.showMessageDialog(frame,
                    "Границы года должны быть целыми числами или пустыми.",
                    "Некорректный фильтр", JOptionPane.WARNING_MESSAGE);
            return;
        }
        applyBookView();
        applyReaderView();
        updateViewCount();
        log.info("Фильтры применены: жанр={}, статус={}, год от {} до {}, читатели={}",
                genreFilterCombo.getSelectedItem(), statusFilterCombo.getSelectedItem(),
                yearFromField.getText(), yearToField.getText(),
                borrowedFilterCombo.getSelectedItem());
    }

    private void applyBookView() {
        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();
        filters.add(bookColumnFilter());
        if (scopeCombo.getSelectedIndex() == 0) {
            RowFilter<DefaultTableModel, Integer> search = currentSearchFilter(true);
            if (search != null) {
                filters.add(search);
            }
        }
        bookSorter.setRowFilter(RowFilter.andFilter(filters));
        log.debug("Фильтр книг применён, видно {} из {}",
                bookSorter.getViewRowCount(), bookTableModel.getRowCount());
    }

    private void applyReaderView() {
        List<RowFilter<DefaultTableModel, Integer>> filters = new ArrayList<>();
        filters.add(readerColumnFilter());
        if (scopeCombo.getSelectedIndex() == 1) {
            RowFilter<DefaultTableModel, Integer> search = currentSearchFilter(false);
            if (search != null) {
                filters.add(search);
            }
        }
        readerSorter.setRowFilter(RowFilter.andFilter(filters));
        log.debug("Фильтр читателей применён, видно {} из {}",
                readerSorter.getViewRowCount(), readerTableModel.getRowCount());
    }

    private RowFilter<DefaultTableModel, Integer> bookColumnFilter() {
        final String genre = (String) genreFilterCombo.getSelectedItem();
        final String availability = (String) statusFilterCombo.getSelectedItem();
        final Integer from = ViewFilter.parseBound(yearFromField.getText());
        final Integer to = ViewFilter.parseBound(yearToField.getText());

        return new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                Object genreValue = entry.getValue(4);
                Object yearValue = entry.getValue(3);
                Object freeValue = entry.getValue(5);
                Object totalValue = entry.getValue(6);
                int year = yearValue instanceof Integer ? (Integer) yearValue : 0;
                int free = freeValue instanceof Integer ? (Integer) freeValue : 0;
                int total = totalValue instanceof Integer ? (Integer) totalValue : 0;
                return ViewFilter.matchesGenre(genreValue == null ? null : genreValue.toString(), genre)
                        && ViewFilter.matchesAvailability(free, total, availability)
                        && ViewFilter.matchesYearRange(year, from, to);
            }
        };
    }

    private RowFilter<DefaultTableModel, Integer> readerColumnFilter() {
        final String state = (String) borrowedFilterCombo.getSelectedItem();
        return new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                Object value = entry.getValue(3);
                int count = value instanceof Integer ? (Integer) value : 0;
                return ViewFilter.matchesBorrowedState(count, state);
            }
        };
    }

    private RowFilter<DefaultTableModel, Integer> currentSearchFilter(boolean books) {
        final String query = searchField.getText().trim();
        if (query.isEmpty()) {
            return null;
        }
        final String field = (String) fieldCombo.getSelectedItem();
        final int column = columnIndex(field, books);
        if (column < 0) {
            return null;
        }
        final boolean numeric = isNumericField(field);
        return new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                if (numeric) {
                    Object value = entry.getValue(column);
                    return value instanceof Integer
                            && SearchUtils.matchesNumber((Integer) value, query);
                }
                return SearchUtils.matchesText(entry.getStringValue(column), query);
            }
        };
    }

    private void updateQuerySummary(int shown, int total) {
        if (queryPanel == null) {
            return;
        }
        boolean books = scopeCombo.getSelectedIndex() == 0;
        List<String> parts = new ArrayList<>();

        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            parts.add("«" + query + "» · " + fieldCombo.getSelectedItem());
        }
        if (!ViewFilter.ALL.equals(genreFilterCombo.getSelectedItem())) {
            parts.add("Жанр: " + genreFilterCombo.getSelectedItem());
        }
        if (!ViewFilter.ALL.equals(statusFilterCombo.getSelectedItem())) {
            parts.add("Наличие: " + statusFilterCombo.getSelectedItem());
        }
        String from = yearFromField.getText().trim();
        String to = yearToField.getText().trim();
        if (!from.isEmpty() || !to.isEmpty()) {
            parts.add("Год: " + (from.isEmpty() ? "…" : from) + "—" + (to.isEmpty() ? "…" : to));
        }
        if (!ViewFilter.ALL.equals(borrowedFilterCombo.getSelectedItem())) {
            parts.add("Читатели: " + borrowedFilterCombo.getSelectedItem());
        }

        TableRowSorter<DefaultTableModel> sorter = books ? bookSorter : readerSorter;
        List<? extends RowSorter.SortKey> keys = sorter.getSortKeys();
        if (!keys.isEmpty()) {
            RowSorter.SortKey key = keys.get(0);
            String column = books
                    ? bookTableModel.getColumnName(key.getColumn())
                    : readerTableModel.getColumnName(key.getColumn());
            parts.add("Сортировка: " + column
                    + (key.getSortOrder() == SortOrder.ASCENDING ? " ↑" : " ↓"));
        }

        String head = (books ? "Книги " : "Читатели ") + shown + "/" + total;
        queryPanel.setSummary(parts.isEmpty()
                ? head + " · без условий"
                : head + " · " + String.join(" · ", parts));
        queryPanel.setClearVisible(!parts.isEmpty());
    }

    private void onResetAll() {
        suppressViewEvents = true;
        genreFilterCombo.setSelectedItem(ViewFilter.ALL);
        statusFilterCombo.setSelectedItem(ViewFilter.ALL);
        borrowedFilterCombo.setSelectedItem(ViewFilter.ALL);
        yearFromField.setText("");
        yearToField.setText("");
        searchField.setText("");
        suppressViewEvents = false;
        bookSorter.setSortKeys(null);
        readerSorter.setSortKeys(null);
        applyBookView();
        applyReaderView();
        updateViewCount();
        log.info("Сброшены поиск, фильтры и сортировка");
    }

    private void updateViewCount() {
        boolean books = scopeCombo.getSelectedIndex() == 0;
        int shown = books ? bookSorter.getViewRowCount() : readerSorter.getViewRowCount();
        int total = books ? bookTableModel.getRowCount() : readerTableModel.getRowCount();
        setStatus((books ? "Книг показано: " : "Читателей показано: ") + shown + " из " + total, false);
        updateQuerySummary(shown, total);
    }

    private void onResetFilters() {
        suppressViewEvents = true;
        genreFilterCombo.setSelectedItem(ViewFilter.ALL);
        statusFilterCombo.setSelectedItem(ViewFilter.ALL);
        borrowedFilterCombo.setSelectedItem(ViewFilter.ALL);
        yearFromField.setText("");
        yearToField.setText("");
        searchField.setText("");
        suppressViewEvents = false;
        applyBookView();
        applyReaderView();
        updateViewCount();
        log.info("Фильтры и поиск сброшены");
    }

    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));

        genreFilterCombo = new JComboBox<>(new String[]{ViewFilter.ALL});
        statusFilterCombo = new JComboBox<>(new String[]{
                ViewFilter.ALL, ViewFilter.HAS_FREE, ViewFilter.ALL_ISSUED});
        borrowedFilterCombo = new JComboBox<>(new String[]{
                ViewFilter.ALL, ViewFilter.WITH_BOOKS, ViewFilter.WITHOUT_BOOKS});
        yearFromField = new JTextField(4);
        yearToField = new JTextField(4);

        JPanel yearPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        yearPanel.setOpaque(false);
        yearPanel.add(yearFromField);
        yearPanel.add(mutedLabel("—"));
        yearPanel.add(yearToField);

        JButton resetFiltersButton = new JButton("Сбросить фильтры");

        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 0, 3, 10);

        c.gridy = 0;
        c.gridx = 0;
        panel.add(mutedLabel("Жанр"), c);
        c.gridx = 1;
        panel.add(genreFilterCombo, c);
        c.gridx = 2;
        panel.add(mutedLabel("Наличие"), c);
        c.gridx = 3;
        panel.add(statusFilterCombo, c);

        c.gridy = 1;
        c.gridx = 0;
        panel.add(mutedLabel("Год"), c);
        c.gridx = 1;
        panel.add(yearPanel, c);
        c.gridx = 2;
        panel.add(mutedLabel("Читатели"), c);
        c.gridx = 3;
        panel.add(borrowedFilterCombo, c);

        c.gridy = 2;
        c.gridx = 1;
        c.insets = new Insets(3, 0, 3, 0);
        panel.add(resetFiltersButton, c);

        genreFilterCombo.addActionListener(e -> onFilterChanged());
        statusFilterCombo.addActionListener(e -> onFilterChanged());
        borrowedFilterCombo.addActionListener(e -> onFilterChanged());
        yearFromField.addActionListener(e -> onFilterChanged());
        yearToField.addActionListener(e -> onFilterChanged());
        resetFiltersButton.addActionListener(e -> onResetFilters());

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    private void initTables() {
        bookTableModel = new ReadOnlyTableModel(
                new String[]{"Шифр", "Название", "Автор", "Год", "Жанр", "Свободно", "Всего"},
                new Class<?>[]{String.class, String.class, String.class,
                        Integer.class, String.class, Integer.class, Integer.class});
        bookTable = new JTable(bookTableModel);
        bookTable.setAutoCreateRowSorter(false);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setRowHeight(22);
        bookSorter = new TableRowSorter<>(bookTableModel);
        bookTable.setRowSorter(bookSorter);

        readerTableModel = new ReadOnlyTableModel(
                new String[]{"Номер билета", "Имя", "Фамилия", "Книг на руках"},
                new Class<?>[]{String.class, String.class, String.class, Integer.class});
        readerTable = new JTable(readerTableModel);
        readerTable.setAutoCreateRowSorter(false);
        readerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        readerTable.setRowHeight(22);
        readerSorter = new TableRowSorter<>(readerTableModel);
        readerTable.setRowSorter(readerSorter);

        log.debug("Таблицы и сортировщики созданы");
    }

    private void onSearch() {
        String query = searchField.getText().trim();
        boolean books = scopeCombo.getSelectedIndex() == 0;
        String field = (String) fieldCombo.getSelectedItem();
        log.debug("Поиск: область={}, поле={}, запрос='{}'",
                scopeCombo.getSelectedItem(), field, query);

        if (isNumericField(field) && !query.isEmpty() && !SearchUtils.isNumericQueryValid(query)) {
            log.warn("Поиск отклонён: запрос '{}' не является числом или сравнением", query);
            JOptionPane.showMessageDialog(frame,
                    "Для поля \"" + field + "\" введите число или сравнение: 2025, >2000, <=1900.",
                    "Некорректный запрос", JOptionPane.WARNING_MESSAGE);
            return;
        }

        applyBookView();
        applyReaderView();
        updateViewCount();

        int shown = books ? bookSorter.getViewRowCount() : readerSorter.getViewRowCount();
        int total = books ? bookTableModel.getRowCount() : readerTableModel.getRowCount();
        log.info("Поиск {}: поле={}, запрос='{}', найдено {} из {}",
                books ? "книг" : "читателей", field, query, shown, total);
        if (shown == 0 && !query.isEmpty()) {
            log.warn("Поиск не дал результатов: поле={}, запрос='{}'", field, query);
        }
    }

    private void onResetSearch() {
        searchField.setText("");
        applyBookView();
        applyReaderView();
        updateViewCount();
        log.info("Поиск сброшен, фильтры сохранены");
    }

    private void refreshBookTable(Runnable onDone) {
        setStatus("Загрузка книг...", true);
        SwingWorker<List<Book>, Void> worker = new SwingWorker<List<Book>, Void>() {
            @Override
            protected List<Book> doInBackground() {
                return library.getAllBooks();
            }

            @Override
            protected void done() {
                try {
                    List<Book> books = get();
                    bookTableModel.setRowCount(0);
                    for (Book book : books) {
                        bookTableModel.addRow(new Object[]{
                                book.getCipher(), book.getTitle(), book.getAuthor(),
                                book.getYear(), book.getGenre(),
                                book.getAvailableCopies(), book.getTotalCopies()
                        });
                    }
                    refreshGenreFilter();
                    applyBookView();
                    updateViewCount();
                    log.info("Таблица книг обновлена, загружено записей {}", books.size());
                    if (onDone != null) {
                        onDone.run();
                    }
                } catch (Exception ex) {
                    log.error("Не удалось загрузить список книг", ex);
                    setStatus("Ошибка загрузки книг", false);
                    JOptionPane.showMessageDialog(frame,
                            "Ошибка загрузки книг: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        executorService.execute(worker);
    }

    private void refreshBookTable() {
        refreshBookTable(null);
    }


    private void refreshReaderTable(Runnable onDone) {
        setStatus("Загрузка читателей...", true);
        SwingWorker<List<Reader>, Void> worker = new SwingWorker<List<Reader>, Void>() {
            @Override
            protected List<Reader> doInBackground() {
                return library.getAllReaders();
            }

            @Override
            protected void done() {
                try {
                    List<Reader> readers = get();
                    readerTableModel.setRowCount(0);
                    for (Reader reader : readers) {
                        readerTableModel.addRow(new Object[]{
                                reader.getStudentCardNumber(), reader.getName(),
                                reader.getSurname(), reader.getBorrowedCount()
                        });
                    }
                    applyReaderView();
                    updateViewCount();
                    log.info("Таблица читателей обновлена, загружено записей {}", readers.size());
                    if (onDone != null) {
                        onDone.run();
                    }
                } catch (Exception ex) {
                    log.error("Не удалось загрузить список читателей", ex);
                    setStatus("Ошибка загрузки читателей", false);
                    JOptionPane.showMessageDialog(frame,
                            "Ошибка загрузки читателей: " + ex.getMessage(),
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        executorService.execute(worker);
    }

    private void refreshReaderTable() {
        refreshReaderTable(null);
    }

    private void onGenerateReport() {
        String[] types = {"По книгам", "По читателям", "Полный отчёт"};
        String reportType = (String) JOptionPane.showInputDialog(frame,
                "Какой отчёт сформировать?", "Тип отчёта",
                JOptionPane.QUESTION_MESSAGE, null, types, types[2]);
        if (reportType == null) {
            log.info("Пользователь отменил формирование отчёта");
            return;
        }

        String[] formats = {"PDF", "HTML"};
        String format = (String) JOptionPane.showInputDialog(frame,
                "В каком формате сохранить?", "Формат отчёта",
                JOptionPane.QUESTION_MESSAGE, null, formats, formats[0]);
        if (format == null) {
            log.info("Пользователь отменил выбор формата отчёта");
            return;
        }

        boolean pdf = "PDF".equals(format);
        String extension = pdf ? ".pdf" : ".html";

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить отчёт в формате " + format);
        chooser.setSelectedFile(new File("library_report" + extension));
        chooser.setFileFilter(pdf
                ? new FileNameExtensionFilter("PDF-документы", "pdf")
                : new FileNameExtensionFilter("HTML-страницы", "html", "htm"));
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            log.info("Пользователь отменил сохранение отчёта");
            return;
        }

        String path = chooser.getSelectedFile().getAbsolutePath();
        String lower = path.toLowerCase();
        if (lower.endsWith(".pdf") || lower.endsWith(".html") || lower.endsWith(".htm")) {
            path = path.substring(0, path.lastIndexOf('.'));
        }
        File target = new File(path + extension);

        try {
            List<Book> books = library.getAllBooks();
            List<Reader> readers = library.getAllReaders();

            int total = 0;
            int free = 0;
            int issued = 0;
            for (Book book : books) {
                total += book.getTotalCopies();
                free += book.getAvailableCopies();
                issued += book.getIssuedCopies();
            }
            int withBooks = 0;
            int borrowed = 0;
            for (Reader reader : readers) {
                int count = reader.getBorrowedCount();
                borrowed += count;
                if (count > 0) {
                    withBooks++;
                }
            }
            int percent = total == 0 ? 0 : (int) Math.round(issued * 100.0 / total);
            LibraryStatistics stats = new LibraryStatistics(books, readers);
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("LibraryName", library.getName());
            parameters.put("GeneratedAt",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
            parameters.put("Titles", stats.getTitles());
            parameters.put("TotalCopies", stats.getTotalCopies());
            parameters.put("AvailableCopies", stats.getAvailableCopies());
            parameters.put("IssuedCopies", stats.getIssuedCopies());
            parameters.put("IssuedPercent", stats.getIssuedPercent());
            parameters.put("ReadersCount", stats.getReadersCount());
            parameters.put("ReadersWithBooks", stats.getReadersWithBooks());
            parameters.put("BorrowedByReaders", stats.getBorrowedByReaders());
            parameters.put("BooksDataSource", new JRBeanCollectionDataSource(books));
            parameters.put("ReadersDataSource", new JRBeanCollectionDataSource(readers));
            parameters.put("BooksSubreport", compileTemplate("/reports/books_subreport.jrxml"));
            parameters.put("ReadersSubreport", compileTemplate("/reports/readers_subreport.jrxml"));

            String template;
            if ("По книгам".equals(reportType)) {
                template = "/reports/library_report.jrxml";
            } else if ("По читателям".equals(reportType)) {
                template = "/reports/readers_report.jrxml";
            } else {
                template = "/reports/full_report.jrxml";
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(
                    compileTemplate(template), parameters, new JREmptyDataSource(1));

            if (pdf) {
                JasperExportManager.exportReportToPdfFile(jasperPrint, target.getAbsolutePath());
            } else {
                HtmlExporter exporter = new HtmlExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleHtmlExporterOutput(target));
                SimpleHtmlReportConfiguration configuration = new SimpleHtmlReportConfiguration();
                configuration.setRemoveEmptySpaceBetweenRows(true);
                configuration.setWhitePageBackground(false);
                exporter.setConfiguration(configuration);
                exporter.exportReport();
            }

            log.info("Отчёт '{}' сохранён в формате {}: {}", reportType, format, target.getAbsolutePath());
            setStatus("Отчёт сохранён: " + target.getName(), false);
            JOptionPane.showMessageDialog(frame,
                    "Отчёт сохранён:\n" + target.getAbsolutePath(),
                    "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            log.error("Сбой построения отчёта '{}' в формате {}", reportType, format, ex);
            setStatus("Ошибка построения отчёта", false);
            JOptionPane.showMessageDialog(frame,
                    "Ошибка построения отчёта: " + ex.getMessage(),
                    "Ошибка отчёта", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JasperReport compileTemplate(String resourcePath) throws JRException, IOException {
        InputStream stream = getClass().getResourceAsStream(resourcePath);
        if (stream == null) {
            File file = new File("src/main/resources" + resourcePath);
            if (!file.exists()) {
                throw new JRException("Шаблон отчёта не найден: " + resourcePath);
            }
            stream = new FileInputStream(file);
        }
        return JasperCompileManager.compileReport(stream);
    }

    private static final class CatalogSnapshot {

        final List<Book> books;
        final List<Reader> readers;

        CatalogSnapshot(List<Book> books, List<Reader> readers) {
            this.books = books;
            this.readers = readers;
        }
    }

    private void onShowReaderBooks() {
        int viewRow = readerTable.getSelectedRow();
        if (viewRow == -1) {
            log.warn("Просмотр книг отклонён: пользователь не выбрал строку в таблице читателей");
            JOptionPane.showMessageDialog(frame,
                    "Пожалуйста, выберите читателя в таблице.",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = readerTable.convertRowIndexToModel(viewRow);
        String cardNumber = (String) readerTableModel.getValueAt(modelRow, 0);
        String name = (String) readerTableModel.getValueAt(modelRow, 1);
        String surname = (String) readerTableModel.getValueAt(modelRow, 2);
        log.info("Пользователь запросил книги читателя {}", cardNumber);

        try {
            List<Book> books = library.getReaderBooks(cardNumber);
            ReaderBooksDialog dialog = new ReaderBooksDialog(
                    frame, cardNumber, surname + " " + name, books);
            dialog.setVisible(true);
        } catch (ReaderNotFoundException ex) {
            log.warn("Просмотр книг невозможен: {}", ex.getMessage());
            JOptionPane.showMessageDialog(frame, ex.getMessage(),
                    "Читатель не найден", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            log.error("Сбой при получении книг читателя {}", cardNumber, ex);
            JOptionPane.showMessageDialog(frame,
                    "Неожиданная ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryApp().show());
    }
}