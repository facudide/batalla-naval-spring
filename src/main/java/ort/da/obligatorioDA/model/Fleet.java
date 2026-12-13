package ort.da.obligatorioDA.model;
import java.util.ArrayList;
import java.util.List;
public class Fleet {

    private final List<Ship> ships = new ArrayList<>();
    private final List<Ship> sunkShips = new ArrayList<>();

    public void addShip(Ship ship) {
        ships.add(ship);
    }
    
    // se llama después de cada disparo
    public void updateSunk() {
        for (Ship s : ships) {
            if (s.isSunk() && !sunkShips.contains(s)) {
                sunkShips.add(s);
            }
        }
    }

    // tamaños de los barcos hundidos
    public List<Integer> sunkSizes() {
        List<Integer> sizes = new ArrayList<>();
        for (Ship s : sunkShips) {
            sizes.add(s.getShipSize());
        }
        return sizes;
    }

    public void revealAll() {
        for (Ship s : ships) {
            s.reveal();
        }
    }

    public  boolean isSunk(){
        for(Ship s : ships){
            if(!s.isSunk()) return  false;
        }
        return  true;
    }

    public  int healthyParts(){
        int amount = 0;
        for(Ship s : ships){
            amount+=s.getHealthyCells();
        }
        return  amount;
    }

    // partes alcanzadas; sirve para la integridad sobre la flota configurada
    public int damagedParts() {
        return totalParts() - healthyParts();
    }

    public  int totalParts(){
        int amount= 0;
        for(Ship s : ships){
            amount+= s.getShipSize();
        }
        return  amount;
    }



}
