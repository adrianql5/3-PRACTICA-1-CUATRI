// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package calculadora;

import jakarta.jws.WebService;
import java.util.*;

@WebService(endpointInterface = "calculadora.Calculadora", serviceName="Calculadora")
public class CalculadoraImpl implements Calculadora {

    @Override
    public int suma(int a, int b) {
        return a + b;
    }

    @Override
    public int resta(int a, int b) {
        return a - b;
    }

    @Override
    public int multiplicacion(int a, int b) {
        return a * b;
    }

    @Override
    public double division(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("No se puede dividir por cero");
        }
        return (double) a / b;
    }

    @Override
    public double potencia(int base, int exponente) {
        return Math.pow(base, exponente);
    }

    @Override
    public double raizCuadrada(int numero) {
        if (numero < 0) {
            throw new IllegalArgumentException("No se puede calcular raíz de número negativo");
        }
        return Math.sqrt(numero);
    }

    @Override
    public double logaritmoNeperiano(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Logaritmo solo para números positivos");
        }
        return Math.log(numero);
    }

    @Override
    public int maximo(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }

        numeros[3] = 9;

        int max = numeros[0];
        for (int num : numeros) {
            if (num > max) max = num;
        }
        return max;
    }

    @Override
    public int minimo(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }
        int min = numeros[0];
        for (int num : numeros) {
            if (num < min) min = num;
        }
        return min;
    }

    @Override
    public double media(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }
        double suma = 0;
        for (int num : numeros) {
            suma += num;
        }
        return suma / numeros.length;
    }

    @Override
    public int mediana(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }
        int[] copia = Arrays.copyOf(numeros, numeros.length);
        Arrays.sort(copia);
        int n = copia.length;

        if (n % 2 == 0) {
            return copia[(n/2)-1]; // aplico función floor
        } else {
            return copia[n/2];
        }
    }

    @Override
    public int moda(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }

        Map<Integer, Integer> frecuencias = new HashMap<>();
        //Recorro cada número y actualizo la cuenta en el  mapa
        // clave = valor del número, valor = número de apariciones.
        // getOrDefault(num, 0) devuelve el contador actual (0 si no existe) y se incrementa en 1.
        for (int num : numeros) {
            frecuencias.put(num, frecuencias.getOrDefault(num, 0) + 1);
        }

        int moda = numeros[0];
        int maxFrecuencia = 0;
        for (Map.Entry<Integer, Integer> entry : frecuencias.entrySet()) {
            if (entry.getValue() > maxFrecuencia) {
                maxFrecuencia = entry.getValue();
                moda = entry.getKey();
            }
        }
        return moda;
    }

    @Override
    public double desviacionTipica(int[] numeros) {
        if (numeros == null || numeros.length == 0) {
            throw new IllegalArgumentException("Array vacío");
        }
        double media = media(numeros);
        double sumaCuadrados = 0;
        for (int num : numeros) {
            sumaCuadrados += Math.pow(num - media, 2);
        }

        // Desviacion tipica = sqrt((1/N) * sum((xi - media)^2))
        return Math.sqrt(sumaCuadrados / numeros.length);
    }
}
