package ort.da.obligatorioDA.dtos;

import java.util.List;

import ort.da.obligatorioDA.model.Battle;

// Datos de texto de la pantalla del CU03: lugar, ronda, estado y bajas enemigas ya formateadas.
public class BattleViewDto {
    private final String place;
    private final int round;
    private final String state;
    private final String enemyCasualties;

    public BattleViewDto(Battle battle) {
        this.place = battle.getPlace();
        this.round = battle.getRoundNumber();
        this.state = battle.getStateName();
        this.enemyCasualties = formatCasualties(battle.enemyCasualties());
    }

    // Formato de la letra: una llave por barco hundido con su tamaño, en orden: "{4} {1} {2}".
    // Sin bajas queda vacío y el componente muestra "Ninguna".
    private String formatCasualties(List<Integer> sizes) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                text.append(" ");
            }
            text.append("{").append(sizes.get(i)).append("}");
        }
        return text.toString();
    }

    public String getPlace() {
        return place;
    }

    public int getRound() {
        return round;
    }

    public String getState() {
        return state;
    }

    public String getEnemyCasualties() {
        return enemyCasualties;
    }
}
