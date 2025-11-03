/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package analizador;

/**
 *
 * @author ludwi
 */

public class Variable {
    private String nombre;
    private String tipo;
    private Object valor;
    
    public Variable(String nombre, String tipo, Object valor) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.valor = valor;
    }
    
    public String getNombre() {
        return nombre;
    }
    
    public String getTipo() {
        return tipo;
    }
    
    public Object getValor() {
        return valor;
    }
    
    public void setValor(Object valor) {
        this.valor = valor;
    }
    
    public String getValorString() {
        return valor != null ? valor.toString() : "null";
    }
}
