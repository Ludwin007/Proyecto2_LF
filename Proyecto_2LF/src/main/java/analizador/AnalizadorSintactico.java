/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package analizador;

import java.util.*;

/**
 *
 * @author ludwi
 */

public class AnalizadorSintactico {
    private List<Token> tokens;
    private int posicion;
    private Map<String, Variable> tablaVariables;
    private List<ErrorSintactico> errores;
    private StringBuilder consola;
    
    public AnalizadorSintactico(List<Token> tokens) {
        this.tokens = filtrarTokens(tokens);
        this.posicion = 0;
        this.tablaVariables = new HashMap<>();
        this.errores = new ArrayList<>();
        this.consola = new StringBuilder();
    }
    
    private List<Token> filtrarTokens(List<Token> tokens) {
        List<Token> filtrados = new ArrayList<>();
        for (Token t : tokens) {
            if (t.getTipo() != TipoToken.COMENTARIO_LINEA && 
                t.getTipo() != TipoToken.COMENTARIO_BLOQUE) {
                filtrados.add(t);
            }
        }
        return filtrados;
    }
    
    public void analizar() {
        while (posicion < tokens.size()) {
            analizarInstruccion();
        }
    }
    
    private void analizarInstruccion() {
        Token actual = tokenActual();
        if (actual == null) return;
        
        if (actual.getLexema().equals("DEFINIR")) {
            analizarDefinicion();
        } else if (actual.getTipo() == TipoToken.IDENTIFICADOR) {
            analizarAsignacion();
        } else if (actual.getLexema().equals("ESCRIBIR") || actual.getLexema().equals("escribir")) {
            analizarEscribir();
        } else {
            String mensajeEsperado = "DEFINIR, IDENTIFICADOR o ESCRIBIR";
            agregarError("Instrucción no válida. Símbolo inesperado al inicio de la instrucción.", mensajeEsperado);
            recuperarDeErrorEnInstruccion();
        }
    }
    
    private void recuperarDeErrorEnInstruccion() {
        Set<String> puntosSincronizacion = new HashSet<>(Arrays.asList("DEFINIR", "ESCRIBIR", "escribir"));
        
        while (posicion < tokens.size()) {
            Token actual = tokenActual();
            if (actual == null) break;

            if (puntosSincronizacion.contains(actual.getLexema()) || 
                actual.getTipo() == TipoToken.IDENTIFICADOR) {
                return; 
            }
            if (actual.getLexema().equals(";")) {
                avanzar();
                return;
            }

            avanzar();
        }
    }
    
