package library.app.models;

import library.app.exceptions.BookAlreadyIssuedException;
import library.app.exceptions.BookNotFoundException;
import library.app.exceptions.InvalidDataException;
import library.app.exceptions.LibraryException;
import library.app.exceptions.MaxBooksExceededException;
import library.app.exceptions.ReaderNotFoundException;
import library.app.gui.BookValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.ArrayList;

public class Library {

    private static final Logger log = LogManager.getLogger(Library.class);

    private final String name;

    public Library(String name) {
        this.name = name;
        log.info("Создан объект библиотеки '{}'", name);
    }

    public String getName() {
        return name;
    }

    public void addBook(Book book) throws InvalidDataException {
        log.debug("Добавление книги: начата проверка данных");
        BookValidator.validateBook(book);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book existing = findBookByCipher(session, book.getCipher());
            if (existing != null) {
                if (!existing.matchesDescription(book)) {
                    log.warn("Добавление отклонено: шифр '{}' закреплён за другой книгой «{}»",
                            book.getCipher(), existing.getTitle());
                    throw new InvalidDataException("cipher",
                            "шифр " + book.getCipher() + " уже закреплён за книгой \""
                                    + existing.getTitle() + "\" (" + existing.getAuthor() + ", "
                                    + existing.getYear() + "). Для пополнения запаса укажите те же "
                                    + "название, автора, год и жанр.");
                }
                if (book.getAvailableCopies() != book.getTotalCopies()) {
                    log.warn("Добавление отклонено: у поставки шифра '{}' выданные экземпляры",
                            book.getCipher());
                    throw new InvalidDataException("availableCopies",
                            "добавляемые экземпляры не могут быть выданы: у новой поставки "
                                    + "все экземпляры должны быть свободны");
                }
                int total = existing.getTotalCopies() + book.getTotalCopies();
                int free = existing.getAvailableCopies() + book.getAvailableCopies();
                existing.setTotalCopies(total);
                existing.setAvailableCopies(free);
                tx.commit();
                log.info("Пополнен запас книги {}: всего экземпляров {}, доступно {}",
                        book.getCipher(), total, free);
            } else {
                session.persist(book);
                tx.commit();
                log.info("Книга добавлена в каталог: шифр={}, название={}, экземпляров {}",
                        book.getCipher(), book.getTitle(), book.getTotalCopies());
            }
        } catch (InvalidDataException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Транзакция откатана при добавлении книги с шифром {}", book.getCipher(), ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после добавления книги");
        }
    }

    public void changeBookCipher(String oldCipher, String newCipher)
            throws BookNotFoundException, InvalidDataException, LibraryException {
        log.debug("Смена шифра книги: старый={}, новый={}", oldCipher, newCipher);

        if (newCipher == null || newCipher.trim().isEmpty()) {
            log.warn("Смена шифра отклонена: новый шифр пуст");
            throw new InvalidDataException("cipher", "новый шифр не может быть пустым");
        }
        if (newCipher.trim().length() < 2) {
            log.warn("Смена шифра отклонена: новый шифр '{}' короче двух символов", newCipher);
            throw new InvalidDataException("cipher", "шифр должен содержать минимум 2 символа");
        }
        String target = newCipher.trim();

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book book = findBookByCipher(session, oldCipher);
            if (book == null) {
                log.warn("Смена шифра отклонена: книга с шифром '{}' не найдена", oldCipher);
                throw new BookNotFoundException(oldCipher);
            }
            if (!target.equals(oldCipher) && findBookByCipher(session, target) != null) {
                log.warn("Смена шифра отклонена: шифр '{}' уже занят другой позицией", target);
                throw new InvalidDataException("cipher",
                        "шифр " + target + " уже занят другой книгой");
            }
            book.setCipher(target);
            tx.commit();
            log.info("Шифр книги изменён: '{}' -> '{}'", oldCipher, target);
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при смене шифра книги {}", oldCipher, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после смены шифра");
        }
    }

    public void removeBook(String cipher) throws BookNotFoundException, LibraryException {
        log.debug("Списание книги: шифр={}", cipher);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book found = findBookByCipher(session, cipher);
            if (found == null) {
                log.warn("Списание отклонено: книга с шифром '{}' не найдена", cipher);
                throw new BookNotFoundException(cipher);
            }
            if (found.getIssuedCopies() > 0) {
                log.warn("Списание отклонено: у книги '{}' на руках {} экз. из {}",
                        cipher, found.getIssuedCopies(), found.getTotalCopies());
                throw new LibraryException("Нельзя списать книгу \"" + found.getTitle()
                        + "\": у читателей на руках " + found.getIssuedCopies()
                        + " экз. из " + found.getTotalCopies() + ". Сначала примите возвраты.");
            }
            int copies = found.getTotalCopies();
            session.remove(found);
            tx.commit();
            log.info("Книга списана из каталога: шифр={}, экземпляров={}", cipher, copies);
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при списании книги {}", cipher, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после списания книги");
        }
    }

    public void removeBookCopy(String cipher) throws BookNotFoundException, LibraryException {
        log.debug("Списание одного экземпляра книги: шифр={}", cipher);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book found = findBookByCipher(session, cipher);
            if (found == null) {
                log.warn("Списание экземпляра отклонено: книга с шифром '{}' не найдена", cipher);
                throw new BookNotFoundException(cipher);
            }
            if (found.getAvailableCopies() <= 0) {
                log.warn("Списание экземпляра отклонено: у книги '{}' свободных экземпляров нет", cipher);
                throw new LibraryException("Нельзя списать экземпляр книги \"" + found.getTitle()
                        + "\": свободных экземпляров нет, все " + found.getTotalCopies()
                        + " находятся у читателей.");
            }

            int total = found.getTotalCopies() - 1;
            int free = found.getAvailableCopies() - 1;

            if (total == 0) {
                session.remove(found);
                tx.commit();
                log.info("Списан последний экземпляр, позиция удалена из каталога: шифр={}", cipher);
            } else {
                found.setTotalCopies(total);
                found.setAvailableCopies(free);
                tx.commit();
                log.info("Списан экземпляр книги {}: осталось {} экз., свободно {}", cipher, total, free);
            }
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при списании экземпляра книги {}", cipher, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после списания экземпляра");
        }
    }

    public void issueBook(String cipher, String studentCardNumber)
            throws BookNotFoundException, ReaderNotFoundException,
            BookAlreadyIssuedException, MaxBooksExceededException, LibraryException {
        log.debug("Выдача книги: шифр={}, билет={}", cipher, studentCardNumber);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book book = findBookByCipher(session, cipher);
            if (book == null) {
                log.warn("Выдача отклонена: книга с шифром '{}' не найдена", cipher);
                throw new BookNotFoundException(cipher);
            }

            Reader reader = findReaderByCard(session, studentCardNumber);
            if (reader == null) {
                log.warn("Выдача отклонена: читатель с билетом '{}' не найден", studentCardNumber);
                throw new ReaderNotFoundException(studentCardNumber);
            }
            if (!book.isAvailable()) {
                log.warn("Выдача отклонена: у книги '{}' нет свободных экземпляров (всего {})",
                        cipher, book.getTotalCopies());
                throw new BookAlreadyIssuedException(cipher);
            }
            if (!reader.canBorrowMore()) {
                log.warn("Выдача отклонена: у читателя '{}' достигнут лимит книг ({} из {})",
                        studentCardNumber, reader.getBorrowedCount(), Reader.MAX_BOOKS);
                throw new MaxBooksExceededException(reader.getBorrowedCount(), Reader.MAX_BOOKS);
            }

            book.issueCopy();
            reader.addBook(book);
            session.merge(book);
            session.merge(reader);
            tx.commit();
            log.info("Книга выдана: шифр={}, билет={}, свободно {} из {}",
                    cipher, studentCardNumber, book.getAvailableCopies(), book.getTotalCopies());
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при выдаче книги {}", cipher, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после выдачи книги");
        }
    }

    public void returnBook(String cipher, String studentCardNumber)
            throws BookNotFoundException, ReaderNotFoundException, LibraryException {
        log.debug("Возврат книги: шифр={}, билет={}", cipher, studentCardNumber);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Book catalogBook = findBookByCipher(session, cipher);
            if (catalogBook == null) {
                log.warn("Возврат отклонён: книга с шифром '{}' не найдена", cipher);
                throw new BookNotFoundException(cipher);
            }

            Reader reader = findReaderByCard(session, studentCardNumber);
            if (reader == null) {
                log.warn("Возврат отклонён: читатель с билетом '{}' не найден", studentCardNumber);
                throw new ReaderNotFoundException(studentCardNumber);
            }

            Book held = null;
            for (Book b : reader.getBorrowedBooks()) {
                if (b.getCipher().equals(cipher)) {
                    held = b;
                    break;
                }
            }
            if (held == null) {
                log.warn("Возврат отклонён: книга '{}' не закреплена за читателем '{}'",
                        cipher, studentCardNumber);
                throw new LibraryException("У этого читателя нет данной книги.");
            }

            held.returnCopy();
            reader.removeBook(held);
            session.merge(held);
            session.merge(reader);
            tx.commit();
            log.info("Книга возвращена: шифр={}, билет={}, свободно {} из {}",
                    cipher, studentCardNumber, held.getAvailableCopies(), held.getTotalCopies());
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при возврате книги {}", cipher, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после возврата книги");
        }
    }

    public void addReader(Reader reader) throws InvalidDataException {
        log.debug("Регистрация читателя: начата проверка данных");
        BookValidator.validateReader(reader);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Reader existing = session.get(Reader.class, reader.getStudentCardNumber());
            if (existing != null) {
                log.warn("Регистрация отклонена: билет '{}' уже занят",
                        reader.getStudentCardNumber());
                throw new InvalidDataException("studentCardNumber",
                        "читатель с номером билета \"" + reader.getStudentCardNumber()
                                + "\" уже существует");
            }
            session.persist(reader);
            tx.commit();
            log.info("Читатель зарегистрирован: билет={}, {} {}",
                    reader.getStudentCardNumber(), reader.getSurname(), reader.getName());
        } catch (InvalidDataException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при регистрации читателя {}",
                    reader.getStudentCardNumber(), ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после регистрации читателя");
        }
    }

    public void removeReader(String studentCardNumber)
            throws ReaderNotFoundException, LibraryException {
        log.debug("Удаление читателя: билет={}", studentCardNumber);

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        try {
            Reader reader = session.get(Reader.class, studentCardNumber);
            if (reader == null) {
                log.warn("Удаление отклонено: читатель с билетом '{}' не найден", studentCardNumber);
                throw new ReaderNotFoundException(studentCardNumber);
            }
            if (!reader.getBorrowedBooks().isEmpty()) {
                log.warn("Удаление отклонено: у читателя '{}' книг на руках {}",
                        studentCardNumber, reader.getBorrowedCount());
                throw new LibraryException("Нельзя удалить читателя: у него на руках "
                        + reader.getBorrowedCount() + " книг. Сначала примите возвраты.");
            }
            session.remove(reader);
            tx.commit();
            log.info("Читатель удалён: билет={}", studentCardNumber);
        } catch (LibraryException ex) {
            tx.rollback();
            throw ex;
        } catch (RuntimeException ex) {
            tx.rollback();
            log.error("Сбой транзакции при удалении читателя {}", studentCardNumber, ex);
            throw ex;
        } finally {
            session.close();
            log.debug("Сессия закрыта после удаления читателя");
        }
    }

    public List<Book> getAllBooks() {
        log.debug("Запрос списка книг из базы данных");
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            List<Book> books = session.createQuery("FROM Book", Book.class).list();
            log.debug("Из базы данных загружено книг: {}", books.size());
            return books;
        } finally {
            session.close();
        }
    }

    public List<Reader> getAllReaders() {
        log.debug("Запрос списка читателей из базы данных");
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            List<Reader> readers = session.createQuery(
                    "SELECT DISTINCT r FROM Reader r LEFT JOIN FETCH r.borrowedBooks",
                    Reader.class).list();
            log.debug("Из базы данных загружено читателей: {}", readers.size());
            return readers;
        } finally {
            session.close();
        }
    }

    public List<Book> getReaderBooks(String studentCardNumber) throws ReaderNotFoundException {
        log.debug("Запрос книг читателя: билет={}", studentCardNumber);
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Reader reader = session.get(Reader.class, studentCardNumber);
            if (reader == null) {
                log.warn("Читатель с билетом '{}' не найден", studentCardNumber);
                throw new ReaderNotFoundException(studentCardNumber);
            }
            List<Book> books = new ArrayList<>(reader.getBorrowedBooks());
            log.info("У читателя '{}' книг на руках: {}", studentCardNumber, books.size());
            return books;
        } finally {
            session.close();
        }
    }

    private Book findBookByCipher(Session session, String cipher) {
        return session.createQuery("FROM Book b WHERE b.cipher = :cipher", Book.class)
                .setParameter("cipher", cipher)
                .uniqueResult();
    }

    private Reader findReaderByCard(Session session, String card) {
        return session.createQuery("FROM Reader r WHERE r.studentCardNumber = :card", Reader.class)
                .setParameter("card", card)
                .uniqueResult();
    }
}