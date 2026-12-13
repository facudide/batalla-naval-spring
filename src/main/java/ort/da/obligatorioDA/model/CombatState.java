package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public class CombatState extends BattleState {

    public CombatState(Battle battle) {
        super(battle);
    }

    @Override
    public String getName() {
        return "En combate";
    }

    // la batalla juega la ronda; el estado decide si la batalla terminó
    @Override
    public void playRound(int round, int row, int column) throws BattleException {
        Battle battle = getBattle();
        battle.humanShoots(round, row, column);
        if (battle.humanWon()) {
            // si gana el humano, la máquina ya no dispara
            battle.changeState(new WonState(battle));
            return;
        }
        battle.machineShoots();
        if (battle.humanLost()) {
            battle.revealEnemyFleet();
            battle.changeState(new LostState(battle));
            return;
        }
        battle.nextRound();
    }
}
