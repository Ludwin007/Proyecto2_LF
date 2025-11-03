/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package analizador;

/**
 *
 * @author ludwi
 */

public enum TipoToken {
    IDENTIFICADOR,
    NUMERO,
    DECIMAL,
    CADENA,
    PALABRA_RESERVADA,
    PUNTUACION,
    OPERADOR,
    AGRUPACION,
    COMENTARIO_LINEA,
    COMENTARIO_BLOQUE,
    ERROR
}
