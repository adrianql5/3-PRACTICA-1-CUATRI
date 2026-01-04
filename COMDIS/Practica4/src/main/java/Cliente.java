// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import calculadora.Calculadora;
import analizadorTextos.AnalizadorTextos;
import jakarta.xml.ws.Service;
import javax.xml.namespace.QName;
import java.net.URL;
import java.util.Scanner;


public class Cliente {

    private static Calculadora calculadora;
    private static AnalizadorTextos analizador;
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            inicializarClientes();
            menuPrincipal();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void inicializarClientes() throws Exception {
        System.out.println("Conectando a los servicios SOAP...");

        // Cliente Calculadora
        URL urlCalc = new URL("http://localhost:8080/calculadora?wsdl");
        QName qnameCalc = new QName("http://calculadora/", "Calculadora");
        Service servicioCalc = Service.create(urlCalc, qnameCalc);
        calculadora = servicioCalc.getPort(Calculadora.class);


        // Cliente Analizador
        URL urlText = new URL("http://localhost:8080/analizadortextos?wsdl");
        QName qnameText = new QName("http://analizadorTextos/", "AnalizadorTextos");
        Service servicioText = Service.create(urlText, qnameText);
        analizador = servicioText.getPort(AnalizadorTextos.class);

        System.out.println(" Conectado exitosamente\n");
    }

