// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

import java.net.*;
import java.util.*;

public class Cliente {
    private final static String IP = "225.0.0.100"; 
    private final static int puerto = 6789;

    private String nombre;
    private List<Integer> carton;
    private boolean bingo;

    public Cliente(String nombre) {
        this.nombre = nombre;
        this.carton = new ArrayList<>();
        generarCarton();
        this.bingo = false;
    }

    private void generarCarton() {
        Random rand = new Random();
        while (carton.size() < 15) {
            int numero = rand.nextInt(90) + 1;
            if (!carton.contains(numero)) {
                carton.add(numero);
            }
        }
        System.out.println(nombre + " tiene el cartón: " + carton);
    }

    public void jugar() {
        try {
            MulticastSocket socket = new MulticastSocket(puerto);
            InetAddress grupo = InetAddress.getByName(IP);
            socket.joinGroup(grupo);

            byte[] buf = new byte[256];

            while (!bingo) {
                DatagramPacket paquete = new DatagramPacket(buf, buf.length);
                socket.receive(paquete);
                String mensaje = new String(paquete.getData(), 0, paquete.getLength());

                if (mensaje.equals("bingo")) {
                    System.out.println(nombre + ": Otro jugador ha cantado bingo. He perdido.");
                    break;
                }

                int numero = Integer.parseInt(mensaje);
                System.out.println(nombre + ": Ha salido el número " + numero);

                if (carton.contains(numero)) {
                    carton.remove((Integer) numero);
                    System.out.println(nombre + ": ¡Tengo el número! Números restantes: " + carton);
                }

                if (carton.isEmpty()) {
                    System.out.println(nombre + ": ¡BINGO! He ganado.");
                    buf = "bingo".getBytes();
                    DatagramPacket paqueteBingo = new DatagramPacket(buf, buf.length, grupo, puerto);
                    socket.send(paqueteBingo);
                    bingo = true;
                    break;
                }
            }

            socket.leaveGroup(grupo);
            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Uso: java Cliente <nombre>");
            return;
        }
        String nombre = args[0];
        Cliente cliente = new Cliente(nombre);
        cliente.jugar();
    }
}
