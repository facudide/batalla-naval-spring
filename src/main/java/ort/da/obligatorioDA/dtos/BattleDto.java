package ort.da.obligatorioDA.dtos;

import ort.da.obligatorioDA.model.Battle;

public class BattleDto {
    private final String place;
    private final String state;
    private final int rows;
    private final int columns;
    private final String opponentTactic;
    private final int humanHealthyParts;
    private final int humanTotalParts;
    private final int enemyHealthyParts;
    private final int enemyTotalParts;

    public BattleDto(Battle battle) {
        this.place = battle.getPlace();
        this.state = battle.getStateName();
        this.rows = battle.getRows();
        this.columns = battle.getColumns();
        this.opponentTactic = battle.getMachineTacticName();
        this.humanHealthyParts = battle.humanHealthyParts();
        this.humanTotalParts = battle.totalParts();
        this.enemyHealthyParts = battle.enemyHealthyParts();
        this.enemyTotalParts = battle.totalParts();
    }

    public String getPlace() { return place; }
    public String getState() { return state; }
    public int getRows() { return rows; }
    public int getColumns() { return columns; }
    public String getOpponentTactic() { return opponentTactic; }
    public int getHumanHealthyParts() { return humanHealthyParts; }
    public int getHumanTotalParts() { return humanTotalParts; }
    public int getEnemyHealthyParts() { return enemyHealthyParts; }
    public int getEnemyTotalParts() { return enemyTotalParts; }
}