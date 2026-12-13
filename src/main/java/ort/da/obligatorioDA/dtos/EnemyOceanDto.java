package ort.da.obligatorioDA.dtos;

import java.util.ArrayList;
import java.util.List;

import ort.da.obligatorioDA.model.Cell;
import ort.da.obligatorioDA.model.Ocean;

// Aguas enemigas: una celda por comando "mostrarAguasEnemigas". Cada Cell decide qué ve el rival.
public class EnemyOceanDto {
    private final List<ValorDto> cells = new ArrayList<>();

    public EnemyOceanDto(Ocean ocean) {
        for (Cell cell : ocean.allCells()) {
            cells.add(new ValorDto(cell.getRow(), cell.getColumn(), cell.enemyMark().getLabel()));
        }
    }

    public List<ValorDto> getCells() {
        return cells;
    }
}
