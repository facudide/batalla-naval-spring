package ort.da.obligatorioDA.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ort.da.obligatorioDA.exceptions.BattleException;

public class SetupSystem {
    private static final int PLACE_LENGTH = 6;

    private final Random random = new Random();
    private final List<ShipType> shipTypes = new ArrayList<>();
    private final List<TacticType> tacticTypes = new ArrayList<>();

    public void addShipType(ShipType shipType) {
        shipTypes.add(shipType);
    }

    public void addTactic(TacticType tacticType) {
        tacticTypes.add(tacticType);
    }

    // copias: quien recibe la lista no puede modificar el catálogo
    public List<ShipType> getShipTypes() {
        return new ArrayList<>(shipTypes);
    }

    public List<TacticType> getTactics() {
        return new ArrayList<>(tacticTypes);
    }

    // tacticIndex y quantities vienen en el orden de getTactics() y getShipTypes() (lo que muestra la vista)
    public Battle createBattle(String place, int tacticIndex, int rows, int columns,
            List<Integer> quantities) throws BattleException {
        TacticType type = tacticTypes.get(tacticIndex);
        Tactic tactic = TacticFactory.createTactic(type);
        FleetConfig fleetConfig = buildFleetConfig(quantities);
        place = resolvePlace(place);
        validatePlaceNotRepeated(place);
        Ocean.validateDimensions(rows, columns);
        fleetConfig.validate();
        fleetConfig.validateDensity(rows, columns);

        Battle battle = buildBattle(place, tactic, rows, columns, fleetConfig);
        Facade.getInstance().addBattle(battle); // un sistema que necesita a otro lo pide a la Fachada
        return battle;
    }

    // SetupSystem conoce los tipos de barco, así que él arma la configuración a partir de las cantidades
    private FleetConfig buildFleetConfig(List<Integer> quantities) {
        FleetConfig fleetConfig = new FleetConfig();
        for (int i = 0; i < shipTypes.size(); i++) {
            fleetConfig.setQuantity(shipTypes.get(i), quantities.get(i));
        }
        return fleetConfig;
    }

    // si no escribió lugar, se genera uno al azar
    private String resolvePlace(String place) {
        if (place == null || place.trim().isEmpty()) {
            return generatePlace();
        }
        return place.trim();
    }

    private String generatePlace() {
        String place;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < PLACE_LENGTH; i++) {
                sb.append((char) ('A' + random.nextInt(26)));
            }
            place = sb.toString();
        } while (Facade.getInstance().existsPlace(place));
        return place;
    }

    private void validatePlaceNotRepeated(String place) throws BattleException {
        if (Facade.getInstance().existsPlace(place)) {
            throw new BattleException(
                    "No se puede librar más de una batalla en el mismo lugar, cambie de nombre");
        }
    }

    private Battle buildBattle(String place, Tactic tactic, int rows, int columns,
            FleetConfig fleetConfig) throws BattleException {
        Player human = new Player(new Fleet(), new Ocean(rows, columns));
        Player machine = new Player(new Fleet(), new Ocean(rows, columns));
        machine.deployShipsRandomly(fleetConfig.toShipTypes());

        return new Battle(place, human, machine, tactic, fleetConfig);
    }
}   