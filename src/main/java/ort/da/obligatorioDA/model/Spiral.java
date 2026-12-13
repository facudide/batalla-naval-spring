package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public class Spiral implements Tactic {
    // {rowStep, columnStep}: derecha, abajo, izquierda, arriba (la fila 0 es la de abajo), como en la letra
    private static final int[][] DIRECTIONS = { {0, 1}, {-1, 0}, {0, -1}, {1, 0} };

    @Override
    public String getName() {
        return "Espiral";
    }

    
    @Override
    public Cell chooseCell(Ocean enemyOcean) throws BattleException {
        int size = Math.max(enemyOcean.getRows(), enemyOcean.getColumns()); // el océano se ve como cuadrado
        int row = enemyOcean.getRows() / 2;           
        int column = (enemyOcean.getColumns() - 1) / 2;
        if (enemyOcean.isFree(row, column)) return enemyOcean.getCell(row, column);
        int direction = 0;

        
        for (int length = 1; length <= 2 * size; length++) { // tramos de largo 1,1,2,2,3,3...
            for (int turn = 0; turn < 2; turn++) {
                for (int step = 0; step < length; step++) {
                    row += DIRECTIONS[direction][0];
                    column += DIRECTIONS[direction][1];
                    if (enemyOcean.isFree(row, column)) return enemyOcean.getCell(row, column);
                }
                direction = (direction + 1) % DIRECTIONS.length;
            }
        }
        throw new BattleException("No quedan celdas para disparar");
    }
}
