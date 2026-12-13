package ort.da.obligatorioDA.model;

import java.util.List;

import ort.da.obligatorioDA.exceptions.BattleException;

public class Player {
    private final Fleet fleet;
    private final Ocean ocean;

    public Player(Fleet fleet, Ocean ocean) {
        this.fleet = fleet;
        this.ocean = ocean;
    }

    public Ocean getOcean() {
        return ocean;
    }


    public void deployShip(ShipType type, int row, int column, Orientation orientation)throws BattleException{
    fleet.addShip(ocean.place(type,row,column,orientation));
    }


    // el jugador tiene el océano y la flota: anota el disparo y la flota anota lo que se hundió
    public void receiveShot(int row, int column) throws BattleException {
        ocean.receiveShot(row, column);
        fleet.updateSunk();
    }

    public int damagedParts() {
        return fleet.damagedParts();
    }

    public List<Integer> sunkSizes() {
        return fleet.sunkSizes();
    }

    public boolean isDefeated() {
        return fleet.isSunk();
    }

    public void revealFleet() {
        fleet.revealAll();
    }

    // ubica toda la flota al azar, en el orden recibido (FleetConfig ya la da de mayor a menor)
    public void deployShipsRandomly(List<ShipType> types) throws BattleException {
        for (ShipType type : types) {
            fleet.addShip(ocean.placeRandomly(type));
        }
    }
}
