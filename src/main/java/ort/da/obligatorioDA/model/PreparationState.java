package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public class PreparationState extends BattleState {

    public PreparationState(Battle battle) {
        super(battle);
    }

    @Override
    public String getName() {
        return "En preparación";
    }

    @Override
    public boolean isInPreparation() {
        return true;
    }

    // solo en preparación se pueden ubicar barcos; la batalla sabe cuál sigue
    @Override
    public void deployShip(int row, int column, Orientation orientation) throws BattleException {
        getBattle().doDeployShip(row, column, orientation);
    }

    // el estado decide la transición; la batalla valida que no queden barcos
    @Override
    public void startCombat() throws BattleException {
        Battle battle = getBattle();
        battle.validateAllShipsDeployed();
        battle.changeState(new CombatState(battle));
    }
}
