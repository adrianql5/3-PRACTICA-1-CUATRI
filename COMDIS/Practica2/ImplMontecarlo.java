// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.rmi.*;
import java.util.*;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class ImplMontecarlo extends UnicastRemoteObject implements InterfazMontecarlo{
    public ImplMontecarlo() throws RemoteException {
        super();
    }

    @Override
    public Integer contarParesValidos(Integer numero) throws RemoteException {
        Integer resultado = 0;
        Random r = new Random();
        for(int i = 0; i < numero; i++){
            Double x = r.nextDouble();
            Double y = r.nextDouble();
            if(x*x+y*y<=1) resultado++;
        }
        return resultado;
    }
}
