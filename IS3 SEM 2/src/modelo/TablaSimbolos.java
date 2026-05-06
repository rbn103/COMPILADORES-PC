package modelo;

import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {
    private Map<String, InfoSimbolo> tabla;

    public TablaSimbolos() {
        tabla = new HashMap<>();
    }

    public void agregar(String nombre, String tipo, int linea, int columna) {
        if (!tabla.containsKey(nombre)) {
            tabla.put(nombre, new InfoSimbolo(nombre, tipo, linea, columna));
        }
    }

    public InfoSimbolo buscar(String nombre) {
        return tabla.get(nombre);
    }

    public boolean existe(String nombre) {
        return tabla.containsKey(nombre);
    }

    public void mostrarTodos() {
        for (InfoSimbolo info : tabla.values()) {
            System.out.println(info);
        }
    }

    public String obtenerReporte() {
        StringBuilder reporte = new StringBuilder();
        reporte.append("\n--- Tabla de Símbolos ---\n");
        reporte.append(String.format("%-20s %-15s %-10s %-10s\n", "Nombre", "Tipo", "Línea", "Columna"));
        reporte.append("------------------------------------------------\n");

        for (InfoSimbolo info : tabla.values()) {
            reporte.append(String.format("%-20s %-15s %-10d %-10d\n",
                    info.nombre, info.tipo, info.lineaDeclaracion, info.columnaDeclaracion));
        }
        return reporte.toString();
    }

    class InfoSimbolo {
        String nombre;
        String tipo;
        int lineaDeclaracion;
        int columnaDeclaracion;

        InfoSimbolo(String nombre, String tipo, int linea, int columna) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.lineaDeclaracion = linea;
            this.columnaDeclaracion = columna;
        }

        @Override
        public String toString() {
            return "InfoSimbolo{" + "nombre=" + nombre + ", tipo=" + tipo +
                    ", linea=" + lineaDeclaracion + ", columna=" + columnaDeclaracion + '}';
        }
    }
}