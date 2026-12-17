package com.example.trabajo;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/** Publica el monitor remoto del juego en un registro RMI local (puerto 1099). */
public class ServidorRMI {
    public static final int PUERTO = 1099;
    public static final String NOMBRE = "MonitorApocalipsis";

    public static void iniciar(Juego juego) {
        try {
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");
            Registry registry = LocateRegistry.createRegistry(PUERTO);
            // MonitorRemotoImpl extiende UnicastRemoteObject: ya se exporta al construirse
            registry.rebind(NOMBRE, new MonitorRemotoImpl(juego));
            System.out.println("Servidor RMI escuchando en el puerto " + PUERTO + "...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
