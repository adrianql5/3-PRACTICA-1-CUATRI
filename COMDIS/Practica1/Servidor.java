// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.net.*;
import java.util.*;

public class Servidor {
    private final static String IP = "225.0.0.100";
    private final static int puerto = 6789;

    public static volatile boolean finPartida = false;

    public static void main(String[] args) {
        try {
            MulticastSocket socket = new MulticastSocket(puerto);
            InetAddress grupo = InetAddress.getByName(IP);

            List<Integer> bombo = new ArrayList<>();
            for (int i = 1; i < 91; i++) bombo.add(i);

            socket.joinGroup(grupo);

            HiloEmisor hiloEmisor = new HiloEmisor(bombo, socket, grupo, puerto);
            HiloReceptor hiloReceptor = new HiloReceptor(socket);

            hiloEmisor.start();
            hiloReceptor.start();

            hiloEmisor.join();
            hiloReceptor.join();

            socket.leaveGroup(grupo);
            socket.close();
            System.out.println("El bingo ha acabado");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class HiloEmisor extends Thread {
    private List<Integer> bombo;
    private MulticastSocket socket;
    private InetAddress grupo;
    private int puerto;

    public HiloEmisor(List<Integer> bombo, MulticastSocket socket, InetAddress grupo, int puerto) {
        this.bombo = bombo;
        this.socket = socket;
        this.grupo = grupo;
        this.puerto = puerto;
    }

    @Override
    public void run() {
        System.out.println("¡Comienza el Bingo!");
        try {
            while (!bombo.isEmpty() && !Servidor.finPartida) {
                Collections.shuffle(bombo);
                int bola = bombo.remove(0);

                String bolaExtraida = String.format("%02d", bola);
                byte[] buf = bolaExtraida.getBytes();

                DatagramPacket paquete = new DatagramPacket(buf, buf.length, grupo, puerto);
                socket.send(paquete);

                System.out.println("Numero sacado: " + bolaExtraida);

                Thread.sleep(1000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class HiloReceptor extends Thread {
    private MulticastSocket socket;

    public HiloReceptor(MulticastSocket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            while (!Servidor.finPartida) {
                DatagramPacket paquete = new DatagramPacket(new byte[256], 256);
                socket.receive(paquete);
                String mensaje = new String(paquete.getData(), 0, paquete.getLength());
                if (mensaje.equals("bingo")) {
                    System.out.println("¡Alguien ha cantado Bingo!");
                    Servidor.finPartida = true;
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
