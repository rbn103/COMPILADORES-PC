package controlador;

import modelo.AnalizadorLexico;
import modelo.TablaSimbolos;
import modelo.Tokens;
import vista.VistaLexico;

import java.util.ArrayList;

public class ControladorLexico {
    private VistaLexico vista;
    private ArrayList<Tokens> listaTokens;
    private TablaSimbolos tablaSimbolos;

    public ControladorLexico(VistaLexico vista) {
        this.vista = vista;
        this.listaTokens = new ArrayList<>();
        this.tablaSimbolos = new TablaSimbolos();
    }

    public void analizarCodigo() {
        listaTokens.clear();
        vista.limpiarConsola();

        String codigo = vista.getCodigo();

        if (codigo.trim().isEmpty()) {
            vista.mostrarMensaje("Por favor ingrese código para analizar");
            return;
        }

        // Analizar léxicamente
        AnalizadorLexico analizador = new AnalizadorLexico(listaTokens);
        analizador.analizar(codigo);

        // Construir tabla de símbolos
        construirTablaSimbolos();

        // Mostrar resultados
        mostrarResultados();
    }

    private void construirTablaSimbolos() {
        tablaSimbolos = new TablaSimbolos();

        for (Tokens token : listaTokens) {
            if (token.getNumero_token() == AnalizadorLexico.TOKEN_IDENTIFICADOR) {
                tablaSimbolos.agregar(token.getLexema(), "identificador",
                        token.getFila(), token.getColumna());
            }
        }
    }

    private void mostrarResultados() {
        StringBuilder resultado = new StringBuilder();

        resultado.append("=== ANÁLISIS LÉXICO ===\n");
        resultado.append(String.format("%-5s %-20s %-15s %-10s %-10s\n",
                "#", "LEXEMA", "TIPO", "FILA", "COLUMNA"));
        resultado.append("--------------------------------------------------------\n");

        int contadorTokens = 0;
        int errores = 0;

        for (int i = 0; i < listaTokens.size(); i++) {
            Tokens token = listaTokens.get(i);

            if (token.getNumero_token() == AnalizadorLexico.TOKEN_ERROR) {
                errores++;
                resultado.append(String.format("%-5d %-20s %-15s %-10d %-10d\n",
                        i+1, ">>> ERROR: " + token.getLexema(), "error",
                        token.getFila(), token.getColumna()));
            } else {
                contadorTokens++;
                String lexemaMostrar = token.getLexema().length() > 20 ?
                        token.getLexema().substring(0, 17) + "..." : token.getLexema();
                resultado.append(String.format("%-5d %-20s %-15s %-10d %-10d\n",
                        i+1, lexemaMostrar, token.getTipo(),
                        token.getFila(), token.getColumna()));
            }
        }

        // Resumen
        resultado.append("\n=== RESUMEN ===\n");
        resultado.append("Total de tokens: " + listaTokens.size() + "\n");
        resultado.append("modelo.Tokens válidos: " + contadorTokens + "\n");
        resultado.append("Errores encontrados: " + errores + "\n");

        // Tabla de símbolos
        resultado.append(tablaSimbolos.obtenerReporte());

        if (errores > 0) {
            resultado.append("\nSe encontraron errores léxicos. Revise el código.\n");
        } else {
            resultado.append("\nAnálisis léxico completado sin errores.\n");
        }

        vista.setTextoConsola(resultado.toString());
    }
}