package enginedata;

import basicdata.CarType;
import basicdata.FuelType;
import basicdata.HornType;
import java.util.Random;
import java.util.UUID;

// La classe Car contiene tutti i componenti della vettura, a partire da un identificativo
// univoco universale generato automaticamente per ogni istanza.
public class Car {
    private static final Random RANDOM = new Random();

    private final UUID id = UUID.randomUUID();
    private final CarType type;
    private final HornType horn;
    private int currentSpeed = 0;

    private final int wheels = 4;
    private final Engine engine = new Engine();
    private final Body body = new Body();
    private final SteeringWheel steeringWheel = new SteeringWheel();
    private final BrakePedal brakePedal = new BrakePedal();
    private final AcceleratorPedal acceleratorPedal = new AcceleratorPedal();
    private final Tank tank = new Tank();

    // Nuova auto con configurazione casuale: il tipo determina la capacità del serbatoio
    // e il clacson installato. Il serbatoio parte pieno.
    public Car() {
        CarType[] types = CarType.values();
        type = types[RANDOM.nextInt(types.length)];

        tank.setMaxFuelTicks(switch (type) {
            case COMPACT -> 15;
            case SPORT -> 32;
            case SUV -> 20;
            case TRUCK -> 60;
        });
        tank.setCurrentFuel(FuelType.REGULAR);
        tank.setFuelTicks(tank.getMaxFuelTicks());

        if (type == CarType.TRUCK) {
            horn = HornType.TRUMPET;
        } else {
            horn = RANDOM.nextInt(10) == 9 ? HornType.TRUMPET : HornType.HORN;
        }
    }

    public UUID getId() { return id; }
    public CarType getType() { return type; }
    public HornType getHorn() { return horn; }
    public int getCurrentSpeed() { return currentSpeed; }
    public void setCurrentSpeed(int currentSpeed) { this.currentSpeed = currentSpeed; }
    public int getWheels() { return wheels; }
    public Engine getEngine() { return engine; }
    public Body getBody() { return body; }
    public SteeringWheel getSteeringWheel() { return steeringWheel; }
    public BrakePedal getBrakePedal() { return brakePedal; }
    public AcceleratorPedal getAcceleratorPedal() { return acceleratorPedal; }
    public Tank getTank() { return tank; }
}
