package enginedata;

import basicdata.FuelType;

// Sistema a ticks per simulare il livello di carburante
public class Tank {
    private FuelType currentFuel; // null = serbatoio senza carburante
    private int fuelTicks = 0;
    private int maxFuelTicks = 0;

    public FuelType getCurrentFuel() { return currentFuel; }
    public void setCurrentFuel(FuelType currentFuel) { this.currentFuel = currentFuel; }
    public int getFuelTicks() { return fuelTicks; }
    public void setFuelTicks(int fuelTicks) { this.fuelTicks = fuelTicks; }
    public int getMaxFuelTicks() { return maxFuelTicks; }
    public void setMaxFuelTicks(int maxFuelTicks) { this.maxFuelTicks = maxFuelTicks; }
    public boolean isEmpty() { return fuelTicks <= 0 || currentFuel == null; }
}
