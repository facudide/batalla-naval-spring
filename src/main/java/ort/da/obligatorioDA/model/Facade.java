package ort.da.obligatorioDA.model;

import java.util.List;

import ort.da.obligatorioDA.exceptions.BattleException;
import ort.da.obligatorioDA.observer.Observer;

public class Facade {
    private static Facade instance = null;


    public static Facade getInstance(){
        if(instance == null){
            instance = new Facade();
        }
        return instance;


    }
    private Facade(){
    }

    private BattleSystem bs = new BattleSystem();
    private SetupSystem ss = new SetupSystem();

    public Battle createBattle(String place, int tacticIndex, int rows, int columns,
            List<Integer> quantities) throws BattleException {
        return ss.createBattle(place, tacticIndex, rows, columns, quantities);
    }

    public List<Battle> getBattles() {
        return bs.getBattles();
    }

    // los presenters de CU02 y CU03 buscan la batalla por el lugar guardado en la sesión
    public Battle findBattle(String place) throws BattleException {
        return bs.findBattle(place);
    }

    // la Sala observa solo a BattleSystem; la Fachada delega sin exponer el sistema
    public void addBattleObserver(Observer observer) {
        bs.addObserver(observer);
    }

    public void removeBattleObserver(Observer observer) {
        bs.removeObserver(observer);
    }

    public int wonCount() {
        return bs.wonCount();
    }

    public int lostCount() {
        return bs.lostCount();
    }

    public int finishedCount() {
        return bs.finishedCount();
    }

    public double successRate() {
        return bs.successRate();
    }

    // SetupSystem le pide estos dos a la Fachada al crear una batalla
    public void addBattle(Battle battle) {
        bs.add(battle);
    }

    public boolean existsPlace(String place) {
        return bs.existsPlace(place);
    }

    public List<ShipType> getShipTypes() {
        return ss.getShipTypes();
    }

    public List<TacticType> getTactics() {
        return ss.getTactics();
    }

    // los usa el DataLoader para la precarga
    public void addShipType(ShipType shipType) {
        ss.addShipType(shipType);
    }

    public void addTactic(TacticType tacticType) {
        ss.addTactic(tacticType);
    }
}