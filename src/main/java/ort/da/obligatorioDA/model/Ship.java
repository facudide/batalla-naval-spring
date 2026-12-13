package ort.da.obligatorioDA.model;
import java.util.ArrayList;
import java.util.List;

public class Ship {

    private final ShipType type;
    private final List<Cell> cells = new ArrayList<>();

    public Ship(ShipType type) {
        this.type = type;
    }

    public void addCell(Cell cell) {
        cells.add(cell);
    }

    public boolean isSunk() {
    for (Cell c : cells) {
        if (!c.isHit()) return false;
    }
    return true;
    }

    public int getHealthyCells() {
     int amount=0;
     for(Cell c : cells){
        if(!c.isHit()){
            amount++;
        }
     }
     return  amount;
    }

    public void reveal() {
        for (Cell c : cells) {
            c.reveal();
        }
    }

    public int getShipSize() {
        return type.getSize();
    }

 
    
    
}
