package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public interface Tactic {

    String getName();

    // elige la celda a disparar; nunca devuelve una celda ya disparada
    Cell chooseCell(Ocean enemyOcean) throws BattleException;
}
