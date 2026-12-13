package ort.da.obligatorioDA.model;

import java.util.ArrayList;
import java.util.List;

import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.observer.Observable;

public class Battle extends Observable {
    // se avisa una sola vez, al terminar la operación completa
    public enum Events { SHIP_DEPLOYED, ROUND_PLAYED, STATE_CHANGED }

    private final String place;
    private final Player human;
    private final Player machine;
    private BattleState state = new PreparationState(this);
    private int roundNumber = 1;

    private final Tactic machineTactic;
    private final FleetConfig fleetConfig;
    // barcos del humano que faltan ubicar, de mayor a menor; el primero es siempre el seleccionado
    private final List<ShipType> pendingShips;

    public Battle(String place, Player human, Player machine, Tactic machineTactic,
            FleetConfig fleetConfig) {
        this.place = place;
        this.human = human;
        this.machine = machine;
        this.machineTactic = machineTactic;
        this.fleetConfig = fleetConfig;
        this.pendingShips = fleetConfig.toShipTypes();
    }

    public String getPlace() {
        return place;
    }

    public String getStateName() {
        return state.getName();
    }

    public boolean isWon() {
        return state.isWon();
    }

    public boolean isLost() {
        return state.isLost();
    }

    public boolean isInPreparation() {
        return state.isInPreparation();
    }

    // lo llaman los estados al pasar al siguiente. No avisa: avisa la operación que lo provocó, una sola vez
    protected void changeState(BattleState newState) {
        this.state = newState;
    }

    public int getRows() {
        return human.getOcean().getRows();
    }

    public int getColumns() {
        return human.getOcean().getColumns();
    }

    public String getMachineTacticName() {
        return machineTactic.getName();
    }

    // la integridad se calcula sobre la flota configurada, así en preparación ya muestra el total
    public int humanHealthyParts() {
        return fleetConfig.totalCells() - human.damagedParts();
    }

    public int enemyHealthyParts() {
        return fleetConfig.totalCells() - machine.damagedParts();
    }

    // las dos flotas salen de la misma configuración: el total es el mismo
    public int totalParts() {
        return fleetConfig.totalCells();
    }

    // los presentadores piden el océano a la batalla, sin pasar por el jugador
    public Ocean getHumanOcean() {
        return human.getOcean();
    }

    public Ocean getMachineOcean() {
        return machine.getOcean();
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    // tamaños de los barcos enemigos hundidos, en orden cronológico (bajas enemigas de la pantalla)
    public List<Integer> enemyCasualties() {
        return machine.sunkSizes();
    }

    // copia: la vista de despliegue la muestra, pero solo Battle la modifica
    public List<ShipType> getPendingShips() {
        return new ArrayList<>(pendingShips);
    }

    // Ubica el primer barco pendiente del humano. Solo se permite En preparación.
    public void deployShip(int row, int column, Orientation orientation) throws BattleException {
        state.deployShip(row, column, orientation);
        notifyObservers(Events.SHIP_DEPLOYED);
    }

    // "Librar batalla": pasa a En combate si están todos los barcos.
    public void startCombat() throws BattleException {
        state.startCombat();
        notifyObservers(Events.STATE_CHANGED);
    }

    // la llama PreparationState. Primero ubica y después lo saca: si no entra, sigue pendiente
    protected void doDeployShip(int row, int column, Orientation orientation) throws BattleException {
        if (pendingShips.isEmpty()) {
            throw new BattleException("No quedan barcos por ubicar"); // supuesto: la letra no fija el texto
        }
        human.deployShip(pendingShips.get(0), row, column, orientation);
        pendingShips.remove(0);
    }

    protected void validateAllShipsDeployed() throws BattleException {
        if (!pendingShips.isEmpty()) {
            throw new BattleException("Debe posicionar todos sus barcos primero");
        }
    }

    // el click del despliegue fue en el océano enemigo
    public void deployShipInEnemyWaters() throws BattleException {
        throw new BattleException("No puede ubicar barcos en aguas enemigas");
    }

    // El estado decide si se puede jugar (solo En combate) y si la batalla terminó. Un solo aviso al final.
    public void playRound(int round, int row, int column) throws BattleException {
        state.playRound(round, row, column);
        notifyObservers(Events.ROUND_PLAYED);
    }

    // pasos de la ronda: el orden lo arma CombatState
    protected void humanShoots(int round, int row, int column) throws BattleException {
        validateRound(round);
        machine.receiveShot(row, column);
    }

    protected void revealEnemyFleet() {
        machine.revealFleet();
    }

    protected void nextRound() {
        roundNumber++;
    }

    protected boolean humanWon() {
        return machine.isDefeated();
    }

    protected boolean humanLost() {
        return human.isDefeated();
    }

    // el click fue en el océano propio: no se puede disparar ahí
    public void shootOwnWaters() throws BattleException {
        throw new BattleException("No puede disparar a sus propias aguas");
    }

    // si otra sesión ya jugó esta ronda, el disparo llega con un número viejo y se rechaza
    private void validateRound(int round) throws BattleException {
        if (round != roundNumber) {
            throw new BattleException("Otro jugador ya disparó en esta ronda");
        }
    }

    protected void machineShoots() throws BattleException {
        Cell target = machineTactic.chooseCell(human.getOcean());
        human.receiveShot(target.getRow(), target.getColumn());
    }
}