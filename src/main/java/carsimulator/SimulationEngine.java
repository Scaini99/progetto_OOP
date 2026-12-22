package carsimulator;

import basicdata.CarType;
import basicdata.FuelType;
import basicdata.HornType;
import enginedata.Car;
import enginedata.Tank;
import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

public final class SimulationEngine {
    private SimulationEngine() { }

    // returns car type, randomly assigned at creation: compact, sport, suv, truck
    public static String getType(Car car) {
        return car.getType().name().toLowerCase(Locale.ROOT);
    }

    // Increases the car's speed by 5 units, 7 if it's a sporty car. With premium fuel (95 octanes)
    // the increase is raised by 1. Truck speed increase is always 4.
    public static void accelerate(Car car) {
        Tank tank = car.getTank();

        // Controllo iniziale: se è già vuota, si ferma subito
        if (tank.isEmpty()) {
            System.out.println("carburante assente: " + car.getCurrentSpeed()
                    + " . Il veicolo deve essere rifornito di carburante.");
            stopAndEmpty(car);
            return;
        }

        // Consumo a tacche in base al tipo di auto
        int ticksConsumed = switch (car.getType()) {
            case SPORT, TRUCK -> 4;
            case SUV -> 2;
            case COMPACT -> 1;
        };

        if (tank.getFuelTicks() < ticksConsumed) {
            System.out.println("accelerazione non eseguita: " + car.getCurrentSpeed()
                    + " . carburante insufficiente");
            stopAndEmpty(car);
            return;
        }

        int fuelBonus = car.getType() != CarType.TRUCK
                && tank.getCurrentFuel() == FuelType.PREMIUM_95_OCTANE ? 1 : 0;

        int baseAcceleration = switch (car.getType()) {
            case TRUCK -> 4;
            case SPORT -> 7;
            case COMPACT, SUV -> 5;
        };

        car.setCurrentSpeed(car.getCurrentSpeed() + baseAcceleration + fuelBonus);
        tank.setFuelTicks(tank.getFuelTicks() - ticksConsumed);

        // Se l'ultima accelerata ha esaurito il carburante, stampo la velocità e azzero subito
        if (tank.isEmpty()) {
            System.out.println("carburante esaurito: " + car.getCurrentSpeed()
                    + " . Il veicolo deve essere rifornito di carburante, la velocità sarà azzerata per il rifornimento.");
            stopAndEmpty(car);
        }
    }

    private static void stopAndEmpty(Car car) {
        car.setCurrentSpeed(0);
        car.getTank().setFuelTicks(0);
        car.getTank().setCurrentFuel(null);
    }

    // Decreases the car's speed by 10 units, truck by 6 (mai sotto zero)
    public static void brake(Car car) {
        int speedDecrease = car.getType() == CarType.TRUCK ? 6 : 10;
        car.setCurrentSpeed(Math.max(0, car.getCurrentSpeed() - speedDecrease));
    }

    // Aggiunge o sottrae i gradi alla direzione corrente, con un massimo di 40° per sterzata
    public static void steer(Car car, String direction, int degrees) {
        if (degrees < 0) {
            throw new IllegalArgumentException("I gradi di sterzata devono essere positivi.");
        }
        if (degrees > 40) {
            throw new IllegalArgumentException("Impossibile sterzare oltre il limite meccanico di 40 gradi.");
        }

        String dir = direction.toLowerCase(Locale.ROOT).trim();
        if (!dir.equals("right") && !dir.equals("left")) {
            throw new IllegalArgumentException("La direzione deve essere 'left' o 'right'.");
        }

        // Modulo 360 rispetto alla posizione 0 di partenza
        int delta = dir.equals("right") ? degrees : -degrees;
        int current = car.getSteeringWheel().getCurrentDirection();
        car.getSteeringWheel().setCurrentDirection(Math.floorMod(current + delta, 360));
    }

    public static int getSpeed(Car car) {
        return car.getCurrentSpeed();
    }

