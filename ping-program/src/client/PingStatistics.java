package client;

import java.util.Locale;

/**
 * Статистика сеанса ping (модель клиентской части).
 * Подсчитывает отправленные, полученные и потерянные запросы,
 * а также минимальное, максимальное и среднее время отклика.
 */
public class PingStatistics {

    private int sent;
    private int received;
    private int lost;
    private double minRtt = Double.MAX_VALUE;
    private double maxRtt = Double.MIN_VALUE;
    private double sumRtt;

    /** Регистрирует отправленный запрос. */
    public void addSent() {
        sent++;
    }

    /** Регистрирует полученный ответ и время отклика, мс. */
    public void addReceived(double rttMs) {
        received++;
        sumRtt += rttMs;
        if (rttMs < minRtt) {
            minRtt = rttMs;
        }
        if (rttMs > maxRtt) {
            maxRtt = rttMs;
        }
    }

    /** Регистрирует потерянный запрос. */
    public void addLost() {
        lost++;
    }

    /** Выводит итоговую статистику сеанса в консоль. */
    public void print() {
        System.out.println("--- Итоговая статистика ---");
        System.out.println("Отправлено запросов: " + sent);
        System.out.println("Получено ответов: " + received);
        System.out.println("Потеряно запросов: " + lost);
        System.out.println("Процент потерь: "
                + String.format(Locale.US, "%.1f", lossPercent()) + "%");
        if (received > 0) {
            System.out.println("Минимальное время отклика: "
                    + String.format(Locale.US, "%.1f", minRtt) + " мс");
            System.out.println("Максимальное время отклика: "
                    + String.format(Locale.US, "%.1f", maxRtt) + " мс");
            System.out.println("Среднее время отклика: "
                    + String.format(Locale.US, "%.1f", sumRtt / received)
                    + " мс");
        } else {
            System.out.println("Ответы от сервера не получены — "
                    + "сервер недоступен");
        }
    }

    private double lossPercent() {
        return sent == 0 ? 0.0 : 100.0 * lost / sent;
    }
}
