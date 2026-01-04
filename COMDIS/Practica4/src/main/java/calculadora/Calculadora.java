// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package calculadora;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService
public interface Calculadora {

    @WebMethod(operationName = "suma")
    @WebResult(name = "resultado")
    int suma(@WebParam(name = "a") int a, @WebParam(name = "b") int b);

    @WebMethod(operationName = "resta")
    @WebResult(name = "resultado")
    int resta(@WebParam(name = "a") int a, @WebParam(name = "b") int b);

    @WebMethod(operationName = "multiplicacion")
    @WebResult(name = "resultado")
    int multiplicacion(@WebParam(name = "a") int a, @WebParam(name = "b") int b);

    @WebMethod(operationName = "division")
    @WebResult(name = "resultado")
    double division(@WebParam(name = "a") int a, @WebParam(name = "b") int b);

    @WebMethod(operationName = "potencia")
    @WebResult(name = "resultado")
    double potencia(@WebParam(name = "base") int base, @WebParam(name = "exponente") int exponente);

    @WebMethod(operationName = "raizCuadrada")
    @WebResult(name = "resultado")
    double raizCuadrada(@WebParam(name = "numero") int numero);

    @WebMethod(operationName = "logaritmoNeperiano")
    @WebResult(name = "resultado")
    double logaritmoNeperiano(@WebParam(name = "numero") int numero);

    @WebMethod(operationName = "maximo")
    @WebResult(name = "resultado")
    int maximo(@WebParam(name = "numeros") int[] numeros);

    @WebMethod(operationName = "minimo")
    @WebResult(name = "resultado")
    int minimo(@WebParam(name = "numeros") int[] numeros);

    @WebMethod(operationName = "media")
    @WebResult(name = "resultado")
    double media(@WebParam(name = "numeros") int[] numeros);

    @WebMethod(operationName = "mediana")
    @WebResult(name = "resultado")
    int mediana(@WebParam(name = "numeros") int[] numeros);

    @WebMethod(operationName = "moda")
    @WebResult(name = "resultado")
    int moda(@WebParam(name = "numeros") int[] numeros);

    @WebMethod(operationName = "desviacionTipica")
    @WebResult(name = "resultado")
    double desviacionTipica(@WebParam(name = "numeros") int[] numeros);
}
