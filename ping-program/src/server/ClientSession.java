package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Сеанс обслуживания одного клиента (модель серверной части).
 * Читает строки "PING <номер>" и отвечает строкой "PONG <номер>".
 * После отключения клиента освобождает сервер через обратный вызов.
 */
public class ClientSession implements Runnable {

    private final Socket socket;
    private final ServerLog log;
    private final Runnable onFinished;

    public ClientSession(Socket socket, ServerLog log, Runnable onFinished) {
        this.socket = socket;
        this.log = log;
        this.onFinished = onFinished;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(
                     s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                     s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("PING")) {
                    out.println("PONG " + line.substring("PING".length()));
                    log.write("Получен запрос от клиента: " + line.trim());
                }
            }
        } catch (IOException e) {
            log.write("Ошибка обмена с клиентом: " + e.getMessage());
        }
        System.out.println("Клиент отключился, сервер ожидает подключения");
        log.write("Клиент отключился: "
                + socket.getRemoteSocketAddress());
        onFinished.run();
    }
}
