package ort.da.obligatorioDA.model;

public class LostState extends BattleState {

    public LostState(Battle battle) {
        super(battle);
    }

    @Override
    public String getName() {
        return "Perdida";
    }

    @Override
    public boolean isLost() {
        return true;
    }
}
