/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package analizador;

/**
 *
 * @author ludwi
 */
public class ErrorLexico {
    private String simbolo;
    private int linea;
    private int columna;
    
    public ErrorLexico(String simbolo, int linea, int columna) {
        this.simbolo = simbolo;
        this.linea = linea;
        this.columna = columna;
    }
    
    public String getSimbolo() {
        return simbolo;
    }
    
    public int getLinea() {
        return linea;
    }
    
    public int getColumna() {
        return columna;
    }
    
    public String getDescripcion() {
        return "Caracter no permitido en el alfabeto";
    }
}
