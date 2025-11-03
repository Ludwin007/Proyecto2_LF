/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package analizador;
import java.util.*;

/**
 *
 * @author ludwi
 */
    
public class ParserLL1 {
    private List<Token> tokens;
    private int posicion;
    private Map<String, Map<String, String>> tablaLL1;
    private Stack<String> pila;
    private Map<String, Variable> tablaVariables;
    private List<ErrorSintactico> errores;
    private StringBuilder consola;
    private StringBuilder trazaAnalisis;
    
    public ParserLL1(List<Token> tokens) {
        this.tokens = filtrarTokens(tokens);
        this.posicion = 0;
        this.pila = new Stack<>();
        this.tablaLL1 = new HashMap<>();
        this.tablaVariables = new HashMap<>();
        this.errores = new ArrayList<>();
        this.consola = new StringBuilder();
        this.trazaAnalisis = new StringBuilder();
        construirTablaLL1();
    }
    
    private List<Token> filtrarTokens(List<Token> tokens) {
        List<Token> filtrados = new ArrayList<>();
        for (Token t : tokens) {
            if (t.getTipo() != TipoToken.COMENTARIO_LINEA && 
                t.getTipo() != TipoToken.COMENTARIO_BLOQUE) {
                filtrados.add(t);
            }
        }
        Token finCadena = new Token(TipoToken.PALABRA_RESERVADA, "$", 0, 0);
        filtrados.add(finCadena);
        return filtrados;
    }
    
    private void construirTablaLL1() {
        tablaLL1 = new HashMap<>();
        
        agregarEntrada("P", "DEFINIR", "I P");
        agregarEntrada("P", "ID", "I P");
        agregarEntrada("P", "ESCRIBIR", "I P");
        agregarEntrada("P", "escribir", "I P");
        agregarEntrada("P", "$", "ε");
        agregarEntrada("I", "DEFINIR", "D");
        agregarEntrada("I", "ID", "A");
        agregarEntrada("I", "ESCRIBIR", "E");
        agregarEntrada("I", "escribir", "E");      
        agregarEntrada("D", "DEFINIR", "DEFINIR ID COMO T ;");       
        agregarEntrada("T", "entero", "entero");
        agregarEntrada("T", "numero", "numero");
        agregarEntrada("T", "cadena", "cadena");       
        agregarEntrada("A", "ID", "ID = EXP ;");   
        agregarEntrada("E", "ESCRIBIR", "ESCRIBIR ( EXP )");
        agregarEntrada("E", "escribir", "escribir ( EXP )"); 
        agregarEntrada("EXP", "NUM", "TERM EXP'");
        agregarEntrada("EXP", "DEC", "TERM EXP'");
        agregarEntrada("EXP", "CAD", "TERM EXP'");
        agregarEntrada("EXP", "ID", "TERM EXP'");
        agregarEntrada("EXP", "(", "TERM EXP'"); 
        agregarEntrada("EXP'", "+", "+ TERM EXP'");
        agregarEntrada("EXP'", "-", "- TERM EXP'");
        agregarEntrada("EXP'", ";", "ε");
        agregarEntrada("EXP'", ")", "ε"); 
        agregarEntrada("TERM", "NUM", "FACTOR TERM'");
        agregarEntrada("TERM", "DEC", "FACTOR TERM'");
        agregarEntrada("TERM", "CAD", "FACTOR TERM'");
        agregarEntrada("TERM", "ID", "FACTOR TERM'");
        agregarEntrada("TERM", "(", "FACTOR TERM'");
        agregarEntrada("TERM'", "*", "* FACTOR TERM'");
        agregarEntrada("TERM'", "/", "/ FACTOR TERM'");
        agregarEntrada("TERM'", "%", "% FACTOR TERM'");
        agregarEntrada("TERM'", "+", "ε");
        agregarEntrada("TERM'", "-", "ε");
        agregarEntrada("TERM'", ";", "ε");
        agregarEntrada("TERM'", ")", "ε");
        agregarEntrada("FACTOR", "NUM", "NUM");
        agregarEntrada("FACTOR", "DEC", "DEC");
        agregarEntrada("FACTOR", "CAD", "CAD");
        agregarEntrada("FACTOR", "ID", "ID");
        agregarEntrada("FACTOR", "(", "( EXP )");
    }
    
