package com.example.trabajo;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.*;

public class MonitorRemotoImpl extends UnicastRemoteObject implements MonitorRemoto {

    private final Juego juego;

    public MonitorRemotoImpl(Juego juego) throws RemoteException {
        this.juego = juego;
    }

    @Override
    public int getNumHumanosRefugio() throws RemoteException {
        return juego.getZonaComun().getSize()
                + juego.getZonaDescanso().getSize()
                + juego.getComedor().getSize();
    }

    @Override
    public List<Integer> getNumHumanosPorTunel() throws RemoteException {
        List<Integer> res = new ArrayList<>();
        for (int i=0; i<juego.getTuneles().size(); i++) {
            int total= juego.getTuneles_izquierda().get(i).getSize()+
                    juego.getTuneles_derecha().get(i).getSize()+
                    juego.getTuneles_medio().get(i).getSize();
            res.add(total);
        }
        return res;
    }

    @Override
    public List<Integer> getNumHumanosZonasRiesgo() throws RemoteException {
        List<Integer> res = new ArrayList<>();
        for (ZonaRiesgo z : juego.getEn_zona_riesgo()) {
            res.add(z.getHumanos().getSize());
        }
        return res;
    }

    @Override
    public List<Integer> getNumZombisZonasRiesgo() throws RemoteException {
        List<Integer> res = new ArrayList<>();
        for (ListaHilos l : juego.getZonaRiesgoZ()) {
            res.add(l.getSize());
        }
        return res;
    }

    @Override
    public List<String> getRankingZombis() throws RemoteException {
        return juego.getTopZombis();
    }

    @Override
    public void pausar() throws RemoteException {
        juego.pausar();
    }

    @Override
    public void reanudar() throws RemoteException {
        juego.reanudar();
    }
}
