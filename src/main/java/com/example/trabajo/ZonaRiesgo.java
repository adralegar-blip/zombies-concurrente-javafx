package com.example.trabajo;

import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ZonaRiesgo {




    public ListaHilos humanos;
    public ArrayList<Humano> humanosDisp = new ArrayList<>();
    public Random random;
    public Lock cerrojo ;
    //CUIDADO ESTA LISTA DE HUMANOS TIENE QUE SER LA DE JUEGO


    public ZonaRiesgo(ListaHilos humanos){

        this.humanos=humanos;
        this.cerrojo= new ReentrantLock();
        this.random= new Random();
    }


    //Yo le paso la lista de los humanos que hay en la zona que es la que tengo en Juego
    //Luego me creo otra independiente para manipularla  y poder elegir al humano

    public void quitarHumano(Humano h){
        cerrojo.lock();
        try {
            if(humanosDisp.contains(h))
                humanosDisp.remove(h);
                humanos.remove(h);
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        }finally {
            cerrojo.unlock();
        }
    }

    public void meterHumano(Humano h){
        cerrojo.lock();
        try {
            humanosDisp.add(h);
            humanos.meter(h);
        }catch (Exception e){System.out.println("Falla añadir al humano zona riesgo");}
        finally {
            cerrojo.unlock();
        }
    }
    public Humano getHumano() {
        cerrojo.lock();
        try {
            for (Humano h : humanosDisp) {
                if (h.vivo && !h.herido && !h.siendo_atacado) {
                    return h;
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // Nunca dejes un catch vacío
        } finally {
            cerrojo.unlock();
        }
        return null;
    }

    public ListaHilos getHumanos() {
        return humanos;
    }



}
