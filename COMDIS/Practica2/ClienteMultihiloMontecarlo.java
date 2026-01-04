// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.rmi.Naming;

public class ClienteMultihiloMontecarlo {
    public static void main(String[] args) {

        if (args.length < 3) {
            System.out.println("Uso: java ClienteMontecarlo <n> <ip1> <puerto1> [ <ip2> <puerto2> <ip3> <puerto3> ...]");
            return;
        }

        int n = Integer.parseInt(args[0]);
        int numServidores = (args.length - 1)/2;

        HiloCliente[] hilos = new HiloCliente[numServidores];

        int indice = 1;
        for (int i = 0; i < numServidores; i++) {
            String ip = args[indice++];
            int puerto = Integer.parseInt(args[indice++]);
            hilos[i] = new HiloCliente(ip, puerto, n);
            hilos[i].start();
        }

        double sumaPi = 0;
        for (int i = 0; i < numServidores; i++) {
            try {
                hilos[i].join();
                sumaPi += hilos[i].getPi();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        double mediaPi = sumaPi / numServidores;
        System.out.println("Media de PI calculado: " + mediaPi);
    }
}


class HiloCliente extends Thread {
    private String ip;
    private int puerto;
    private int n;
    private double pi;

    public HiloCliente(String ip, int puerto, int n) {
        this.ip = ip;
        this.puerto = puerto;
        this.n = n;
    }

    public double getPi() {
        return pi;
    }

    @Override
    public void run() {
        try {
            String url = "rmi://" + ip + ":" + puerto + "/Montecarlo";
            InterfazMontecarlo i = (InterfazMontecarlo) Naming.lookup(url);
            int m = i.contarParesValidos(n);
            pi = 4.0 * m / n;
            System.out.println("Valor de pi en " + url + ": " + pi);
        } catch (Exception exc) {
            exc.printStackTrace();
        }
    }
}
