package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;


public abstract class BattleState {
    private final Battle battle;

    public BattleState(Battle battle) {
        this.battle = battle;
    }

    protected Battle getBattle() {
        return battle;
    }

    // el texto que ve el usuario en la Sala
    public abstract String getName();

    // por defecto un estado no es de victoria ni de derrota; lo redefinen los finales
    public boolean isWon() {
        return false;
    }

    public boolean isLost() {
        return false;
    }

    public boolean isInPreparation() {
        return false;
    }

   
    public void deployShip(int row, int column, Orientation orientation) throws BattleException {
        throw notAllowed();
    }

    public void startCombat() throws BattleException {
        throw notAllowed();
    }

    public void playRound(int round, int row, int column) throws BattleException {
        throw notAllowed();
    }

    // un solo mensaje para todas las operaciones no permitidas (la letra no lo fija)
    private BattleException notAllowed() {
        return new BattleException("No se puede hacer eso: la batalla está " + getName().toLowerCase());
    }
}
