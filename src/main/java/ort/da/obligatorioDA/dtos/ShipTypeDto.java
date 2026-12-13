package ort.da.obligatorioDA.dtos;

import ort.da.obligatorioDA.model.ShipType;

// Un tipo de barco para la pantalla: lo usan el paso 1 (fila de cantidades) y el paso 2 (barcos pendientes).
public class ShipTypeDto {
    private final String name;
    private final int size;

    public ShipTypeDto(ShipType shipType) {
        this.name = shipType.getName();
        this.size = shipType.getSize();
    }

    public String getName() {
        return name;
    }

    public int getSize() {
        return size;
    }
}
