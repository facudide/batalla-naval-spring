package ort.da.obligatorioDA.model;

public enum Orientation {
    Horizontal(0,1),
    Vertical(1,0);


    //rowStep y columnStep sirven para calcular bien las coordenadas del barco a la hora de ubicarlo en las celdas
    //esto ayuda a validar mejor a la hora de hacer el posicionamiento del barco.
    private final int rowStep;
    private  final int columnStep;


    Orientation(int rowStep, int columnStep){
        this.rowStep=rowStep;
        this.columnStep= columnStep;
    }

    public  int getRowStep(){
        return rowStep;
    }

    public  int getColumnStep(){
        return  columnStep;
    }


}

