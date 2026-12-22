package enginedata;

// Direzione corrente in gradi (0-359); ogni singola sterzata è limitata a 40°
public class SteeringWheel {
    private int currentDirection = 0;

    public int getCurrentDirection() { return currentDirection; }
    public void setCurrentDirection(int currentDirection) { this.currentDirection = currentDirection; }
}
