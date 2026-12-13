package ort.da.obligatorioDA.model;

public class WonState extends BattleState {

    public WonState(Battle battle) {
        super(battle);
    }

    @Override
    public String getName() {
        return "Ganada";
    }

    @Override
    public boolean isWon() {
        return true;
    }
}
