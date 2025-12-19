import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Класс Elevator моделирует работу одного лифта.
 * Каждый лифт работает в отдельном потоке,
 * обрабатывает запросы и перемещается между этажами.
 */

public class Elevator extends Thread {

    private final int id;
    private final AtomicInteger doneCount;

    // текущее состояние лифта
    private volatile int floor;
    private volatile Status status;
    private volatile Direction direction;

    // очередь запросов от диспетчера
    private final BlockingQueue<Request> requests;

    // этажи, выбранные пассажиром внутри лифта
    private final BlockingQueue<Integer> insideQueue;

    public Elevator(int id, AtomicInteger doneCount) {
        this.id = id;
        this.doneCount = doneCount;

        floor = 1;
        status = Status.HOLD;
        direction = Direction.NULL;

        requests = new LinkedBlockingQueue<>();
        insideQueue = new LinkedBlockingQueue<>();
    }

    // добавление нового запроса лифту
    public void addRequest(Request request) {
        requests.offer(request);
    }

    public int getElevatorId() {
        return id;
    }

    public int getPendingTasks() {
        return requests.size();
    }

    public int getCurrentFloor() {
        return floor;
    }

    public Status getStatus() {
        return status;
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                Request request = requests.take();

                System.out.println("Лифт " + id + " получил запрос на этаж " + request.getFromFloor() + ", направление " + request.getDirection());

                // подъезд к этажу вызова
                moveTo(request.getFromFloor());
                openDoors();

                // пассажир выбирает этаж
                insideQueue.offer(request.getToFloor());
                System.out.println("Лифт " + id + ": выбран этаж " + request.getToFloor());

                // обслуживание всех внутренних целей
                Integer nextFloor;
                while ((nextFloor = insideQueue.poll()) != null) {
                    moveTo(nextFloor);
                    openDoors();
                }

                status = Status.HOLD;
                direction = Direction.NULL;
                doneCount.incrementAndGet();

                System.out.println("Лифт " + id + " свободен");
            }
        } catch (InterruptedException e) {
            interrupt();
        }

    }

    // движение лифта к указанному этажу
    private void moveTo(int targetFloor) throws InterruptedException {
        if (targetFloor == floor) {
            System.out.println("Лифт " + id + " уже на этаже " + floor);
            status = Status.HOLD;
            direction = Direction.NULL;
            return;
        }

        status = Status.MOVE;

        if (targetFloor > floor) {
            direction = Direction.UP;
        } else {
            direction = Direction.DOWN;
        }

        // движение между этажами
        while (floor != targetFloor) {
            Thread.sleep(500);

            if (direction == Direction.UP) {
                floor++;
            } else {
                floor--;
            }

            if (floor != targetFloor) {
                System.out.println("Лифт " + id + " проезжает этаж " + floor);
            }


        }

        System.out.println("Лифт " + id + " прибыл на этаж " + floor);
        status = Status.HOLD;
    }

    // открытие и закрытие дверей
    private void openDoors() throws InterruptedException {
        status = Status.DOORSOPEN;
        System.out.println("Лифт " + id + " этаж " + floor + " - двери открыты");
        Thread.sleep(500);
        System.out.println("Лифт " + id + " этаж " + floor + " - двери закрыты");
        Thread.sleep(500);

        status = Status.HOLD;
    }
}
