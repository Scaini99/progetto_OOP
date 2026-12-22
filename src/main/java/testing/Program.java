package testing;

import basicdata.FuelType;
import carsimulator.SimulationEngine;
import enginedata.Car;
import java.util.Locale;
import java.util.Scanner;

public class Program {
    private static final String GREEN = "\u001B[32m";
    private static final String RESET = "\u001B[0m";
    private static final Scanner IN = new Scanner(System.in);

    private static String readLine() {
        return IN.hasNextLine() ? IN.nextLine() : "";
    }

    public static void main(String[] args) {
        Car miaAuto = new Car();

        System.out.println("""
                ==========================================================================
                                CONSOLLE INTERATTIVA A COMANDI TESTUALI
                ==========================================================================
                 DIGITA UNO DEI SEGUENTI COMANDI (RISPETTANDO LE MAIUSCOLE):
                  > Accelerate
                  > Brake
                  > Steer [left/right] [gradi]         (Es: Steer left 20)
                  > GetHornSound
                  > FillWith [regular/premium]         (Es: FillWith premium)
                  > info
                  > changeCar [id_salvataggio]         (Es: changeCar AutoA)
                  > oldCar [id_vecchio] [id_nuovo]     (Es: oldCar AutoA AutoB)
                  > getCarsID
                  > SaveCarList
                  > ReuseOldList
                  > CreateNewEmptyList
                  > clear
                  > x                                  (Chiusura definitiva)
                ==========================================================================""");

        while (true) {
            System.out.print("\nInserisci comando: ");
            if (!IN.hasNextLine()) break; // input terminato
            String input = IN.nextLine().trim();
            if (input.isEmpty()) continue;

            String[] parti = input.split(" +");
            String comando = parti[0];

            try {
                switch (comando) {
                    case "Accelerate" -> {
                        SimulationEngine.accelerate(miaAuto);
                        System.out.println("[OK] Accelerazione eseguita. Nuova velocità: " + SimulationEngine.getSpeed(miaAuto)
                                + " km/h. Ticks serbatoio: " + miaAuto.getTank().getFuelTicks());
                    }
                    case "Brake" -> {
                        SimulationEngine.brake(miaAuto);
                        System.out.println("[OK] Frenata eseguita. Nuova velocità: " + SimulationEngine.getSpeed(miaAuto) + " km/h");
                    }
                    case "Steer" -> {
                        if (parti.length < 3) {
                            System.out.println("[ERRORE] Argomenti insufficienti. Sintassi: Steer [left/right] [gradi]");
                            break;
                        }
                        SimulationEngine.steer(miaAuto, parti[1], Integer.parseInt(parti[2]));
                        System.out.printf("[OK] Sterzata eseguita. Nuova direzione bussola: %.0f°%n",
                                SimulationEngine.getDirection(miaAuto));
                    }
                    case "GetHornSound" ->
                            System.out.println("Suono emesso: " + SimulationEngine.getHornSound(miaAuto));
                    case "FillWith" -> {
                        if (parti.length < 2) {
                            System.out.println("[ERRORE] Specificare il carburante. Sintassi: FillWith [regular/premium]");
                            break;
                        }
                        FuelType fuel = switch (parti[1].toLowerCase(Locale.ROOT)) {
                            case "regular" -> FuelType.REGULAR;
                            case "premium" -> FuelType.PREMIUM_95_OCTANE;
                            default -> null;
                        };
                        if (fuel == null) {
                            System.out.println("[ERRORE] Tipo carburante sconosciuto.");
                            break;
                        }
                        SimulationEngine.fillWith(miaAuto, fuel);
                        System.out.println("[OK] Rifornimento completato. Ticks attuali: " + miaAuto.getTank().getFuelTicks());
                    }
                    case "info" -> {
                        System.out.println("\n--- STATO VEICOLO CORRENTE ---");
                        System.out.println("Tipo auto: " + SimulationEngine.getType(miaAuto).toUpperCase(Locale.ROOT));
                        System.out.println("Velocità (GetSpeed): " + SimulationEngine.getSpeed(miaAuto) + " km/h");
                        System.out.printf("Direzione (GetDirection): %.0f°%n", SimulationEngine.getDirection(miaAuto));
                        FuelType fuel = miaAuto.getTank().getCurrentFuel();
                        System.out.println("Serbatoio: " + miaAuto.getTank().getFuelTicks() + "/"
                                + miaAuto.getTank().getMaxFuelTicks() + " Ticks (Carburante: "
                                + (fuel == null ? "nessuno" : fuel) + ")");
                        System.out.println("------------------------------");
                    }
                    case "changeCar" -> {
                        if (parti.length < 2) {
                            System.out.println("[ERRORE] Inserire un ID di salvataggio. Sintassi: changeCar [id]");
                            break;
                        }
                        miaAuto = SimulationEngine.changeCar(miaAuto, parti[1]);
                        System.out.println("[OK] Auto archiviata con ID '" + parti[1] + "'. Generata nuova macchina casuale di tipo: "
                                + SimulationEngine.getType(miaAuto).toUpperCase(Locale.ROOT));
                    }
                    case "oldCar" -> {
                        if (parti.length < 3) {
                            System.out.println("[ERRORE] Sintassi: oldCar [id_da_prendere] [id_per_archiviare_attuale]");
                            break;
                        }
                        miaAuto = SimulationEngine.oldCar(parti[1], miaAuto, parti[2]);
                        System.out.println("[OK] Scambio effettuato. Ora sei alla guida del veicolo recuperato '" + parti[1] + "'");
                    }
                    case "getCarsID" ->
                            System.out.println("ID veicoli nel garage: " + String.join(", ", SimulationEngine.getCarsID()));
                    case "SaveCarList" -> {
                        System.out.print("Inserisci il nome del file per il salvataggio (es: memoria.json): ");
                        String file = readLine();
                        if (file.isBlank()) {
                            System.out.println("[ERRORE] Nome file non valido.");
                            break;
                        }
                        SimulationEngine.saveCarList(file);
                        System.out.println(GREEN + "[OK] Garage salvato nel file '" + file + "'." + RESET);
                    }
                    case "CreateNewEmptyList" -> {
                        System.out.println("Creo una nuova lista vuota, se non salvata la precedente lista verrà cancellata, continuare? yes/no");
                        if (!readLine().equals("yes")) {
                            System.out.println("azione annullata");
                            break;
                        }
                        SimulationEngine.createNewEmptyList();
                    }
                    case "ReuseOldList" -> {
                        System.out.print("Inserisci il nome del file da caricare (es: memoria.json o garage_vecchio.json): ");
                        String file = readLine();
                        if (file.isBlank()) {
                            System.out.println("[ERRORE] Nome file non valido.");
                            break;
                        }
                        SimulationEngine.reuseOldList(file);
                        System.out.println(GREEN + "[OK] Elenco garage ripristinato dal file '" + file + "'." + RESET);
                    }
                    case "clear" -> {
                        System.out.print("\u001B[H\u001B[2J");
                        System.out.flush();
                    }
                    case "x" -> SimulationEngine.killSession();
                    default -> System.out.println("[X] Comando '" + comando + "' non riconosciuto.");
                }
            } catch (Exception ex) {
                System.out.println("[ECCEZIONE INTERCETTATA]: " + ex.getMessage());
            }
        }
    }
}
