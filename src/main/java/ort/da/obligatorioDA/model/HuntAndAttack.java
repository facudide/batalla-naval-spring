package ort.da.obligatorioDA.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ort.da.obligatorioDA.exceptions.BattleException;

public class HuntAndAttack implements Tactic {
    // {rowStep, columnStep}: arriba, abajo, izquierda, derecha
    private static final int[][] DIRECTIONS = { {1, 0}, {-1, 0}, {0, -1}, {0, 1} };

    //para sortear la celda en el modo caza
    private final Random random = new Random();

    @Override
    public String getName() {
        return "Caza y ataque";
    }

    @Override
    public Cell chooseCell(Ocean enemyOcean) throws BattleException {
        List<Cell> candidates = attackCandidates(enemyOcean);
        if (candidates.isEmpty()) return huntCell(enemyOcean);
        return candidates.get(0);
    }

    // modo ataque: vecinas libres de las celdas heridas; primero las que siguen la línea de dos impactos
    private List<Cell> attackCandidates(Ocean ocean) {
        List<Cell> line = new ArrayList<>();
        List<Cell> neighbors = new ArrayList<>();
        for (Cell cell : ocean.woundedCells()) {
            for (int[] d : DIRECTIONS) {
                int row = cell.getRow() + d[0];
                int column = cell.getColumn() + d[1];
                if (ocean.isFree(row, column)) {
                    if (ocean.isWounded(cell.getRow() - d[0], cell.getColumn() - d[1])) line.add(ocean.getCell(row, column));
                    neighbors.add(ocean.getCell(row, column));
                }
            }
        }
        line.addAll(neighbors);
        return line;
    }

    // modo caza: celda al azar entre las que todavía no se dispararon
    private Cell huntCell(Ocean ocean) throws BattleException {
        List<Cell> free = ocean.freeCells();
        return free.get(random.nextInt(free.size()));
    }
}