    private void agregarEntrada(String noTerminal, String terminal, String produccion) {
        if (!tablaLL1.containsKey(noTerminal)) {
            tablaLL1.put(noTerminal, new HashMap<>());
        }
        tablaLL1.get(noTerminal).put(terminal, produccion);
    }
    
    public void analizar() {
        pila.push("$");
        pila.push("P");
        
        trazaAnalisis.append("TRAZA DEL ANÁLISIS LL(1)\n");
        trazaAnalisis.append("=".repeat(80)).append("\n\n");
        trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", "PILA", "ENTRADA", "PRODUCCIÓN"));
        trazaAnalisis.append("-".repeat(80)).append("\n");
        
        while (!pila.isEmpty() && posicion < tokens.size()) {
            String tope = pila.peek();
            String entrada = obtenerSimboloEntrada();
            
            String pilaStr = obtenerPilaString();
            String entradaStr = obtenerEntradaString();
            
            if (tope.equals("$") && entrada.equals("$")) {
                trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", 
                    pilaStr, entradaStr, "ACEPTAR"));
                pila.pop();
                break;
            }
            
            if (tope.equals("ε")) {
                pila.pop();
                continue;
            }
            
            if (esTerminal(tope)) {
                if (coincide(tope, entrada)) {
                    trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", 
                        pilaStr, entradaStr, "Eliminar " + tope));
                    pila.pop();
                    avanzar();
                } else {
                    String error = "Error sintáctico: se esperaba '" + tope + 
                                 "' pero se encontró '" + obtenerLexemaActual() + "'";
                    trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", 
                        pilaStr, entradaStr, error));
                    agregarError(error, tope);
                    return;
                }
            } else {
                String produccion = obtenerProduccion(tope, entrada);
                if (produccion != null) {
                    trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", 
                        pilaStr, entradaStr, tope + " -> " + produccion));
                    pila.pop();
                    apilarProduccion(produccion);
                } else {
                    String error = "Error sintáctico: no hay producción M[" + 
                                 tope + ", " + entrada + "]";
                    trazaAnalisis.append(String.format("%-30s %-30s %-30s\n", 
                        pilaStr, entradaStr, error));
                    agregarError(error, entrada);
                    return;
                }
            }
        }
        
        if (pila.isEmpty() || (pila.size() == 1 && pila.peek().equals("$"))) {
            trazaAnalisis.append("\n✅ ANÁLISIS EXITOSO - Cadena válida\n");
            realizarAnalisisSemantico();
        } else {
            trazaAnalisis.append("\n❌ ANÁLISIS FALLIDO - Cadena inválida\n");
        }
    }
    
    private String obtenerPilaString() {
        StringBuilder sb = new StringBuilder();
        List<String> elementos = new ArrayList<>(pila);
        for (int i = elementos.size() - 1; i >= 0; i--) {
            sb.append(elementos.get(i));
            if (i > 0) sb.append(" ");
        }
        return sb.toString();
    }
    
    private String obtenerEntradaString() {
        StringBuilder sb = new StringBuilder();
        for (int i = posicion; i < tokens.size() && i < posicion + 10; i++) {
            Token t = tokens.get(i);
            if (t.getLexema().equals("$")) {
                sb.append("$");
            } else {
                sb.append(t.getLexema()).append(" ");
            }
        }
        return sb.toString().trim();
    }
    
    private String obtenerSimboloEntrada() {
        if (posicion >= tokens.size()) {
            return "$";
        }    
        Token actual = tokens.get(posicion);
        
        if (actual.getLexema().equals("$")) {
            return "$";
        }
        
        switch (actual.getTipo()) {
            case IDENTIFICADOR:
                return "ID";
            case NUMERO:
                return "NUM";
            case DECIMAL:
                return "DEC";
            case CADENA:
                return "CAD";
            case PALABRA_RESERVADA:
                return actual.getLexema();
            case OPERADOR:
                return actual.getLexema();
            case PUNTUACION:
                return actual.getLexema();
            case AGRUPACION:
                return actual.getLexema();
            default:
                return actual.getLexema();
        }
    }
    
    private String obtenerLexemaActual() {
        if (posicion >= tokens.size()) {
            return "$";
        }
        return tokens.get(posicion).getLexema();
    }
    
    private boolean esTerminal(String simbolo) {
        if (simbolo.equals("$") || simbolo.equals("ε")) {
            return true;
        }
        
        String[] terminales = {
            "DEFINIR", "COMO", "ESCRIBIR", "escribir",
            "entero", "numero", "cadena",
            "ID", "NUM", "DEC", "CAD",
            "+", "-", "*", "/", "%", "=",
            "(", ")", ";", ","
        };
        
        for (String t : terminales) {
            if (t.equals(simbolo)) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean coincide(String tope, String entrada) {
        if (tope.equals(entrada)) {
            return true;
        }
        
        if (tope.equals("ID") && entrada.equals("ID")) return true;
        if (tope.equals("NUM") && entrada.equals("NUM")) return true;
        if (tope.equals("DEC") && entrada.equals("DEC")) return true;
        if (tope.equals("CAD") && entrada.equals("CAD")) return true;
        
        return false;
    }
    
    private String obtenerProduccion(String noTerminal, String terminal) {
        if (tablaLL1.containsKey(noTerminal) && 
            tablaLL1.get(noTerminal).containsKey(terminal)) {
            return tablaLL1.get(noTerminal).get(terminal);
        }
        return null;
    }
    
    private void apilarProduccion(String produccion) {
        if (produccion.equals("ε")) {
            return;
        }
        
        String[] simbolos = produccion.split(" ");
        for (int i = simbolos.length - 1; i >= 0; i--) {
            if (!simbolos[i].isEmpty() && !simbolos[i].equals("ε")) {
                pila.push(simbolos[i]);
            }
        }
    }
    
    private void avanzar() {
        posicion++;
    }
    
    private void agregarError(String descripcion, String esperado) {
        Token actual = posicion < tokens.size() ? tokens.get(posicion) : null;
        if (actual != null && !actual.getLexema().equals("$")) {
            errores.add(new ErrorSintactico(
                actual.getLinea(),
                actual.getColumna(),
                actual.getLexema(),
                esperado,
                descripcion
            ));
        }
    }
    
    private void realizarAnalisisSemantico() {
        posicion = 0;
        Stack<Object> pilaValores = new Stack<>();
        String varActual = null;
        String tipoActual = null;
        boolean enDefinicion = false;
        boolean enAsignacion = false;
        boolean enEscribir = false;
        
        while (posicion < tokens.size() - 1) {
            Token token = tokens.get(posicion);
            
            if (token.getLexema().equals("DEFINIR")) {
                enDefinicion = true;
                posicion++;
                continue;
            }
            
            if (enDefinicion && token.getTipo() == TipoToken.IDENTIFICADOR) {
                varActual = token.getLexema();
                posicion++;
                continue;
            }
            
            if (enDefinicion && token.getLexema().equals("COMO")) {
                posicion++;
                Token tipoToken = tokens.get(posicion);
                tipoActual = tipoToken.getLexema();
                tablaVariables.put(varActual, new Variable(varActual, tipoActual, null));
                enDefinicion = false;
                posicion++;
                continue;
            }
            
            if (token.getTipo() == TipoToken.IDENTIFICADOR && 
                !enEscribir && !enAsignacion) {
                Token siguiente = tokens.get(posicion + 1);
                if (siguiente.getLexema().equals("=")) {
                    varActual = token.getLexema();
                    enAsignacion = true;
                    posicion += 2;
                    Object valor = evaluarExpresion(pilaValores);
                    if (tablaVariables.containsKey(varActual)) {
                        tablaVariables.get(varActual).setValor(valor);
                    }
                    enAsignacion = false;
                    continue;
                }
            }
            
            if (token.getLexema().equals("ESCRIBIR") || token.getLexema().equals("escribir")) {
                enEscribir = true;
                posicion += 2;
                Object valor = evaluarExpresion(pilaValores);
                if (valor != null) {
                    consola.append(valor.toString()).append("\n");
                }
                enEscribir = false;
                continue;
            }
            
            posicion++;
        }
    }
    
    private Object evaluarExpresion(Stack<Object> pilaValores) {
        pilaValores.clear();
        int inicio = posicion;
        
        while (posicion < tokens.size() - 1) {
            Token token = tokens.get(posicion);
            
            if (token.getLexema().equals(";") || token.getLexema().equals(")")) {
                break;
            }
            
            if (token.getTipo() == TipoToken.NUMERO) {
                pilaValores.push(Integer.parseInt(token.getLexema()));
            } else if (token.getTipo() == TipoToken.DECIMAL) {
                pilaValores.push(Double.parseDouble(token.getLexema()));
            } else if (token.getTipo() == TipoToken.CADENA) {
                String cadena = token.getLexema();
                pilaValores.push(cadena.substring(1, cadena.length() - 1));
            } else if (token.getTipo() == TipoToken.IDENTIFICADOR) {
                if (tablaVariables.containsKey(token.getLexema())) {
                    Object valor = tablaVariables.get(token.getLexema()).getValor();
                    pilaValores.push(valor != null ? valor : 0);
                }
            }
            
            posicion++;
        }
        
        posicion = inicio;
        return evaluarExpresionCompleta();
    }
    
    private Object evaluarExpresionCompleta() {
        List<Object> valores = new ArrayList<>();
        List<String> operadores = new ArrayList<>();
        
        while (posicion < tokens.size() - 1) {
            Token token = tokens.get(posicion);
            
            if (token.getLexema().equals(";") || token.getLexema().equals(")")) {
                break;
            }
            
            if (token.getTipo() == TipoToken.NUMERO) {
                valores.add(Integer.parseInt(token.getLexema()));
            } else if (token.getTipo() == TipoToken.DECIMAL) {
                valores.add(Double.parseDouble(token.getLexema()));
            } else if (token.getTipo() == TipoToken.CADENA) {
                String cadena = token.getLexema();
                return cadena.substring(1, cadena.length() - 1);
            } else if (token.getTipo() == TipoToken.IDENTIFICADOR) {
                if (tablaVariables.containsKey(token.getLexema())) {
                    Object valor = tablaVariables.get(token.getLexema()).getValor();
                    valores.add(valor != null ? valor : 0);
                }
            } else if (token.getLexema().matches("[+\\-*/]")) {
                operadores.add(token.getLexema());
            }
            
            posicion++;
        }
        
        for (int i = 0; i < operadores.size(); i++) {
            if (operadores.get(i).equals("*") || operadores.get(i).equals("/")) {
                Object izq = valores.get(i);
                Object der = valores.get(i + 1);
                double resultado = 0;
                
                if (operadores.get(i).equals("*")) {
                    resultado = ((Number) izq).doubleValue() * ((Number) der).doubleValue();
                } else {
                    resultado = ((Number) izq).doubleValue() / ((Number) der).doubleValue();
                }
                
                valores.set(i, resultado);
                valores.remove(i + 1);
                operadores.remove(i);
                i--;
            }
        }
        
        Object resultado = valores.get(0);
        for (int i = 0; i < operadores.size(); i++) {
            Object siguiente = valores.get(i + 1);
            
            if (operadores.get(i).equals("+")) {
                resultado = ((Number) resultado).doubleValue() + ((Number) siguiente).doubleValue();
            } else if (operadores.get(i).equals("-")) {
                resultado = ((Number) resultado).doubleValue() - ((Number) siguiente).doubleValue();
            }
        }
        
        return resultado;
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
    
    public String getTrazaAnalisis() {
        return trazaAnalisis.toString();
    }
    
    public Map<String, Map<String, String>> getTablaLL1() {
        return tablaLL1;
    }
}