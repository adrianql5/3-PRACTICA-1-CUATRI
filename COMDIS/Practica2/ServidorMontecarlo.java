// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.rmi.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.Naming;

public class ServidorMontecarlo {
    public static void main(String[] args) {
        if(args.length < 2){
            System.out.println("Uso: java ServidorMontecarlo <ip> <puerto>");
            return;
        }

        String ip = args[0];
        int puerto = Integer.parseInt(args[1]);

        try {
            System.setProperty("java.rmi.server.hostname", ip);

            try {
                LocateRegistry.createRegistry(puerto);
            } catch (RemoteException exc){
            }

            ImplMontecarlo objExportado = new ImplMontecarlo();

            Naming.rebind("rmi://" + ip + ":" + puerto + "/Montecarlo", objExportado);
            System.out.println("Servidor montecarlo listo en " + ip + ":" + puerto);
        } catch (Exception excr) {
            System.out.println("Error en Servidor montecarlo: " + excr.getMessage());
            excr.printStackTrace();
        }
    }
}
