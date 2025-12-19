import java.util.List;
import java.util.concurrent.BlockingQueue;

/**
 * Класс Dispatcher отвечает за распределение заявок между лифтами.
 * Получает запросы из общей очереди и назначает
 * наиболее подходящий лифт для обслуживания.
 */

public class Dispatcher extends Thread {

    // общая очередь запросов
    private final BlockingQueue<Request> requests;

    // список всех лифтов
    private final List<Elevator> elevators;

    // количество этажей в доме
    private final int floors;

    public Dispatcher(BlockingQueue<Request> requests, List<Elevator> elevators, int floors) {
        this.requests = requests;
        this.elevators = elevators;
        this.floors = floors;
    }

    @Override
    public void run() {
        try {
            // основной цикл работы диспетчера
            while (!isInterrupted()) {
                Request request = requests.take();

                // приоритет для первого и последнего этажей
                boolean priority =
                        request.getFromFloor() == 1 ||
                                request.getFromFloor() == floors;

                String priorityText = "";
                if (priority) {
                    priorityText = ", приоритетное обслуживание";
                }

                System.out.println("Диспетчер получил запрос: этаж " + request.getFromFloor() + ", направление " + request.getDirection() + priorityText);
                // выбор подходящего лифта
                Elevator chosenElevator = chooseElevator(request, priority);
                chosenElevator.addRequest(request);

                System.out.println("Диспетчер назначил лифт " + chosenElevator.getElevatorId() + " на запрос");
            }
        } catch (InterruptedException e) {
            // корректная остановка потока
            interrupt();
        }
    }
    // выбор лифта для обслуживания запроса
    private Elevator chooseElevator(Request request, boolean priority) {
        // сначала ищем ближайший свободный лифт
        Elevator candidate = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator e : elevators) {
            if (e.getStatus() != Status.HOLD) {
                continue;
            }

            int dist = Math.abs(e.getCurrentFloor() - request.getFromFloor());
            if (dist < minDistance) {
                minDistance = dist;
                candidate = e;
            }
        }

        if (candidate != null) {
            return candidate;
        }

        // если все лифты заняты — выбираем по оценке
        int queueWeight;
        if (priority) {
            queueWeight = 5; // для приоритетных запросов
        } else {
            queueWeight = 3;
        }

        Elevator best = elevators.get(0);
        int bestScore = Integer.MAX_VALUE;

        for (Elevator e : elevators) {
            int dist = Math.abs(e.getCurrentFloor() - request.getFromFloor());
            int score = dist + e.getPendingTasks() * queueWeight;

            if (score < bestScore) {
                bestScore = score;
                best = e;
            }
        }

        return best;
    }
}
