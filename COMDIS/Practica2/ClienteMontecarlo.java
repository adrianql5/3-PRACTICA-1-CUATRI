// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.rmi.Naming;

public class ClienteMontecarlo {
    public static void main(String[] args) {
        try {
            // Comprobar argumentos
            if (args.length == 0) {
                System.out.println("Uso: java ClienteMontecarlo <n>");
                return;
            }

            int n = Integer.parseInt(args[0]);

            // Buscar el objeto remoto
            InterfazMontecarlo i = (InterfazMontecarlo) Naming.lookup("rmi://localhost:1099/Montecarlo");

            // Invocar el método remoto
            int m = i.contarParesValidos(n);

            // Calcular el valor de pi
            double pi = 4.0 * m / n;
            System.out.println("Valor de pi: " + pi);
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }
}
