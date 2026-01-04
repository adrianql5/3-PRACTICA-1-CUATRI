// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.rmi.*;

public interface InterfazMontecarlo extends Remote{
    public Integer contarParesValidos(Integer numero) throws RemoteException;
}
