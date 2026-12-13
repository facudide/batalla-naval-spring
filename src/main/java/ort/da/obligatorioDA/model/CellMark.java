package ort.da.obligatorioDA.model;

// Lo que se ve en una celda. Cada valor guarda el texto que entiende BattleShipBoard.js.
public enum CellMark {
    SHIP("barco"),
    WATER("agua"),
    HIT("impacto"),
    EMPTY("nada");

    private final String label;

    CellMark(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
