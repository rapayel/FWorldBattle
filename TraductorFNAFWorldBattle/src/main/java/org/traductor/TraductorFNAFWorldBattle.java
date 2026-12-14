package org.traductor;

import entrada.Receptor;
import entrada.IServidor;
import entrada.ServidorFactory;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import org.fachada.FachadaJuego;
import org.fachada.IFachadaJuego;

public final class TraductorFNAFWorldBattle {
    private static final int PUERTO_POR_DEFECTO = 5000;

    private TraductorFNAFWorldBattle() {
    }

    public static void main(String[] args) throws IOException {
        int puerto = resolverPuerto(args);
        IServidor servidor = crearServidor(puerto, new FachadaJuego());
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::detener, "detener-servidor-udp"));

        servidor.iniciar();
        System.out.println("[Traductor] Servidor FNAF World Battle iniciado en el puerto " + puerto + ".");

        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException e) {
            servidor.detener();
            Thread.currentThread().interrupt();
        }
    }

    public static IServidor crearServidor(int puerto, IFachadaJuego fachada) {
        if (puerto < 1 || puerto > 65535) {
            throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
        }

        ProcesadorSolicitudesServidor procesador = new ProcesadorSolicitudesServidor(fachada);
        IServidor servidor = ServidorFactory.crearServidorUDP(puerto);
        AdaptadorSolicitudesServidor adaptador = new AdaptadorSolicitudesServidor(procesador, servidor);
        servidor.addObserver(new Receptor(adaptador));
        return servidor;
    }

    private static int resolverPuerto(String[] args) {
        if (args == null || args.length == 0) {
            return PUERTO_POR_DEFECTO;
        }
        if (args.length != 1) {
            throw new IllegalArgumentException("Uso: TraductorFNAFWorldBattle [puerto]");
        }

        try {
            int puerto = Integer.parseInt(args[0]);
            if (puerto < 1 || puerto > 65535) {
                throw new IllegalArgumentException("El puerto debe estar entre 1 y 65535.");
            }
            return puerto;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El puerto debe ser un numero entero.", e);
        }
    }
}
