// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package analizadorTextos;

import jakarta.jws.WebService;
import java.util.*;

@WebService(endpointInterface = "analizadorTextos.AnalizadorTextos", serviceName="AnalizadorTextos")
public class AnalizadorTextosImpl implements AnalizadorTextos {

    @Override
    public int contarPalabras(String texto) {
        if (texto == null || texto.trim().isEmpty()) return 0;
        // \\s+ significa uno o más espacios en blanco
        return texto.trim().split("\\s+").length;
    }

    @Override
    public int contarCaracteres(String texto) {
        if (texto == null) return 0;
        return texto.length();
    }

    @Override
    public int contarFrases(String texto) {
        if (texto == null || texto.trim().isEmpty()) return 0;
        // Una frase termina con ., ! o ?
        String[] frases = texto.split("[.!?]+");
        int count = 0;
        for (String frase : frases) {
            if (!frase.trim().isEmpty()) count++;
        }
        return count;
    }

    @Override
    public int contarAparicionesPalabra(String texto, String palabra) {
        if (texto == null || palabra == null || texto.isEmpty()) return 0;
        // No distingo mayúsculas/minúsculas
        String[] palabras = texto.toLowerCase().split("\\s+");
        String palabraBuscar = palabra.toLowerCase();
        int count = 0;

        for (String p : palabras) {
            // Elimino puntuación, el ^ indica negación
            p = p.replaceAll("[^a-záéíóúñ]", "");
            if (p.equals(palabraBuscar)) count++;
        }
        return count;
    }

    @Override
    public String palabraMasUsada(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        Map<String, Integer> frecuencias = obtenerFrecuencias(texto);

        int maxFrecuencia = 0;
        for (int frecuencia : frecuencias.values()) {
            if (frecuencia > maxFrecuencia) {
                maxFrecuencia = frecuencia;
            }
        }

        //Guardo todas las palabras con frecuencia máxima
        List<String> palabrasMaximas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : frecuencias.entrySet()) {
            if (entry.getValue() == maxFrecuencia) {
                palabrasMaximas.add(entry.getKey());
            }
        }

        return String.join(", ", palabrasMaximas);
    }

    @Override
    public String palabraMenosUsada(String texto) {
        if (texto == null || texto.trim().isEmpty()) return "";
        Map<String, Integer> frecuencias = obtenerFrecuencias(texto);

        int minFrecuencia = Integer.MAX_VALUE;
        for (int frecuencia : frecuencias.values()) {
            if (frecuencia < minFrecuencia) {
                minFrecuencia = frecuencia;
            }
        }

        List<String> palabrasMinimas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : frecuencias.entrySet()) {
            if (entry.getValue() == minFrecuencia) {
                palabrasMinimas.add(entry.getKey());
            }
        }

        return String.join(", ", palabrasMinimas);
    }

    @Override
    public String reemplazarPalabra(String texto, String palabraVieja, String palabraNueva) {
        if (texto == null) return "";
        if (palabraVieja == null || palabraNueva == null) return texto;
        // (?i) sirve para que no distinga mayúsculas/minúsculas
        // \\b sirve para decir donde estan los límites de una palabra
        return texto.replaceAll("(?i)\\b" + palabraVieja + "\\b", palabraNueva);
    }

    // Metodo que calcula la frecuencia de aparición de cada palabra. No distingue mayúsculas/minúsculas y elimina puntuacion
    private Map<String, Integer> obtenerFrecuencias(String texto) {
        Map<String, Integer> frecuencias = new HashMap<>();
        String textoLimpio = texto.toLowerCase().replaceAll("[^a-záéíóúñ\\s]", "");
        String[] palabras = textoLimpio.split("\\s+");

        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                // getOrDefault: si la palabra ya existe, obtengo su frecuencia actual
                // si no existe, uso 0 como valor por defecto
                // Luego sumo 1 y actualizo el mapa
                frecuencias.put(palabra, frecuencias.getOrDefault(palabra, 0) + 1);
            }
        }
        return frecuencias;
    }
}
