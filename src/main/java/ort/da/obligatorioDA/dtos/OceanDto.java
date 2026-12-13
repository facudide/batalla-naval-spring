package ort.da.obligatorioDA.dtos;

import java.util.ArrayList;
import java.util.List;

import ort.da.obligatorioDA.model.Cell;
import ort.da.obligatorioDA.model.Ocean;

// Aguas propias: una celda por comando "mostrarAguasPropias". Qué se ve lo decide cada Cell.
public class OceanDto {
    private final List<ValorDto> cells = new ArrayList<>();

    public OceanDto(Ocean ocean) {
        for (Cell cell : ocean.allCells()) {
            cells.add(new ValorDto(cell.getRow(), cell.getColumn(), cell.ownMark().getLabel()));
        }
    }

    public List<ValorDto> getCells() {
        return cells;
    }
}
