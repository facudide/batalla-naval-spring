package ort.da.obligatorioDA.dtos;

// Parámetro del comando "inicializar" de BattleShipBoard.js.

public class InicializarDto {
    private final int numeroCeldasVerticales;
    private final int numeroCeldasHorizontales;
    private final String escuchadorOceanoPropio;
    private final String escuchadorOceanoEnemigo;

    public InicializarDto(int numeroCeldasVerticales, int numeroCeldasHorizontales,
            String escuchadorOceanoPropio, String escuchadorOceanoEnemigo) {
        this.numeroCeldasVerticales = numeroCeldasVerticales;
        this.numeroCeldasHorizontales = numeroCeldasHorizontales;
        this.escuchadorOceanoPropio = escuchadorOceanoPropio;
        this.escuchadorOceanoEnemigo = escuchadorOceanoEnemigo;
    }

    public int getNumeroCeldasVerticales() {
        return numeroCeldasVerticales;
    }

    public int getNumeroCeldasHorizontales() {
        return numeroCeldasHorizontales;
    }

    public String getEscuchadorOceanoPropio() {
        return escuchadorOceanoPropio;
    }

    public String getEscuchadorOceanoEnemigo() {
        return escuchadorOceanoEnemigo;
    }
}
