package ort.da.obligatorioDA.dtos;

public class OperationsLobbyDto {
    private final int wonCount;
    private final int lostCount;
    private final int finishedCount;
    private final int successRate;

    public OperationsLobbyDto(int wonCount, int lostCount, int finishedCount, double successRate) {
        this.wonCount = wonCount;
        this.lostCount = lostCount;
        this.finishedCount = finishedCount;
        this.successRate = (int) Math.round(successRate); // la letra lo muestra entero ("##%"); así la vista no calcula nada
    }

    public int getWonCount() {
        return wonCount;
    }

    public int getLostCount() {
        return lostCount;
    }

    public int getFinishedCount() {
        return finishedCount;
    }

    public int getSuccessRate() {
        return successRate;
    }
}
