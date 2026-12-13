package ort.da.obligatorioDA.model;

public class TacticFactory {

  
    public static Tactic createTactic(TacticType type) {
        switch (type.getName()) {
            case "Secuencial":
                return new Sequential();
            case "Espiral":
                return new Spiral();
            case "Caza y ataque":
                return new HuntAndAttack();
            default:
                return new Sequential();
        }
    }
}
