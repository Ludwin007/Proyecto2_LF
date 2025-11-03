/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package analizador;

/**
 *
 * @author ludwi
 */

public class ErrorSintactico {
    private int linea;
    private int columna;
    private String simbolo;
    private String esperado;
    private String descripcion;
    
    public ErrorSintactico(int linea, int columna, String simbolo, String esperado, String descripcion) {
        this.linea = linea;
        this.columna = columna;
        this.simbolo = simbolo;
        this.esperado = esperado;
        this.descripcion = descripcion;
    }
    
    public int getLinea() {
        return linea;
    }
    
    public int getColumna() {
        return columna;
    }
    
    public String getSimbolo() {
        return simbolo;
    }
    
    public String getEsperado() {
        return esperado;
    }
    
    public String getDescripcion() {
        return descripcion;
    }
}
