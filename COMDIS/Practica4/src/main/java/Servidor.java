// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import calculadora.CalculadoraImpl;
import analizadorTextos.AnalizadorTextosImpl;
import jakarta.xml.ws.Endpoint;


public class Servidor {

    public static void main(String[] args) {
        System.out.println("Iniciando servicios SOAP...\n");

        // Publico la Calculadora
        CalculadoraImpl calculadora = new CalculadoraImpl();
        String direccionCalc = "http://localhost:8080/calculadora";
        Endpoint.publish(direccionCalc, calculadora);
        System.out.println("Servicio Calculadora publicado en: " + direccionCalc);
        System.out.println("   WSDL: " + direccionCalc + "?wsdl\n");

        // Publico el Analizador de Textos
        AnalizadorTextosImpl analizador = new AnalizadorTextosImpl();
        String direccionText = "http://localhost:8080/analizadortextos";
        Endpoint.publish(direccionText, analizador);
        System.out.println("Servicio Analizador de Textos publicado en: " + direccionText);
        System.out.println("   WSDL: " + direccionText + "?wsdl\n");

        System.out.println("Servicios en ejecución.\n");
    }
}
