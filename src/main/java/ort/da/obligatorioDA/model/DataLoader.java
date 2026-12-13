package ort.da.obligatorioDA.model;

import java.util.Arrays;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ort.da.obligatorioDA.exceptions.BattleException;

public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    public static void load() {
        Facade facade = Facade.getInstance();

        ShipType carrier = new ShipType("Portaaviones", 5);
        ShipType battleship = new ShipType("Acorazado", 4);
        ShipType cruiser = new ShipType("Crucero", 3);
        ShipType submarine = new ShipType("Submarino", 2);
        ShipType destroyer = new ShipType("Destructor", 1);

        facade.addShipType(carrier);
        facade.addShipType(battleship);
        facade.addShipType(cruiser);
        facade.addShipType(submarine);
        facade.addShipType(destroyer);

        facade.addTactic(new TacticType("Secuencial"));
        facade.addTactic(new TacticType("Espiral"));
        facade.addTactic(new TacticType("Caza y ataque"));

        try {
            loadBattleInPreparation(facade);
            loadBattleInCombat(facade);
            loadWonBattle(facade);
            loadLostBattle(facade);
        } catch (BattleException e) {
            log.error("Error en la precarga: {}", e.getMessage());
        }
    }

    // sin barcos del humano ubicados: es una batalla recién creada.
    // Táctica 0 = Secuencial; cantidades en el orden en que se agregaron los tipos (uno de cada uno)
    private static void loadBattleInPreparation(Facade facade) throws BattleException {
        facade.createBattle("Atlantico", 0, 10, 10, Arrays.asList(1, 1, 1, 1, 1));
    }

    // Las batallas siguientes se juegan con los mismos métodos que usa la aplicación:
    // crear, ubicar los barcos, librar y jugar rondas. Nunca se cambia el estado a mano.
    // Flota de tres barcos de distinto tamaño (Crucero, Submarino y Destructor); las cantidades
    // van en el orden de los tipos: Portaaviones, Acorazado, Crucero, Submarino, Destructor.

    // Táctica 2 = Caza y ataque. Dos rondas disparando al agua enemiga.
    private static void loadBattleInCombat(Facade facade) throws BattleException {
        Battle battle = createBattleInCombat(facade, "Pacifico", 2, 10, 10);
        fireAtWater(battle, 2);
    }

    // Táctica 1 = Espiral. Se disparan todas las partes de barco enemigas: con 6 partes la máquina
    // hace como mucho 5 disparos, así que el humano gana seguro.
    private static void loadWonBattle(Facade facade) throws BattleException {
        Battle battle = createBattleInCombat(facade, "Indico", 1, 8, 12);
        fireAtShips(battle);
    }

    // Táctica 0 = Secuencial. Los barcos humanos están abajo a la izquierda, donde Secuencial empieza
    // a disparar; el humano dispara al agua hasta perder.
    private static void loadLostBattle(Facade facade) throws BattleException {
        Battle battle = createBattleInCombat(facade, "Artico", 0, 9, 9);
        fireAtWater(battle, 9 * 9);
    }

    // Se ubican en el orden de los pendientes (de mayor a menor), horizontales y separados.
    private static Battle createBattleInCombat(Facade facade, String place, int tacticIndex,
            int rows, int columns) throws BattleException {
        Battle battle = facade.createBattle(place, tacticIndex, rows, columns, Arrays.asList(0, 0, 1, 1, 1));
        battle.deployShip(0, 0, Orientation.Horizontal);
        battle.deployShip(2, 0, Orientation.Horizontal);
        battle.deployShip(4, 0, Orientation.Horizontal);
        battle.startCombat();
        return battle;
    }

    // el humano dispara a celdas enemigas sin barco, hasta cumplir las rondas o perder la batalla
    private static void fireAtWater(Battle battle, int rounds) throws BattleException {
        int fired = 0;
        for (Cell cell : battle.getMachineOcean().allCells()) {
            if (fired < rounds && !battle.isLost() && !cell.hasShip()) {
                fire(battle, cell);
                fired++;
            }
        }
    }

    // el humano dispara a todas las celdas enemigas con barco
    private static void fireAtShips(Battle battle) throws BattleException {
        for (Cell cell : battle.getMachineOcean().allCells()) {
            if (cell.hasShip()) {
                fire(battle, cell);
            }
        }
    }

    // una ronda del humano disparando a esa celda
    private static void fire(Battle battle, Cell cell) throws BattleException {
        battle.playRound(battle.getRoundNumber(), cell.getRow(), cell.getColumn());
    }
}
