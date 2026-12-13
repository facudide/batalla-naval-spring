package ort.da.obligatorioDA.dtos;

// Parámetro de "mostrarAguasPropias" / "mostrarAguasEnemigas" de BattleShipBoard.js.
public class ValorDto {
    private final int coordenadaVertical;
    private final int coordenadaHorizontal;
    private final String valor;

    public ValorDto(int coordenadaVertical, int coordenadaHorizontal, String valor) {
        this.coordenadaVertical = coordenadaVertical;
        this.coordenadaHorizontal = coordenadaHorizontal;
        this.valor = valor;
    }

    public int getCoordenadaVertical() {
        return coordenadaVertical;
    }

    public int getCoordenadaHorizontal() {
        return coordenadaHorizontal;
    }

    public String getValor() {
        return valor;
    }
}
