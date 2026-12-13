package ort.da.obligatorioDA.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

import ort.da.obligatorioDA.exceptions.BattleException;

public class Ocean {
    private final int rows;
    private final int columns;
    private final Cell[][] cells;

    public Ocean(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        this.cells = new Cell[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                cells[r][c] = new Cell(r, c);
            }
        }
    }
    

    public int getRows() { return rows; }
    public int getColumns() { return columns; }

    public boolean isInside(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    public Cell getCell(int row, int column) {
        return cells[row][column];
    }

    public static void validateDimensions(int rows, int columns) throws BattleException {
        if (rows < 6 || rows > 12) {
            throw new BattleException("El número de filas debe estar entre 6 y 12");
        }

        if (columns < 6 || columns > 12) {
            throw new BattleException("El número de columnas debe estar entre 6 y 12");
        }
    }

    public void receiveShot(int row, int column) throws BattleException {
        if (!isInside(row, column)) throw new BattleException("Disparo fuera de los límites del océano");
        cells[row][column].receiveShot();
    }


    
    public Ship place(ShipType st, int row, int col, Orientation orientation) throws BattleException {
        checkPlacement(st, row, col, orientation);
        Ship newShip = new Ship(st);
        for (int i = 0; i < st.getSize(); i++) {
            Cell cell = cells[row + i * orientation.getRowStep()][col + i * orientation.getColumnStep()]; // calcula la celda i del barco
            cell.placeShip(newShip);                                                                      //avanzando i pasos en base a la orientacion 
            newShip.addCell(cell);
        }
        return newShip;
    }


    // Valida si un barco se puede ubicar, Recorre las celdas que ocuparia, y por cada una va checkeando, si se cumple alguna condicion, manda el error 
    private void checkPlacement(ShipType type, int row, int column, Orientation orientation) throws BattleException {
        for (int i = 0; i < type.getSize(); i++) {
            int r = row + i * orientation.getRowStep();
            int c = column + i * orientation.getColumnStep();
            if (!isInside(r, c)) throw new BattleException("El barco queda fuera del océano");
            if (cells[r][c].hasShip()) throw new BattleException("El barco se superpone con otro barco");
            if (touchesShip(r, c)) throw new BattleException("El barco toca a otro barco");
        }
    }

    //ta y aca checkea lo de que no hayan barcos al rededor , o lo que decia la letra
    private boolean touchesShip(int row, int column) {
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = column - 1; c <= column + 1; c++) {
                boolean isSameCell = (r == row && c == column);
                if (!isSameCell && isInside(r, c) && cells[r][c].hasShip()) return true;
            }
        }
        return false;
    }

    // mezcla  las celdas y prueba cada una como proa, en horizontal y en vertical.
    // El primer place que no tira error es el que queda. Si no entra en ninguna, error.
    public Ship placeRandomly(ShipType type) throws BattleException {
        List<Cell> candidates = allCells();
        Collections.shuffle(candidates);
        for (Cell cell : candidates) {
            for (Orientation orientation : Orientation.values()) {
                try {
                    return place(type, cell.getRow(), cell.getColumn(), orientation);
                } catch (BattleException e) {
                    // aca el error no es grave, solo significa que no entra, se prueba la siguiente
                }
            }
        }
        throw new BattleException("No hay lugar en el océano para ubicar el barco");
    }

    
    public List<Cell> allCells() {
        List<Cell> result = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                result.add(cells[r][c]);
            }
        }
        return result;
    }

    // lo que les preguntan las tácticas
    public boolean isFree(int row, int column) {
        return isInside(row, column) && !cells[row][column].isHit();
    }

    public boolean isWounded(int row, int column) {
        return isInside(row, column) && cells[row][column].isWounded();
    }

    // celdas sin disparar, de abajo hacia arriba y de izquierda a derecha; si no queda ninguna, error
    public List<Cell> freeCells() throws BattleException {
        List<Cell> result = new ArrayList<>();
        for (Cell cell : allCells()) {
            if (!cell.isHit()) result.add(cell);
        }
        if (result.isEmpty()) throw new BattleException("No quedan celdas para disparar");
        return result;
    }

    // impactadas con un barco que todavía no se hundió
    public List<Cell> woundedCells() {
        List<Cell> result = new ArrayList<>();
        for (Cell cell : allCells()) {
            if (cell.isWounded()) result.add(cell);
        }
        return result;
    }

}