    public static double getDirection(Car car) {
        return car.getSteeringWheel().getCurrentDirection();
    }

    public static void fillWith(Car car, FuelType fuelType) {
        car.getTank().setCurrentFuel(fuelType);
        car.getTank().setFuelTicks(car.getTank().getMaxFuelTicks());
    }

    // Horn: "Beep!", trumpet: "Da-da-da-da-daah!" (rapporto 9/1, i camion hanno sempre la tromba)
    public static String getHornSound(Car car) {
        return car.getHorn() == HornType.TRUMPET ? "Da-da-da-da-daah!" : "Beep!";
    }

    // ---- Memoria e permanenza ----
    private static Map<String, Car> garageMemoria = new LinkedHashMap<>();

    // Salva l'auto corrente nel garage con l'ID scelto e ne restituisce una nuova casuale
    public static Car changeCar(Car currentCar, String id) {
        if (currentCar == null) throw new IllegalArgumentException("L'auto corrente non può essere null.");
        if (id == null || id.isBlank()) throw new IllegalArgumentException("L'ID di salvataggio non può essere vuoto.");

        garageMemoria.put(id, currentCar);
        return new Car();
    }

    public static List<String> getCarsID() {
        return new ArrayList<>(garageMemoria.keySet());
    }

    // Recupera un'auto dal garage e salva quella corrente
    public static Car oldCar(String idSalvataggio, Car currentCar, String id) {
        if (idSalvataggio == null || idSalvataggio.isBlank()) {
            throw new IllegalArgumentException("L'ID di recupero non può essere vuoto.");
        }
        Car autoRecuperata = garageMemoria.get(idSalvataggio);
        if (autoRecuperata == null) {
            throw new NoSuchElementException("Nessuna auto trovata in memoria con l'ID '" + idSalvataggio + "'.");
        }
        changeCar(currentCar, id);
        return autoRecuperata;
    }

    public static void createNewEmptyList() {
        garageMemoria = new LinkedHashMap<>();
        System.out.println("[+] Nuova lista vuota creata con successo. Pronto per nuovi inserimenti.");
    }

    // JSON compatibile con la versione C#: chiavi in PascalCase ed enum salvati come numeri
    private static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
            .registerTypeAdapterFactory(new NumericEnumFactory())
            .create();

    private static final class NumericEnumFactory implements TypeAdapterFactory {
        @Override
        @SuppressWarnings("unchecked")
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            if (!type.getRawType().isEnum()) return null;
            T[] values = (T[]) type.getRawType().getEnumConstants();
            return new TypeAdapter<T>() {
                @Override
                public void write(JsonWriter out, T value) throws IOException {
                    out.value(((Enum<?>) value).ordinal());
                }

                @Override
                public T read(JsonReader in) throws IOException {
                    return values[in.nextInt()];
                }
            }.nullSafe();
        }
    }

    public static void saveCarList(String file) throws IOException {
        if (file == null || file.isBlank()) throw new IllegalArgumentException("Il nome del file non può essere vuoto.");
        Files.writeString(Path.of(file), GSON.toJson(garageMemoria));
    }

    public static void reuseOldList(String file) throws IOException {
        if (file == null || file.isBlank()) throw new IllegalArgumentException("Il nome del file non può essere vuoto.");
        Path path = Path.of(file);
        if (!Files.exists(path)) throw new FileNotFoundException("Il file '" + file + "' non esiste.");

        Type type = new TypeToken<LinkedHashMap<String, Car>>() { }.getType();
        Map<String, Car> loaded = GSON.fromJson(Files.readString(path), type);
        garageMemoria = loaded != null ? loaded : new LinkedHashMap<>();
    }

    // Cancella i dati in memoria e chiude l'applicazione (ciò che non è salvato va perso)
    public static void killSession() {
        garageMemoria.clear();
        System.out.println("[-] Memoria del garage azzerata con successo.");
        System.gc();
        System.out.println("[!] Chiusura dell'applicazione.");
        System.exit(0);
    }
}
