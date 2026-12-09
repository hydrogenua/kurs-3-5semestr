package server;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Журнал событий сервера (хранилище данных проекта).
 * Каждое событие дописывается в текстовый файл с датой и временем.
 * Журнал можно просмотреть любым текстовым редактором.
 */
public class ServerLog {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final String fileName;

    public ServerLog(String fileName) {
        this.fileName = fileName;
    }

    /** Записывает событие в журнал с текущей датой и временем. */
    public synchronized void write(String event) {
        try (PrintWriter out = new PrintWriter(
                new FileWriter(fileName, true))) {
            out.println(TIME.format(LocalDateTime.now()) + "  " + event);
        } catch (IOException e) {
            System.err.println("Ошибка записи в журнал: " + e.getMessage());
        }
    }
}
