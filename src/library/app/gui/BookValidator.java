package library.app.gui;

import library.app.exceptions.InvalidDataException;
import library.app.models.Book;
import library.app.models.Reader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BookValidator {

    private static final Logger log = LogManager.getLogger(BookValidator.class);

    public static void validateBook(Book book) throws InvalidDataException {
        log.debug("Начата проверка данных книги");

        if (book == null) {
            log.warn("Проверка книги отклонена: передан пустой объект");
            throw new InvalidDataException("book", "объект книги не может быть null");
        }
        if (book.getCipher() == null || book.getCipher().trim().isEmpty()) {
            log.warn("Проверка книги отклонена: не заполнен шифр");
            throw new InvalidDataException("cipher", "шифр книги не может быть пустым");
        }
        if (book.getCipher().length() < 2) {
            log.warn("Проверка книги отклонена: шифр '{}' короче двух символов", book.getCipher());
            throw new InvalidDataException("cipher", "шифр должен содержать минимум 2 символа");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            log.warn("Проверка книги '{}' отклонена: не заполнено название", book.getCipher());
            throw new InvalidDataException("title", "название книги не может быть пустым");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            log.warn("Проверка книги '{}' отклонена: не заполнен автор", book.getCipher());
            throw new InvalidDataException("author", "автор книги не может быть пустым");
        }
        if (book.getAuthor().chars().noneMatch(Character::isLetter)) {
            log.warn("Проверка книги '{}' отклонена: автор '{}' не содержит букв",
                    book.getCipher(), book.getAuthor());
            throw new InvalidDataException("author", "имя автора должно содержать хотя бы одну букву");
        }
        if (book.getGenre() != null && book.getGenre().chars().anyMatch(Character::isDigit)) {
            log.warn("Проверка книги '{}' отклонена: жанр '{}' содержит цифры",
                    book.getCipher(), book.getGenre());
            throw new InvalidDataException("genre", "название жанра не должно содержать цифр");
        }
        if (book.getTotalCopies() < 1) {
            log.warn("Проверка книги '{}' отклонена: число экземпляров {}",
                    book.getCipher(), book.getTotalCopies());
            throw new InvalidDataException("totalCopies", "число экземпляров должно быть не меньше 1");
        }
        if (book.getAvailableCopies() < 0 || book.getAvailableCopies() > book.getTotalCopies()) {
            log.warn("Проверка книги '{}' отклонена: доступных экземпляров {} при общем числе {}",
                    book.getCipher(), book.getAvailableCopies(), book.getTotalCopies());
            throw new InvalidDataException("availableCopies",
                    "число доступных экземпляров должно быть в диапазоне от 0 до общего числа");
        }
        if (book.getYear() < 1800 || book.getYear() > 2026) {
            log.warn("Проверка книги '{}' отклонена: год {} вне диапазона 1800-2026",
                    book.getCipher(), book.getYear());
            throw new InvalidDataException("year", "год издания должен быть в диапазоне 1800–2026");
        }

        log.debug("Книга '{}' успешно прошла проверку", book.getCipher());
    }

    public static void validateReader(Reader reader) throws InvalidDataException {
        log.debug("Начата проверка данных читателя");

        if (reader == null) {
            log.warn("Проверка читателя отклонена: передан пустой объект");
            throw new InvalidDataException("reader", "объект читателя не может быть null");
        }
        if (reader.getStudentCardNumber() == null || reader.getStudentCardNumber().trim().isEmpty()) {
            log.warn("Проверка читателя отклонена: не заполнен номер билета");
            throw new InvalidDataException("studentCardNumber", "номер билета не может быть пустым");
        }
        if (reader.getStudentCardNumber().length() < 3) {
            log.warn("Проверка читателя отклонена: билет '{}' короче трёх символов",
                    reader.getStudentCardNumber());
            throw new InvalidDataException("studentCardNumber",
                    "номер билета должен содержать минимум 3 символа");
        }
        if (!reader.getStudentCardNumber().matches("[0-9]+")) {
            log.warn("Проверка читателя отклонена: билет '{}' содержит не только цифры",
                    reader.getStudentCardNumber());
            throw new InvalidDataException("studentCardNumber",
                    "номер билета должен состоять только из цифр");
        }
        if (reader.getName() == null || reader.getName().trim().isEmpty()) {
            log.warn("Проверка читателя '{}' отклонена: не заполнено имя",
                    reader.getStudentCardNumber());
            throw new InvalidDataException("name", "имя читателя не может быть пустым");
        }
        if (reader.getSurname() == null || reader.getSurname().trim().isEmpty()) {
            log.warn("Проверка читателя '{}' отклонена: не заполнена фамилия",
                    reader.getStudentCardNumber());
            throw new InvalidDataException("surname", "фамилия читателя не может быть пустой");
        }
        if (reader.getName().length() < 2 || reader.getSurname().length() < 2) {
            log.warn("Проверка читателя '{}' отклонена: имя или фамилия короче двух символов",
                    reader.getStudentCardNumber());
            throw new InvalidDataException("name", "имя и фамилия должны содержать минимум 2 символа");
        }

        log.debug("Читатель '{}' успешно прошёл проверку", reader.getStudentCardNumber());
    }
}