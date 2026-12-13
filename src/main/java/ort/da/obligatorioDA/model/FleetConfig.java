package ort.da.obligatorioDA.model;

import java.util.ArrayList;
import java.util.List;

import ort.da.obligatorioDA.exceptions.BattleException;

public class FleetConfig {
    private static final int MIN_QUANTITY = 0;
    private static final int MAX_QUANTITY = 6;
    private static final double MAX_DENSITY = 0.25;


    private final List<ShipType> types = new ArrayList<>();
    private final List<Integer> quantities = new ArrayList<>();

    public void setQuantity(ShipType type, int quantity) {
        types.add(type);
        quantities.add(quantity);
    }

    public void validate() throws BattleException {
        validateRanges();
        validateNotEmpty();
    }

    public void validateDensity(int rows, int columns) throws BattleException {
        double density = (double) totalCells() / (rows * columns);
        if (density >= MAX_DENSITY) {
            throw new BattleException(
                    "Los barcos ocupan demasiado espacio, deben ocupar menos del 25% del océano");
        }
    }

    private void validateRanges() throws BattleException {
        for (int i = 0; i < types.size(); i++) {
            int quantity = quantities.get(i);
            if (quantity < MIN_QUANTITY || quantity > MAX_QUANTITY) {
                throw new BattleException("La cantidad de " + types.get(i).getName()
                        + " debe estar entre " + MIN_QUANTITY + " y " + MAX_QUANTITY);
            }
        }
    }

    private void validateNotEmpty() throws BattleException {
        if (totalShips() == 0) {
            throw new BattleException("Debe elegir al menos un barco");
        }
    }

    private int totalShips() {
        int total = 0;
        for (int i = 0; i < quantities.size(); i++) {
            total += quantities.get(i);
        }
        return total;
    }

    // celdas que ocupan todos los barcos juntos (sirve para la densidad)
    public int totalCells() {
        int total = 0;
        for (int i = 0; i < types.size(); i++) {
            total += types.get(i).getSize() * quantities.get(i);
        }
        return total;
    }

    // un elemento por cada barco, de mayor a menor: es el orden de la lista de despliegue
    // y el que conviene para ubicar al azar (los grandes tienen menos lugares)
    public List<ShipType> toShipTypes() {
        List<ShipType> result = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            for (int j = 0; j < quantities.get(i); j++) {
                result.add(types.get(i));
            }
        }
        return result;
    }
}