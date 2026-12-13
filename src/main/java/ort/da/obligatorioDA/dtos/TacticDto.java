package ort.da.obligatorioDA.dtos;

import ort.da.obligatorioDA.model.TacticType;

public class TacticDto {
    private final String name;

    public TacticDto(TacticType tacticType) {
        this.name = tacticType.getName();
    }

    public String getName() {
        return name;
    }
}
