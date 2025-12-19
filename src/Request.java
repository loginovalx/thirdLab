/**
 * Класс Request хранит данные одного запроса лифта.
 * Содержит этаж вызова, направление движения
 * и целевой этаж пассажира.
 */

public class Request {

    private final int fromFloor;
    private final Direction direction;
    private final int toFloor;

    public Request(int fromFloor, Direction direction, int toFloor) {
        this.fromFloor = fromFloor;
        this.direction = direction;
        this.toFloor = toFloor;
    }

    public int getFromFloor() {
        return fromFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getToFloor() {
        return toFloor;
    }
}