    private static void menuPrincipal() {
        while (true) {
            System.out.println("**********************************");
            System.out.println("*          MENÚ PRINCIPAL        *");
            System.out.println("**********************************");
            System.out.println("1. Calculadora");
            System.out.println("2. Analizador de Textos");
            System.out.println("0. Salir");
            System.out.print("\nOpción: ");

            int opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1: menuCalculadora(); break;
                case 2: menuAnalizador(); break;
                case 0:
                    System.out.println("\nChao");
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void menuCalculadora() {
        System.out.println("\n**********************************");
        System.out.println("*         CALCULADORA            *");
        System.out.println("**********************************");
        System.out.println("1.  Suma");
        System.out.println("2.  Resta");
        System.out.println("3.  Multiplicación");
        System.out.println("4.  División");
        System.out.println("5.  Potencia");
        System.out.println("6.  Raíz cuadrada");
        System.out.println("7.  Logaritmo neperiano");
        System.out.println("8.  Máximo de lista");
        System.out.println("9.  Mínimo de lista");
        System.out.println("10. Media de lista");
        System.out.println("11. Mediana de lista");
        System.out.println("12. Moda de lista");
        System.out.println("13. Desviación típica");
        System.out.print("\nOpción: ");

        int opcion = leerEntero("Opción");
        if (opcion == Integer.MIN_VALUE) return;

        try {
            switch (opcion) {
                case 1:
                    int a = leerEntero("Número 1");
                    if (a == Integer.MIN_VALUE) return;
                    int b = leerEntero("Número 2");
                    if (b == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.suma(a, b));
                    break;

                case 2:
                    a = leerEntero("Número 1");
                    if (a == Integer.MIN_VALUE) return;
                    b = leerEntero("Número 2");
                    if (b == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.resta(a, b));
                    break;

                case 3:
                    a = leerEntero("Número 1");
                    if (a == Integer.MIN_VALUE) return;
                    b = leerEntero("Número 2");
                    if (b == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.multiplicacion(a, b));
                    break;

                case 4:
                    a = leerEntero("Dividendo");
                    if (a == Integer.MIN_VALUE) return;
                    b = leerEntero("Divisor");
                    if (b == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.division(a, b));
                    break;

                case 5:
                    a = leerEntero("Base");
                    if (a == Integer.MIN_VALUE) return;
                    b = leerEntero("Exponente");
                    if (b == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.potencia(a, b));
                    break;

                case 6:
                    a = leerEntero("Número");
                    if (a == Integer.MIN_VALUE) return;
                    System.out.println("✓ Resultado: " + calculadora.raizCuadrada(a));
                    break;

                case 7:
                    a = leerEntero("Número");
                    if (a == Integer.MIN_VALUE) return;
                    System.out.println("Resultado: " + calculadora.logaritmoNeperiano(a));
                    break;

                case 8:
                case 9:
                case 10:
                case 11:
                case 12:
                case 13:
                    int[] nums = leerLista();
                    if (nums == null) return;

                    switch (opcion) {
                        case 8: System.out.println("Máximo: " + calculadora.maximo(nums)); break;
                        case 9: System.out.println("Mínimo: " + calculadora.minimo(nums)); break;
                        case 10: System.out.println("Media: " + calculadora.media(nums)); break;
                        case 11: System.out.println("Mediana: " + calculadora.mediana(nums)); break;
                        case 12: System.out.println("Moda: " + calculadora.moda(nums)); break;
                        case 13: System.out.println("Desviación típica: " + calculadora.desviacionTipica(nums)); break;
                    }
                    break;

                default:
                    System.out.println("Opción inválida. Debe ser un número del 1 al 13.");
            }
        } catch (Exception e) {
            System.err.println("Error al ejecutar operación: " + e.getMessage());
        }
    }

    //Función que asegura que el usuario ingrese un entero válido
    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje + ": ");
                String input = sc.nextLine().trim();

                if (input.isEmpty()) {
                    System.out.println("⚠No puede estar vacío. Intente de nuevo.");
                    continue;
                }

                // Intentar parsear el número
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Debe ingresar un número entero.");
                System.out.print("¿Desea reintentar? (s/n): ");
                String respuesta = sc.nextLine().trim().toLowerCase();

                if (!respuesta.equals("s") && !respuesta.equals("si") && !respuesta.equals("sí")) {
                    return Integer.MIN_VALUE; // Señal de cancelación
                }
            }
        }
    }

    private static int[] leerLista() {
        while (true) {
            try {
                System.out.print("Números separados por espacios: ");
                String entrada = sc.nextLine().trim();

                if (entrada.isEmpty()) {
                    System.out.println("⚠Debe ingresar al menos un número.");
                    continue;
                }

                String[] partes = entrada.split("\\s+");
                int[] numeros = new int[partes.length];

                for (int i = 0; i < partes.length; i++) {
                    numeros[i] = Integer.parseInt(partes[i]);
                }
                return numeros;

            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Todos los valores deben ser números enteros.");
                System.out.print("¿Desea reintentar? (s/n): ");
                String respuesta = sc.nextLine().trim().toLowerCase();

                if (!respuesta.equals("s") && !respuesta.equals("si") && !respuesta.equals("sí")) {
                    return null;
                }
            }
        }
    }

    private static void menuAnalizador() {
        System.out.println("\n**********************************");
        System.out.println("*     ANALIZADOR DE TEXTOS       *");
        System.out.println("**********************************");
        System.out.println("1. Contar palabras");
        System.out.println("2. Contar caracteres");
        System.out.println("3. Contar frases");
        System.out.println("4. Contar apariciones de palabra");
        System.out.println("5. Palabra más usada");
        System.out.println("6. Palabra menos usada");
        System.out.println("7. Reemplazar palabra");
        System.out.print("\nOpción: ");

        int opcion = sc.nextInt();
        sc.nextLine();

        try {
            switch (opcion) {
                case 1:
                    System.out.print("Texto: ");
                    String texto = sc.nextLine();
                    System.out.println("Palabras: " + analizador.contarPalabras(texto));
                    break;
                case 2:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.println("Caracteres: " + analizador.contarCaracteres(texto));
                    break;
                case 3:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.println("Frases: " + analizador.contarFrases(texto));
                    break;
                case 4:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.print("Palabra a buscar: ");
                    String palabra = sc.nextLine();
                    System.out.println("Apariciones: " + analizador.contarAparicionesPalabra(texto, palabra));
                    break;
                case 5:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.println("Más usada: " + analizador.palabraMasUsada(texto));
                    break;
                case 6:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.println("Menos usada: " + analizador.palabraMenosUsada(texto));
                    break;
                case 7:
                    System.out.print("Texto: ");
                    texto = sc.nextLine();
                    System.out.print("Palabra a reemplazar: ");
                    String vieja = sc.nextLine();
                    System.out.print("Nueva palabra: ");
                    String nueva = sc.nextLine();
                    System.out.println("Resultado: " + analizador.reemplazarPalabra(texto, vieja, nueva));
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

}
