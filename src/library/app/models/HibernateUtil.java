package library.app.models;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Утилита управления фабрикой сессий Hibernate.
 *
 * <p>Фабрика создаётся лениво при первом обращении, что позволяет запускать
 * модульные тесты без подключённой базы данных.</p>
 *
 * <p>Протоколирование: класс фиксирует жизненный цикл фабрики сессий.
 * Отказ инициализации записывается с уровнем FATAL, поскольку без фабрики
 * приложение не может работать с каталогом книг и списком читателей.</p>
 *
 * @author [Фамилия И.О.]
 * @version 1.0
 */
public class HibernateUtil {

    /** Регистратор сообщений класса HibernateUtil. */
    private static final Logger log = LogManager.getLogger(HibernateUtil.class);

    /** Фабрика сессий; {@code null} до первого обращения. */
    private static SessionFactory sessionFactory;

    /**
     * Возвращает фабрику сессий, создавая её при первом вызове.
     *
     * <p>Смысл выводимой информации:</p>
     * <ul>
     *   <li>DEBUG — зафиксирован факт начала инициализации фабрики;</li>
     *   <li>INFO — фабрика успешно создана, работа с БД возможна;</li>
     *   <li>FATAL — инициализация невозможна, в протокол попадает стек вызовов.</li>
     * </ul>
     *
     * @return фабрика сессий Hibernate
     * @throws ExceptionInInitializerError если конфигурация Hibernate некорректна
     */
    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            log.debug("SessionFactory отсутствует, начинается инициализация");
            try {
                sessionFactory = new Configuration().configure().buildSessionFactory();
                log.info("SessionFactory успешно создана");
            } catch (Throwable ex) {
                log.fatal("Не удалось создать SessionFactory, работа с БД невозможна", ex);
                throw new ExceptionInInitializerError(ex);
            }
        }
        return sessionFactory;
    }

    /**
     * Закрывает фабрику сессий и освобождает пул соединений с БД.
     *
     * <p>Смысл выводимой информации: INFO — подтверждение корректного
     * освобождения ресурсов при завершении работы приложения.</p>
     */
    public static synchronized void shutdown() {
        if (sessionFactory != null) {
            log.info("Закрытие SessionFactory");
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}