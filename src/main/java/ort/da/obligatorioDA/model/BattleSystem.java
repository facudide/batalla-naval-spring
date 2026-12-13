package ort.da.obligatorioDA.model;

import java.util.ArrayList;
import java.util.List;

import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.observer.Observable;
import ort.da.obligatorioDA.observer.Observer;

// Observa cada batalla y re-emite, así la Sala observa solo a BattleSystem
public class BattleSystem extends Observable implements Observer {
    public enum Events { BATTLE_ADDED, BATTLE_UPDATED }

    private final List<Battle> battles = new ArrayList<>();

    public void add(Battle battle) {
        battles.add(battle);
        battle.addObserver(this);
        notifyObservers(Events.BATTLE_ADDED);
    }

    @Override
    public void update(Observable source, Object event) {
        notifyObservers(Events.BATTLE_UPDATED);
    }

    // copia: otra sesión puede agregar una batalla mientras alguien recorre la lista
    public List<Battle> getBattles() {
        return new ArrayList<>(battles);
    }

    public Battle findBattle(String place) throws BattleException {
        Battle battle = searchBattle(place);
        if (battle == null) {
            // mensaje supuesto nuestro: la letra no lo fija
            throw new BattleException("No existe una batalla en ese lugar");
        }
        return battle;
    }

    // no usa findBattle: que no exista el lugar es un caso normal, no un error
    public boolean existsPlace(String place) {
        return searchBattle(place) != null;
    }

    // null si no hay ninguna en ese lugar
    private Battle searchBattle(String place) {
        for (Battle battle : battles) {
            if (battle.getPlace().equalsIgnoreCase(place)) {
                return battle;
            }
        }
        return null;
    }

    public int wonCount() {
        int count = 0;
        for (Battle battle : battles) {
            if (battle.isWon()) {
                count++;
            }
        }
        return count;
    }

    public int lostCount() {
        int count = 0;
        for (Battle battle : battles) {
            if (battle.isLost()) {
                count++;
            }
        }
        return count;
    }

    // ganadas + perdidas: las que están en preparación o en combate no cuentan
    public int finishedCount() {
        return wonCount() + lostCount();
    }

    // porcentaje de ganadas sobre terminadas (0 si no terminó ninguna)
    public double successRate() {
        int finished = finishedCount();
        if (finished == 0) {
            return 0;
        }
        return (double) wonCount() * 100 / finished;
    }
}