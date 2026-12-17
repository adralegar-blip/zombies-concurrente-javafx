package com.example.trabajo;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

public class Tunel {
    private final Lock lock = new ReentrantLock(true);
    private final Condition puedeEntrar= lock.newCondition();
    private Juego juego;
    private int enTunel=0;
    private int esperandoEntrada=0;
    private int esperandoSalida=0;

    private final int id;


    public Tunel(int id, Juego juego) {
        this.id = id;
        this.juego = juego;
    }

    public void entrarDesdeRefugio(Humano h)throws InterruptedException {
        juego.esperarPausado();


        lock.lock();
        try {

            while(enTunel>0 || esperandoEntrada>0){

                puedeEntrar.await();
            }
            enTunel++;
            //Simular paso

        }finally {
            lock.unlock();
        }
        Thread.sleep(1000);


    }

    public void salirHaciaZonaRiesgo(Humano h)throws InterruptedException {

        Thread.sleep(1000);

        lock.lock();
        try{
            enTunel--;
            puedeEntrar.signalAll();
        }finally {
            lock.unlock();
        }
    }

    public void entrarDesdeZonaRiesgo(Humano h)throws InterruptedException {
        juego.esperarPausado();

        lock.lock();
        try {
            esperandoEntrada++;
            while(enTunel>0 ){

                puedeEntrar.await();
            }
            esperandoEntrada--;
            enTunel++;

        }finally {
            lock.unlock();
        }
        Thread.sleep(1000);
    }

    public void salirHaciaRefugio(Humano h)throws InterruptedException {

        Thread.sleep(1000);
        lock.lock();
        try{
            enTunel--;
            puedeEntrar.signalAll();
        }finally {
            lock.unlock();
        }
    }

    /*
    private int idTunel;
    private int humanosEsperandoEntrar;
    private int humanosEsperandoSalir;
    private int humanosGrupoSalida;
    private boolean enUso;
    private static final Logger log= Config_log.getLogger(); //Cuando configueremos los logs tenemos que unirlo con esto


    public Tunel(int idTunel) {
        this.idTunel = idTunel;
        this.humanosEsperandoEntrar = 0;
        this.humanosEsperandoSalir = 0;
        this.humanosGrupoSalida = 0;
        this.enUso = false;
    }

    public synchronized void entrar(Humano h) throws InterruptedException {

        humanosEsperandoEntrar++;
        while(!enUso) {
            wait();
        }
        humanosEsperandoEntrar--;
        enUso = true;
        Thread.sleep(1000);

        enUso = false;
        notifyAll();
    }

    public synchronized void esperarGrupoSalida(Humano h) throws InterruptedException {
        humanosEsperandoSalir++;
        while(humanosEsperandoSalir<3){
            wait();
        }
        humanosGrupoSalida=3;
        notifyAll();
    }

    public synchronized void salir(Humano h) throws InterruptedException {
        while(humanosGrupoSalida==0 || humanosEsperandoEntrar>0 || enUso){
            wait();
        }
        humanosEsperandoSalir--;
        humanosGrupoSalida--;
        enUso=true;

        Thread.sleep(1000);

        enUso = false;
        notifyAll();
    }


     */




    /*
    private final int tunelId;
    private final Semaphore controlAcceso= new Semaphore(1,true);
    private final Queue<Humano> colaEntrada= new LinkedList<>();
    private final Queue<Humano> colaSalida= new LinkedList<>();
    private boolean enUso=false;

    private static final Logger log= Config_log.getLogger(); //Cuando configueremos los logs tenemos que unirlo con esto


    private Tunel(int id){
        this.tunelId=id;
    }

    public void entrarRefugio(Humano h) {

        synchronized (colaEntrada) {
            colaEntrada.add(h);
            log.info(h.getName()+"Esperando para entrar en el refugio");

        }try{
            controlAcceso.acquire();
            synchronized (colaEntrada){
                colaEntrada.remove(h);
            }
            synchronized (this){
                enUso=true;
                log.info(h.getName()+"Entrando en la refugio");
            }
        }catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Fallo en entrada tunel");
        }
    }

    public void salirRefugio(Humano h) {
        synchronized (colaSalida) {
            colaSalida.add(h);
            log.info(h.getName()+"Esperando para salir del refugio");

        }
        controlAcceso.release();

        synchronized (colaSalida){
            colaSalida.remove(h);
        }
        synchronized (this){
            enUso=true;
            log.info(h.getName()+"Saliendo del refugio");
        }

    }


    public synchronized void pasar(){
        enUso=false;
        log.info("Tunel"+tunelId+"disponible");

        if(!colaEntrada.isEmpty()){
            controlAcceso.release();
            log.info("Avisando al siguiente para entrar");

        }else if(!colaSalida.isEmpty()){
            controlAcceso.release();
            log.info("Avisando al siguiente para salir");
        }else{
            controlAcceso.release();
        }
    }

    public int getTunelId() {
        return tunelId;
    }
    public boolean checkOcupado(){
        return enUso;
    }
    public int cuantosEntrada(){
        return colaEntrada.size();
    }
    public int cuantosSalida(){
        return colaSalida.size();
    }

     */
}
