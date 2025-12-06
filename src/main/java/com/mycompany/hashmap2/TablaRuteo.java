package com.mycompany.hashmap2;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Equipo5
 */
public class TablaRuteo {

    private TablaHash<String, Ruta> tabla;
    private int consultasExitosas;
    private int consultasFallidas;

    /**
     * Constructor de la tabla de ruteo.
     */
    public TablaRuteo() {
        this.tabla = new TablaHash<>();
        this.consultasExitosas = 0;
        this.consultasFallidas = 0;
    }

    /**
     * Agrega o actualiza una ruta en la tabla.
     * Solo se reemplaza si la nueva tiene menor métrica.
     */
    public void agregarRuta(Ruta ruta) {
        String clave = ruta.getRedDestino();

        if (tabla.containsKey(clave)) {
            Ruta existente = tabla.get(clave);

            if (ruta.getMetrica() < existente.getMetrica()) {
                tabla.put(clave, ruta);
                System.out.println("[UPDATE] Ruta mejorada: " + clave);
            }
        } else {
            tabla.put(clave, ruta);
            System.out.println("[ADD] Nueva ruta: " + clave);
        }
    }

    /**
     * Busca la mejor ruta para una IP destino.
     */
    public Ruta buscarRuta(String ipDestino) {

        for (String red : obtenerRedesOrdenadas()) {
            if (ipPerteneceARedSimplificado(ipDestino, red)) {
                consultasExitosas++;
                return tabla.get(red);
            }
        }

        if (tabla.containsKey("0.0.0.0/0")) {
            consultasExitosas++;
            return tabla.get("0.0.0.0/0");
        }

        consultasFallidas++;
        return null;
    }

    /**
     * Elimina una ruta de la tabla.
     */
    public boolean eliminarRuta(String redDestino) {
        if (tabla.containsKey(redDestino)) {
            tabla.remove(redDestino);
            System.out.println("[DELETE] Ruta eliminada: " + redDestino);
            return true;
        }
        return false;
    }

    /**
     * Obtiene las redes ordenadas por prefijo descendente (/24 > /16 > /8).
     */
    private List<String> obtenerRedesOrdenadas() {
        List<String> redes = new ArrayList<>();

        String[] posibles = {
            "192.168.1.0/24",
            "172.16.0.0/16",
            "10.0.0.0/8"
        };

        for (String r : posibles) {
            if (tabla.containsKey(r)) {
                redes.add(r);
            }
        }

        return redes;
    }

    /**
     * 
     * @param ip
     * @param red
     * @return 
     */
    private boolean ipPerteneceARedSimplificado(String ip, String red) {

        if (red.equals("192.168.1.0/24")) {
            return ip.startsWith("192.168.1.");
        }

        if (red.equals("172.16.0.0/16")) {
            return ip.startsWith("172.16.");
        }

        if (red.equals("10.0.0.0/8")) {
            return ip.startsWith("10.");
        }

        return false;
    }

    /**
     * 
     */
    public void imprimirEstadisticas() {

        int total = tabla.size();
        double tasa = total == 0 ? 0 :
                (consultasExitosas * 100.0) /
                (consultasExitosas + consultasFallidas);

        System.out.println("========================================");
        System.out.println(" ESTADISTICAS DE LA TABLA DE RUTEO:");
        System.out.println("- Total de rutas activas: " + total);
        System.out.println("- Consultas exitosas: " + consultasExitosas);
        System.out.println("- Consultas fallidas: " + consultasFallidas);
        System.out.println("- Tasa de exito: " + tasa + "%");
        System.out.println("- Factor de carga del HashMap: " +
                String.format("%.2f", tabla.getFactorCarga()));
        System.out.println("========================================");
    }
}
