package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AnalizadorLexico {
    private ArrayList<Tokens> lista_token;
    private Map<String, Integer> palabrasReservadas;
    private int lineaActual;
    private int columnaActual;
    private StringBuffer buffer;
    private int posicion;
    private String codigo;

    // Códigos para tokens
    public static final int TOKEN_IDENTIFICADOR = 1;
    public static final int TOKEN_ENTERO = 2;
    public static final int TOKEN_DECIMAL = 3;
    public static final int TOKEN_CADENA = 4;
    public static final int TOKEN_OPERADOR = 5;
    public static final int TOKEN_DELIMITADOR = 6;
    public static final int TOKEN_PALABRA_RESERVADA = 7;
    public static final int TOKEN_ERROR = 99;

    private static final String OPERADORES = "+-*/%=<>!&|";

    private static final String DELIMITADORES = ";,.:(){}[]";

    public AnalizadorLexico(ArrayList<Tokens> lista_token) {
        this.lista_token = lista_token;
        inicializarPalabrasReservadas();
    }

    private void inicializarPalabrasReservadas() {
        palabrasReservadas = new HashMap<>();
        palabrasReservadas.put("if", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("else", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("while", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("for", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("do", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("switch", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("case", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("break", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("continue", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("return", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("int", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("float", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("double", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("char", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("void", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("public", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("private", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("protected", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("class", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("new", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("true", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("false", TOKEN_PALABRA_RESERVADA);
        palabrasReservadas.put("null", TOKEN_PALABRA_RESERVADA);
    }

    public void analizar(String codigo) {
        lista_token.clear();
        this.codigo = codigo;
        lineaActual = 1;
        columnaActual = 1;
        posicion = 0;

        while (posicion < codigo.length()) {
            char c = obtenerCaracterActual();

            if (Character.isWhitespace(c)) {
                manejarEspacioBlanco();
            } else if (Character.isLetter(c) || c == '_') {
                manejarIdentificador();
            } else if (Character.isDigit(c)) {
                manejarNumero();
            } else if (c == '"') {
                manejarCadena();
            } else if (esOperador(c)) {
                manejarOperador();
            } else if (esDelimitador(c)) {
                manejarDelimitador();
            } else if (c == '/') {
                manejarComentario();
            } else {
                agregarError("Caracter no reconocido: " + c);
                posicion++;
                columnaActual++;
            }
        }
    }

    private char obtenerCaracterActual() {
        return codigo.charAt(posicion);
    }

    private char obtenerSiguienteCaracter() {
        if (posicion + 1 < codigo.length()) {
            return codigo.charAt(posicion + 1);
        }
        return '\0';
    }

    private void manejarEspacioBlanco() {
        char c = obtenerCaracterActual();
        if (c == '\n') {
            lineaActual++;
            columnaActual = 1;
        } else {
            columnaActual++;
        }
        posicion++;
    }

    private void manejarIdentificador() {
        int inicio = posicion;
        int inicioColumna = columnaActual;

        while (posicion < codigo.length()) {
            char c = obtenerCaracterActual();
            if (Character.isLetterOrDigit(c) || c == '_') {
                posicion++;
                columnaActual++;
            } else {
                break;
            }
        }

        String lexema = codigo.substring(inicio, posicion);

        if (palabrasReservadas.containsKey(lexema)) {
            agregarToken(lexema, TOKEN_PALABRA_RESERVADA, lineaActual, inicioColumna, "palabra_reservada");
        } else {
            agregarToken(lexema, TOKEN_IDENTIFICADOR, lineaActual, inicioColumna, "identificador");
        }
    }

    private void manejarNumero() {
        int inicio = posicion;
        int inicioColumna = columnaActual;
        boolean esDecimal = false;

        while (posicion < codigo.length()) {
            char c = obtenerCaracterActual();
            if (Character.isDigit(c)) {
                posicion++;
                columnaActual++;
            } else if (c == '.' && !esDecimal) {
                esDecimal = true;
                posicion++;
                columnaActual++;
            } else {
                break;
            }
        }

        String lexema = codigo.substring(inicio, posicion);

        if (esDecimal) {
            agregarToken(lexema, TOKEN_DECIMAL, lineaActual, inicioColumna, "decimal");
        } else {
            agregarToken(lexema, TOKEN_ENTERO, lineaActual, inicioColumna, "entero");
        }
    }

    private void manejarCadena() {
        int inicio = posicion;
        int inicioColumna = columnaActual;
        posicion++; // Saltar el punyo y coma inicial
        columnaActual++;

        StringBuilder cadena = new StringBuilder();
        cadena.append('"');

        while (posicion < codigo.length()) {
            char c = obtenerCaracterActual();
            cadena.append(c);

            if (c == '"') {
                posicion++;
                columnaActual++;
                agregarToken(cadena.toString(), TOKEN_CADENA, lineaActual, inicioColumna, "cadena");
                return;
            }

            if (c == '\n') {
                agregarError("Cadena no cerrada");
                return;
            }

            posicion++;
            columnaActual++;
        }

        agregarError("Cadena no cerrada");
    }

    private void manejarOperador() {
        int inicio = posicion;
        int inicioColumna = columnaActual;
        char c = obtenerCaracterActual();
        char siguiente = obtenerSiguienteCaracter();

        // Verificar operadores de dos caracteres
        String operadorDoble = "" + c + siguiente;
        if (operadorDoble.equals("==") || operadorDoble.equals("!=") ||
                operadorDoble.equals("<=") || operadorDoble.equals(">=") ||
                operadorDoble.equals("&&") || operadorDoble.equals("||") ||
                operadorDoble.equals("++") || operadorDoble.equals("--") ||
                operadorDoble.equals("+=") || operadorDoble.equals("-=") ||
                operadorDoble.equals("*=") || operadorDoble.equals("/=") ||
                operadorDoble.equals("%=")) {
            agregarToken(operadorDoble, TOKEN_OPERADOR, lineaActual, inicioColumna, "operador");
            posicion += 2;
            columnaActual += 2;
        } else {
            agregarToken(String.valueOf(c), TOKEN_OPERADOR, lineaActual, inicioColumna, "operador");
            posicion++;
            columnaActual++;
        }
    }

    private void manejarDelimitador() {
        char c = obtenerCaracterActual();
        agregarToken(String.valueOf(c), TOKEN_DELIMITADOR, lineaActual, columnaActual, "delimitador");
        posicion++;
        columnaActual++;
    }

    private void manejarComentario() {
        char siguiente = obtenerSiguienteCaracter();

        if (siguiente == '/') {
            //Comentario de línea
            while (posicion < codigo.length() && obtenerCaracterActual() != '\n') {
                posicion++;
                columnaActual++;
            }
        } else if (siguiente == '*') {
            //Comentario multilínea
            posicion += 2;
            columnaActual += 2;

            while (posicion < codigo.length()) {
                char c = obtenerCaracterActual();
                if (c == '*' && obtenerSiguienteCaracter() == '/') {
                    posicion += 2;
                    columnaActual += 2;
                    return;
                }

                if (c == '\n') {
                    lineaActual++;
                    columnaActual = 1;
                } else {
                    columnaActual++;
                }
                posicion++;
            }
            agregarError("Comentario no cerrado");
        } else {
            //Operador de división
            manejarOperador();
        }
    }

    private boolean esOperador(char c) {
        return OPERADORES.indexOf(c) != -1;
    }

    private boolean esDelimitador(char c) {
        return DELIMITADORES.indexOf(c) != -1;
    }

    private void agregarToken(String lexema, int numero_token, int fila, int columna, String tipo) {
        lista_token.add(new Tokens(lexema, numero_token, fila, columna, tipo));
    }

    private void agregarError(String mensaje) {
        lista_token.add(new Tokens(mensaje, TOKEN_ERROR, lineaActual, columnaActual, "error"));
    }
}