    private void analizarDefinicion() {
        avanzar();
        
        if (!verificarTipo(TipoToken.IDENTIFICADOR)) {
            agregarError("Se esperaba un identificador", "identificador");
            recuperarDeErrorEnInstruccion();
            return;
        }
        String nombreVar = tokenActual().getLexema();
        avanzar();
        
        if (!verificarLexema("COMO")) {
            agregarError("Se esperaba COMO", "COMO");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        if (!verificarTipoDato()) {
            agregarError("Se esperaba tipo de dato", "entero, numero o cadena");
            recuperarDeErrorEnInstruccion();
            return;
        }
        String tipoDato = tokenActual().getLexema();
        avanzar();
        
        if (!verificarLexema(";")) {
            agregarError("Se esperaba ;", ";");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        tablaVariables.put(nombreVar, new Variable(nombreVar, tipoDato, null));
    }
    
    private void analizarAsignacion() {
        String nombreVar = tokenActual().getLexema();
        
        if (!tablaVariables.containsKey(nombreVar)) {
            agregarError("Variable " + nombreVar + " no definida", "definir variable primero");
        }
        
        avanzar();
        
        if (!verificarLexema("=")) {
            agregarError("Se esperaba =", "=");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        Object valor = analizarExpresion();
        
        if (!verificarLexema(";")) {
            agregarError("Se esperaba ;", ";");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        if (tablaVariables.containsKey(nombreVar) && valor != null) {
            Variable var = tablaVariables.get(nombreVar);
            var.setValor(valor);
        }
    }
    
    private void analizarEscribir() {
        avanzar();
        
        if (!verificarLexema("(")) {
            agregarError("Se esperaba (", "(");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        Object valor = analizarExpresion();
        
        if (valor != null) {
            consola.append(valor.toString()).append("\n");
        }
        
        if (!verificarLexema(")")) {
            agregarError("Se esperaba )", ")");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
        
        if (!verificarLexema(";")) {
            agregarError("Se esperaba ;", ";");
            recuperarDeErrorEnInstruccion();
            return;
        }
        avanzar();
    }
    
    private Object analizarExpresion() {
        return analizarSumaResta();
    }
    
    private Object analizarSumaResta() {
        Object izq = analizarMultiplicacionDivision();
        
        while (tokenActual() != null && 
               (tokenActual().getLexema().equals("+") || tokenActual().getLexema().equals("-"))) {
            String operador = tokenActual().getLexema();
            avanzar();
            Object der = analizarMultiplicacionDivision();
            
            if (izq instanceof Number && der instanceof Number) {
                double valIzq = ((Number) izq).doubleValue();
                double valDer = ((Number) der).doubleValue();
                izq = operador.equals("+") ? valIzq + valDer : valIzq - valDer;
            }
        }
        
        return izq;
    }
    
    private Object analizarMultiplicacionDivision() {
        Object izq = analizarTermino();
        
        while (tokenActual() != null && 
               (tokenActual().getLexema().equals("*") || 
                tokenActual().getLexema().equals("/") ||
                tokenActual().getLexema().equals("%"))) {
            String operador = tokenActual().getLexema();
            avanzar();
            Object der = analizarTermino();
            
            if (izq instanceof Number && der instanceof Number) {
                double valIzq = ((Number) izq).doubleValue();
                double valDer = ((Number) der).doubleValue();
                
                if (operador.equals("*")) {
                    izq = valIzq * valDer;
                } else if (operador.equals("/")) {
                    izq = valDer != 0 ? valIzq / valDer : 0;
                } else {
                    izq = valDer != 0 ? valIzq % valDer : 0;
                }
            }
        }
        
        return izq;
    }
    
    private Object analizarTermino() {
        Token actual = tokenActual();
        if (actual == null) return null;
        
        if (actual.getTipo() == TipoToken.NUMERO) {
            avanzar();
            try {
                return Integer.parseInt(actual.getLexema());
            } catch (NumberFormatException e) {
                return 0; 
            }
        } else if (actual.getTipo() == TipoToken.DECIMAL) {
            avanzar();
            try {
                 return Double.parseDouble(actual.getLexema());
            } catch (NumberFormatException e) {
                return 0.0; 
            }
        } else if (actual.getTipo() == TipoToken.CADENA) {
            avanzar();
            return actual.getLexema().substring(1, actual.getLexema().length() - 1);
        } else if (actual.getTipo() == TipoToken.IDENTIFICADOR) {
            String nombreVar = actual.getLexema();
            avanzar();
            
            if (tablaVariables.containsKey(nombreVar)) {
                Variable var = tablaVariables.get(nombreVar);
                return var.getValor();
            } else {
                agregarError("Variable " + nombreVar + " no definida", "definir variable");
                return null;
            }
        } else if (actual.getLexema().equals("(")) {
            avanzar();
            Object valor = analizarExpresion();
            if (verificarLexema(")")) {
                avanzar();
            } else {
                 agregarError("Se esperaba )", ")");
            }
            return valor;
        }
        
        agregarError("Se esperaba un valor o variable", "NUMERO, DECIMAL, CADENA, IDENTIFICADOR o (");
        avanzar(); 
        return null;
    }
    
    private Token tokenActual() {
        if (posicion < tokens.size()) {
            return tokens.get(posicion);
        }
        return null;
    }
    
    private void avanzar() {
        posicion++;
    }
    
    private boolean verificarTipo(TipoToken tipo) {
        Token actual = tokenActual();
        return actual != null && actual.getTipo() == tipo;
    }
    
    private boolean verificarLexema(String lexema) {
        Token actual = tokenActual();
        return actual != null && actual.getLexema().equals(lexema);
    }
    
    private boolean verificarTipoDato() {
        Token actual = tokenActual();
        if (actual == null) return false;
        String lexema = actual.getLexema();
        return lexema.equals("entero") || lexema.equals("numero") || lexema.equals("cadena");
    }
    
    private void agregarError(String descripcion, String esperado) {
        Token actual = tokenActual();
        if (actual != null) {
            errores.add(new ErrorSintactico(
                actual.getLinea(),
                actual.getColumna(),
                actual.getLexema(),
                esperado,
                descripcion
            ));
        }
    }
    
    public Map<String, Variable> getTablaVariables() {
        return tablaVariables;
    }
    
    public List<ErrorSintactico> getErrores() {
        return errores;
    }
    
    public String getConsola() {
        return consola.toString();
    }
}
