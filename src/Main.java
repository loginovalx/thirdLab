import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * Главный класс программы.
 * Отвечает за запуск симуляции: ввод параметров,
 * создание лифтов, диспетчера и генерацию заявок.
 */


public class Main {

    public static void main(String[] args) throws InterruptedException {

        // ввод параметров симуляции
        Scanner scanner = new Scanner(System.in);

        int floors;
        int elevatorsCount;
        int totalRequests;

        try {
            System.out.print("Введите количество этажей: ");
            floors = scanner.nextInt();

            System.out.print("Введите количество лифтов: ");
            elevatorsCount = scanner.nextInt();

            System.out.print("Введите количество заявок: ");
            totalRequests = scanner.nextInt();

            // проверка корректности ввода
            if (floors <= 0 || elevatorsCount <= 0 || totalRequests <= 0) {
                System.out.println("Ошибка: все значения должны быть положительными числами");
                return;
            }
        } catch (Exception e) {
            System.out.println("Ошибка: введите целые числа");
            return;
        } finally {
            scanner.close();
        }


        // общая очередь заявок
        BlockingQueue<Request> requestsQueue = new LinkedBlockingQueue<>();

        // счётчик выполненных заявок
        AtomicInteger completedRequests = new AtomicInteger(0);

        // создание и запуск лифтов
        List<Elevator> elevators = new ArrayList<>();
        for (int i = 1; i <= elevatorsCount; i++) {
            Elevator elevator = new Elevator(i, completedRequests);
            elevators.add(elevator);
            elevator.start();
        }

        // запуск диспетчера
        Dispatcher dispatcher = new Dispatcher(requestsQueue, elevators, floors);
        dispatcher.start();

        // генерация заявок
        Random random = new Random();

        for (int i = 0; i < totalRequests; i++) {
            int from = random.nextInt(floors) + 1;
            int to;

            do {
                to = random.nextInt(floors) + 1;
            } while (to == from);

            Direction dir;
            if (to > from) {
                dir = Direction.UP;
            } else {
                dir = Direction.DOWN;
            }

            System.out.println("Поступил вызов: этаж " + from + ", направление " + dir);

            requestsQueue.offer(new Request(from, dir, to));
            Thread.sleep(700);
        }

        // ожидание выполнения всех заявок
        while (completedRequests.get() < totalRequests) {
            Thread.sleep(200);
        }

        System.out.println("Все заявки обслужены");

        //остановка потоков
        dispatcher.interrupt();
        for (Elevator e : elevators) {
            e.interrupt();
        }

        dispatcher.join();
        for (Elevator e : elevators) {
            e.join();
        }

        System.out.println("Программа завершена");
    }
}
