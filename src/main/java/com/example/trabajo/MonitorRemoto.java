package com.example.trabajo;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface MonitorRemoto extends Remote {
    int getNumHumanosRefugio() throws RemoteException;
    List<Integer> getNumHumanosPorTunel() throws RemoteException;
    List<Integer> getNumHumanosZonasRiesgo() throws RemoteException;
    List<Integer> getNumZombisZonasRiesgo() throws RemoteException;
    List<String> getRankingZombis() throws RemoteException;
    void pausar() throws RemoteException;
    void reanudar() throws RemoteException;
}

