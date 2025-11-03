package analizador;

import java.io.*;
import java.util.*;

%%

%class AnalizadorLexico
%public
%unicode
%line
%column
%type Token

%{
    private List<Token> tokens = new ArrayList<>();
    private List<ErrorLexico> errores = new ArrayList<>();
    
    public List<Token> getTokens() {
        return tokens;
    }
    
    public List<ErrorLexico> getErrores() {
        return errores;
    }
    
    public int getLinea() {
        return yyline + 1;
    }
    
    public int getColumna() {
        return yycolumn + 1;
    }
    
    private Token crearToken(TipoToken tipo, String lexema) {
        Token t = new Token(tipo, lexema, getLinea(), getColumna());
        tokens.add(t);
        return t;
    }
    
    private void registrarError(String lexema) {
        errores.add(new ErrorLexico(lexema, getLinea(), getColumna()));
    }
%}

LETRA = [a-zA-Z]
DIGITO = [0-9]
ESPACIO = [ \t\r\n]
IDENTIFICADOR = {LETRA}({LETRA}|{DIGITO})*
NUMERO = {DIGITO}+
DECIMAL = {DIGITO}+"."{DIGITO}+
COMENTARIO_LINEA = "//"[^\r\n]*
COMENTARIO_BLOQUE = "/*"([^*]|\*+[^*/])*\*+"/"
CADENA = \"[^\"]*\"

%%

<YYINITIAL> {
    {ESPACIO}               { }
    
    "SI"                    { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "si"                    { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "ENTONCES"              { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "entonces"              { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "entero"                { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "numero"                { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "cadena"                { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "ESCRIBIR"              { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "escribir"              { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "DEFINIR"               { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    "COMO"                  { return crearToken(TipoToken.PALABRA_RESERVADA, yytext()); }
    
    {COMENTARIO_LINEA}      { return crearToken(TipoToken.COMENTARIO_LINEA, yytext()); }
    {COMENTARIO_BLOQUE}     { return crearToken(TipoToken.COMENTARIO_BLOQUE, yytext()); }
    
    {CADENA}                { return crearToken(TipoToken.CADENA, yytext()); }
    {DECIMAL}               { return crearToken(TipoToken.DECIMAL, yytext()); }
    {NUMERO}                { return crearToken(TipoToken.NUMERO, yytext()); }
    {IDENTIFICADOR}         { return crearToken(TipoToken.IDENTIFICADOR, yytext()); }
    
    "+"                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    "-"                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    "*"                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    "/"                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    "%"                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    "="                     { return crearToken(TipoToken.OPERADOR, yytext()); }
    
    "."                     { return crearToken(TipoToken.PUNTUACION, yytext()); }
    ","                     { return crearToken(TipoToken.PUNTUACION, yytext()); }
    ";"                     { return crearToken(TipoToken.PUNTUACION, yytext()); }
    ":"                     { return crearToken(TipoToken.PUNTUACION, yytext()); }
    
    "("                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    ")"                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    "["                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    "]"                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    "{"                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    "}"                     { return crearToken(TipoToken.AGRUPACION, yytext()); }
    
    [^]                     { registrarError(yytext()); }
}

<<EOF>>                     { return null; }
