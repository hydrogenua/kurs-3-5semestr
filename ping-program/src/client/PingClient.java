package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Клиентская часть программы «Пинг с поддержкой одного клиента».
 * Подключается к серверу, отправляет заданное число ping-запросов
 * с заданным интервалом, измеряет время оборота (RTT) каждого
 * запроса и выводит итоговую статистику сеанса.
 */
public class PingClient {

    /** Число запросов по умолчанию. */
    private static final int DEFAULT_COUNT = 4;
    /** Интервал между запросами по умолчанию, мс. */
    private static final int DEFAULT_INTERVAL = 1000;
    /** Время ожидания ответа по умолчанию, мс (одна минута). */
    private static final int DEFAULT_TIMEOUT = 60000;

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Использование: java -jar ping-client.jar "
                    + "<адрес> <порт> [-n число] [-i интервал] [-t таймаут]");
            return;
        }
        String host = args[0];
        int port;
        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: номер порта должен быть целым числом");
            return;
        }
        int count = DEFAULT_COUNT;
        int interval = DEFAULT_INTERVAL;
        int timeout = DEFAULT_TIMEOUT;
        for (int i = 2; i + 1 < args.length; i += 2) {
            try {
                switch (args[i]) {
                    case "-n":
                        count = Integer.parseInt(args[i + 1]);
                        break;
                    case "-i":
                        interval = Integer.parseInt(args[i + 1]);
                        break;
                    case "-t":
                        timeout = Integer.parseInt(args[i + 1]);
                        break;
                    default:
                        System.out.println("Неизвестный параметр: " + args[i]);
                        return;
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: значение параметра "
                        + args[i] + " должно быть целым числом");
                return;
            }
        }

        System.out.println("Пинг " + host + ":" + port + " — " + count
                + " запросов, интервал " + interval + " мс, "
                + "таймаут " + timeout + " мс");

        PingStatistics stats = new PingStatistics();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 3000);
            socket.setSoTimeout(timeout);
            BufferedReader in = new BufferedReader(new InputStreamReader(
                    socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(
                    socket.getOutputStream(), StandardCharsets.UTF_8), true);

            for (int n = 1; n <= count; n++) {
                long start = System.nanoTime();
                out.println("PING " + n);
                stats.addSent();
                String reply;
                try {
                    reply = in.readLine();
                } catch (SocketTimeoutException e) {
                    reply = null;
                }
                if (reply != null && reply.equals("BUSY")) {
                    System.out.println("Сервер занят другим клиентом. "
                            + "Попробуйте подключиться позже.");
                    return;
                }
                if (reply == null) {
                    System.out.println("Запрос №" + n
                            + ": превышен интервал ожидания");
                    stats.addLost();
                } else {
                    double rtt = (System.nanoTime() - start) / 1e6;
                    stats.addReceived(rtt);
                    System.out.println("Ответ от сервера: №" + n + ", время = "
                            + String.format(Locale.US, "%.1f", rtt) + " мс");
                }
                if (n < count && interval > 0) {
                    Thread.sleep(interval);
                }
            }
        } catch (UnknownHostException e) {
            System.out.println("Ошибка: неизвестный адрес " + host);
            return;
        } catch (IOException e) {
            System.out.println("Ошибка соединения с сервером: "
                    + e.getMessage());
            System.out.println("Работа клиента завершена");
            return;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        stats.print();
        System.out.println("Сеанс завершён");
    }
}
