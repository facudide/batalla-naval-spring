package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public class Sequential implements Tactic {

    @Override
    public String getName() {
        return "Secuencial";
    }

    @Override
    public Cell chooseCell(Ocean enemyOcean) throws BattleException {
        for (int r = 0; r < enemyOcean.getRows(); r++) {          // filas, de abajo (0) hacia arriba
            for (int c = 0; c < enemyOcean.getColumns(); c++) {   // columnas, de izquierda a derecha
                Cell cell = enemyOcean.getCell(r, c);
                if (!cell.isHit()) return cell;                   // primera celda sin disparar
            }
        }
        throw new BattleException("No quedan celdas para disparar");
    }
}
