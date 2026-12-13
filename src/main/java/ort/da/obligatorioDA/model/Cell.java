package ort.da.obligatorioDA.model;

import ort.da.obligatorioDA.exceptions.BattleException;

public class Cell {

    private final int row;
    private final int column;
    private Ship ship; 
    private boolean isHit;
    private boolean revealed;


    public Cell(int r, int c){
        this.row=r;
        this.column=c;
    }
    
    public int getRow() {
        return row;
    }
    public int getColumn() {
        return column;
    }

    // true si hay un barco ocupando esta celda; lo usa Ocean para validar la ubicación.
    public boolean hasShip() {
        return ship != null;
    }


    public void placeShip(Ship ship) {
        this.ship = ship;
    }
    public boolean isHit() {
        return isHit;
    }

    // al perder se muestran las partes de barco que no se habían descubierto
    public void reveal() {
        if (hasShip() && !isHit) {
            revealed = true;
        }
    }

    // lo que ve el dueño: sus barcos y los disparos que recibió
    public CellMark ownMark() {
        if (isHit) return shotMark();
        return hasShip() ? CellMark.SHIP : CellMark.EMPTY;
    }

    // lo que ve el rival: los disparos y, al perder, los barcos revelados
    public CellMark enemyMark() {
        if (isHit) return shotMark();
        return revealed ? CellMark.SHIP : CellMark.EMPTY;
    }

    // la letra: al disparar "la celda queda marcada"; los dos la ven igual
    private CellMark shotMark() {
        return hasShip() ? CellMark.HIT : CellMark.WATER;
    }

    // impactada con un barco que todavía no se hundió: es información pública para las tácticas
    public boolean isWounded() {
        return isHit && hasShip() && !ship.isSunk();
    }

    public void receiveShot() throws BattleException {
        if (isHit) throw new BattleException("Ya disparó a esta celda");
        isHit = true;
    }
}
