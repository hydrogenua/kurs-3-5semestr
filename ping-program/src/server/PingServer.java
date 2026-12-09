package server;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Серверная часть программы «Пинг с поддержкой одного клиента».
 * Слушает указанный порт и обслуживает ровно одного клиента.
 * Второму клиенту сервер отправляет сообщение BUSY и закрывает
 * соединение. Все события записываются в текстовый журнал.
 */
public class PingServer {

    /** Признак того, что сервер в данный момент занят клиентом. */
    private static volatile boolean busy = false;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Использование: java -jar ping-server.jar <порт>");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: номер порта должен быть целым числом");
            return;
        }
        if (port < 1 || port > 65535) {
            System.out.println("Ошибка: номер порта должен быть от 1 до 65535");
            return;
        }

        ServerLog log = new ServerLog("ping-server.log");
        Runtime.getRuntime().addShutdownHook(new Thread(
                () -> log.write("Сервер остановлен")));

        try (ServerSocket server = new ServerSocket(port)) {
            log.write("Сервер запущен на порту " + port);
            System.out.println("Сервер запущен и ожидает подключение "
                    + "на порту " + port);
            System.out.println("Для остановки сервера нажмите Ctrl+C");
            while (true) {
                Socket client = server.accept();
                String address = client.getRemoteSocketAddress().toString();
                if (busy) {
                    rejectClient(client, address, log);
                } else {
                    serveClient(client, address, log);
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());
            log.write("Ошибка сервера: " + e.getMessage());
        }
    }

    /** Обслуживает клиента: помечает сервер занятым и запускает сеанс. */
    private static void serveClient(Socket client, String address,
                                    ServerLog log) {
        busy = true;
        System.out.println("Подключён клиент: " + address);
        log.write("Подключён клиент: " + address);
        Thread session = new Thread(
                new ClientSession(client, log, () -> busy = false));
        session.start();
    }

    /** Отклоняет подключение второго клиента сообщением BUSY. */
    private static void rejectClient(Socket client, String address,
                                     ServerLog log) {
        try (Socket c = client;
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(c.getOutputStream(), "UTF-8"),
                     true)) {
            out.println("BUSY");
        } catch (IOException e) {
            log.write("Ошибка при отказе клиенту " + address + ": "
                    + e.getMessage());
        }
        System.out.println("Отказ в обслуживании: " + address
                + " (сервер занят другим клиентом)");
        log.write("Отказ в обслуживании: " + address
                + " (сервер занят другим клиентом)");
    }
}
