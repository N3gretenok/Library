package library.app.models;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class LibraryStatistics {

    private static final Logger log = LogManager.getLogger(LibraryStatistics.class);

    private final int titles;
    private final int totalCopies;
    private final int availableCopies;
    private final int issuedCopies;
    private final int readersCount;
    private final int readersWithBooks;
    private final int borrowedByReaders;

    public LibraryStatistics(List<Book> books, List<Reader> readers) {
        int titleCount = 0;
        int total = 0;
        int free = 0;
        int issued = 0;
        if (books != null) {
            for (Book book : books) {
                titleCount++;
                total += book.getTotalCopies();
                free += book.getAvailableCopies();
                issued += book.getIssuedCopies();
            }
        }

        int readerCount = 0;
        int withBooks = 0;
        int borrowed = 0;
        if (readers != null) {
            for (Reader reader : readers) {
                readerCount++;
                int count = reader.getBorrowedCount();
                borrowed += count;
                if (count > 0) {
                    withBooks++;
                }
            }
        }

        this.titles = titleCount;
        this.totalCopies = total;
        this.availableCopies = free;
        this.issuedCopies = issued;
        this.readersCount = readerCount;
        this.readersWithBooks = withBooks;
        this.borrowedByReaders = borrowed;

        log.info("Статистика собрана: наименований {}, экземпляров {}, свободно {}, выдано {}, читателей {}",
                titles, totalCopies, availableCopies, issuedCopies, readersCount);
        if (!isConsistent()) {
            log.warn("Расхождение данных: по каталогу выдано {} экз., по читателям на руках {} книг",
                    issuedCopies, borrowedByReaders);
        }
    }

    public int getTitles() {
        return titles;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public int getIssuedCopies() {
        return issuedCopies;
    }

    public int getReadersCount() {
        return readersCount;
    }

    public int getReadersWithBooks() {
        return readersWithBooks;
    }

    public int getBorrowedByReaders() {
        return borrowedByReaders;
    }

    public boolean isConsistent() {
        return issuedCopies == borrowedByReaders;
    }

    public int getIssuedPercent() {
        return totalCopies == 0 ? 0 : (int) Math.round(issuedCopies * 100.0 / totalCopies);
    }
}