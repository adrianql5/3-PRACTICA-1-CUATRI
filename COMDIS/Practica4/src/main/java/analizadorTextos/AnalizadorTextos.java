// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package analizadorTextos;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;

@WebService
public interface AnalizadorTextos {

    @WebMethod(operationName = "contarPalabras")
    @WebResult(name = "resultado")
    int contarPalabras(@WebParam(name = "texto") String texto);

    @WebMethod(operationName = "contarCaracteres")
    @WebResult(name = "resultado")
    int contarCaracteres(@WebParam(name = "texto") String texto);

    @WebMethod(operationName = "contarFrases")
    @WebResult(name = "resultado")
    int contarFrases(@WebParam(name = "texto") String texto);

    @WebMethod(operationName = "contarAparicionesPalabra")
    @WebResult(name = "resultado")
    int contarAparicionesPalabra(@WebParam(name = "texto") String texto, @WebParam(name = "palabra") String palabra);

    @WebMethod(operationName = "palabraMasUsada")
    @WebResult(name = "resultado")
    String palabraMasUsada(@WebParam(name = "texto") String texto);

    @WebMethod(operationName = "palabraMenosUsada")
    @WebResult(name = "resultado")
    String palabraMenosUsada(@WebParam(name = "texto") String texto);

    @WebMethod(operationName = "reemplazarPalabra")
    @WebResult(name = "resultado")
    String reemplazarPalabra(@WebParam(name = "texto") String texto, @WebParam(name = "palabraVieja") String palabraVieja, @WebParam(name = "palabraNueva") String palabraNueva);
}
