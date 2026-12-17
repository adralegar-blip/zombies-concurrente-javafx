package com.example.trabajo;



import javafx.scene.text.Text;

import java.util.*;
import java.util.concurrent.*;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

import static java.lang.Thread.sleep;


public class Juego {


    private ListaHilos zonaComun;
    private ArrayList<ListaHilos> zona_riesgoZ;
    private ArrayList<ZonaRiesgo> en_zona_riesgo;
    private ListaHilos zonaDescanso;


    private LinkedBlockingDeque colaComedor=new LinkedBlockingDeque();
    private ListaHilos comedor;
    private Text textoComida;
    private int suministro_comida;
    private ListaHilos colaComedorTxt;


    private ArrayList<ListaHilos> tuneles_izquierda;
    private ArrayList<ListaHilos> tuneles_derecha;
    private ArrayList<Tunel> tuneles= new ArrayList<>();
    private ArrayList<CyclicBarrier> barrerasTunel= new ArrayList<>();
    private ArrayList<ListaHilos> tuneles_medio;

    Lock[] locks_tuneles= new Lock[]{ new ReentrantLock(), new ReentrantLock(), new ReentrantLock(), new ReentrantLock() };
    boolean[] tuneles_ocupados= new boolean[]{false, false, false, false};
    Condition[] espera_ida= new Condition[]{ locks_tuneles[0].newCondition(), locks_tuneles[1].newCondition(),locks_tuneles[2].newCondition(),locks_tuneles[3].newCondition() };
    Condition[] espera_vuelta= new Condition[]{ locks_tuneles[0].newCondition(), locks_tuneles[1].newCondition(),locks_tuneles[2].newCondition(),locks_tuneles[3].newCondition() };
    private  int[] quieren_volver;


    private Random rand = new Random();
    Logger log= Config_log.getLogger();//Cuando configueremos los logs tenemos que unirlo con esto
    private boolean pausa = false;


    public Juego(ListaHilos zonaComun, ListaHilos zonaDescanso, ListaHilos comedor, ArrayList<ZonaRiesgo> en_zona_riesgo, ArrayList<ListaHilos> zona_riesgo, ArrayList<ListaHilos> tuneles_izquierda, Text textoComida, ListaHilos colaComedorTxt, ArrayList<ListaHilos> tuneles_derecha, ArrayList<ListaHilos> tuneles_medio) {
        this.zonaComun= zonaComun;
        this.zonaDescanso=zonaDescanso;
        this.en_zona_riesgo=en_zona_riesgo;
        this.zona_riesgoZ =zona_riesgo;
        this.tuneles_izquierda=tuneles_izquierda;
        this.comedor= comedor;
        this.textoComida= textoComida;
        this.colaComedorTxt= colaComedorTxt;
        this.tuneles_derecha=tuneles_derecha;
        this.tuneles_medio=tuneles_medio;



        for(int i=0; i<4;i++){
            tuneles.add(new Tunel(i,this));
            barrerasTunel.add(new CyclicBarrier(3));


        }

        
    }



    public boolean isPausa() {
        return pausa;
    }


    //w
    public void entra_zona_comun(Humano h){
        zonaComun.meter(h);
        log.info(h.getNombre()+" entra en la zona comun");
    }
    public void sale_zona_comun(Humano h){
        zonaComun.remove(h);
        log.info(h.getNombre()+" sale de la zona comun");
    }
    public void entrar_zona_descanso(Humano h){
        zonaDescanso.meter(h);
        log.info(h.getNombre()+" entra en la zona de descanso");
    }
    //Hay que hacer funciones de este estilo para todas las zonas
    public void entra_zona_riesgoZ(Zombi z,int i){
        zona_riesgoZ.get(i).meter(z);
        log.info(z.getNombre()+" entra en la zona de riesgo "+i);
    }
    public void sale_zona_riesgoZ(Zombi z, int i){
        zona_riesgoZ.get(i).remove(z);
        log.info(z.getNombre()+" sale de la zona de riesgo "+i);
    }

    public void entra_zona_riesgoH(Humano h,int i){
        if(h.vivo){
            en_zona_riesgo.get(i).meterHumano(h);
            log.info(h.getNombre()+" entra en la zona de riesgo "+i);
        }

    }
    public void sale_zona_riesgoH(Humano h,int i) {
        en_zona_riesgo.get(i).quitarHumano(h);
        log.info(h.getNombre() + " sale de la zona de riesgo " + i);
    }

    public void sale_zona_descanso(Humano h){
        zonaDescanso.remove(h);
        log.info(h.getNombre()+" sale de la zona de descanso");
    }

    public void entra_comedor(Humano h){
        comedor.meter(h);
        log.info(h.getNombre()+" entra en el comedor");

        //OJO SE SUPONE QUE AHORA DEBERIA ESPERAR Y LUEGO SI HAY COMIDA COME Y SINO SIGUE ESPERANDO
        //Aqui hay que tener en cuenta el orden la cola a la hora es escribir en la interfaz

    }
    public  void sale_comedor(Humano h){
        comedor.remove(h);
        log.info(h.getNombre()+" sale del comedor");

    }

    public synchronized void dejar_comida(Humano h){
        suministro_comida+=h.comida;
        textoComida.setText(String.format("%d", suministro_comida));
        notifyAll();
    }

    public void comer(Humano h) {
        esperarPausado();

        synchronized (this) {
            colaComedor.add(h);
            colaComedorTxt.meter(h);
            notifyAll();
        }

        try {
            synchronized (this) {
                while (true) {
                    esperarPausado();

                    boolean esSuTurno = (colaComedor.peek() == h);
                    boolean hayComida = (suministro_comida > 0);

                    if (esSuTurno && hayComida) {
                        colaComedor.poll();
                        colaComedorTxt.remove(h);
                        suministro_comida--;

                        textoComida.setText(String.valueOf(suministro_comida));

                        notifyAll();
                        break;
                    }
                    esperarPausado();
                    wait();
                    esperarPausado();
                }
            }

            esperarPausado();
            entra_comedor(h);
            esperarPausado();
            log.info(h.getNombre() + " está comiendo");
            esperarPausado();
            h.mimir((long)(3000 + rand.nextDouble()));
            esperarPausado();
            sale_comedor(h);
            esperarPausado();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Error en comedor para " + h.getNombre());
        }

        synchronized (this) {
            notifyAll(); // al terminar de comer, avisamos a los que esperan
        }
    }

    public synchronized void pausar(){
        pausa=true;
        log.info("Se ha pausado el juego");
    }
    public synchronized void reanudar(){
        pausa=false;
        notifyAll();

        log.info("Se ha reanudado el juego");
    }
    public synchronized void esperarPausado(){
        while(pausa){
            try{
                wait();
            }catch(InterruptedException e){
                Thread.currentThread().interrupt(); //mirar para explicar
            }
        }
    }


/*


        public void cruzarIda(Humano i, int tunel) throws InterruptedException {
        esperarPausado();
        entrarEsperaTunel(i, tunel);
        esperarPausado();
        tuneles.get(tunel).entrarDesdeRefugio(i);
        esperarPausado();
        tuneles_izquierda.get(tunel).remove(i);
        esperarPausado();
        tuneles_medio.get(tunel).meter(i);
        esperarPausado();
        i.mimir(1000);
        tuneles.get(tunel).salirHaciaZonaRiesgo(i);
        esperarPausado();
        tuneles_medio.get(tunel).remove(i);
    }

    public void cruzarVuelta(Humano i, int tunel) throws InterruptedException {
        esperarPausado();
        tuneles_derecha.get(tunel).meter(i);
        esperarPausado();
        tuneles.get(tunel).entrarDesdeZonaRiesgo(i);
        esperarPausado();
        tuneles_derecha.get(tunel).remove(i);
        esperarPausado();
        tuneles_medio.get(tunel).meter(i);
        esperarPausado();
        i.mimir(1000);
        esperarPausado();
        tuneles.get(tunel).salirHaciaRefugio(i);
        esperarPausado();
        tuneles_medio.get(tunel).remove(i);
    }

    public void entrarEsperaTunel(Humano i, int tunel) {
        try {
            barrerasTunel.get(tunel).await();
        } catch (Exception e) {
            System.out.println("Error | Clase -> Juego | Método -> entrarEsperaTunel");
        }
        esperarPausado();
        tuneles_izquierda.get(tunel).meter(i);
    }
    public void pasarTunelIda( int tunelElegido, Humano h) throws BrokenBarrierException, InterruptedException {

        barrerasTunel.get(tunelElegido).await();
        tuneles_izquierda.get(tunelElegido).meter(h);

        locks_tuneles[tunelElegido].lock();

        while(tuneles_ocupados[tunelElegido]){
            espera_ida[tunelElegido].await();
        }

        tuneles_ocupados[tunelElegido]=true;
        tuneles_izquierda.get(tunelElegido).remove(h);

        tuneles_medio.get(tunelElegido).meter(h);

        sleep(1000);

        tuneles_medio.get(tunelElegido).remove(h);
        tuneles_ocupados[tunelElegido]=false;

        if(quieren_volver[tunelElegido]>0){
            espera_vuelta[tunelElegido].signal();
        }else{
            espera_ida[tunelElegido].signal();
        }
        locks_tuneles[tunelElegido].unlock();
    }


    public void pasarTunelVuelta(int tunelElegido, Humano h) throws  InterruptedException {

        quieren_volver[tunelElegido]++;
        locks_tuneles[tunelElegido].lock();
        while(tuneles_ocupados[tunelElegido]){
            espera_vuelta[tunelElegido].await();
        }

        tuneles_ocupados[tunelElegido]=true;

        tuneles_medio.get(tunelElegido).meter(h);
        sleep(1000);
        tuneles_medio.get(tunelElegido).remove(h);

        tuneles_ocupados[tunelElegido]=false;
        quieren_volver[tunelElegido]--;

        if(quieren_volver[tunelElegido]>0){
            espera_vuelta[tunelElegido].signal();
        }else{
            espera_ida[tunelElegido].signal();
        }
        locks_tuneles[tunelElegido].unlock();
    }
 */



    public  void salirPorTunel(Humano h, int idTunel){
        esperarPausado();
        log.info(h.getNombre()+"espera para formar grupo en tunel"+idTunel);
        try{


            barrerasTunel.get(idTunel).await();
            esperarPausado();

            tuneles_izquierda.get(idTunel).meter(h);
            esperarPausado();

            tuneles.get(idTunel).entrarDesdeRefugio(h);
            esperarPausado();

            tuneles_izquierda.get(idTunel).remove(h);
            esperarPausado();

            tuneles_medio.get(idTunel).meter(h);
            esperarPausado();

            log.info(h.getNombre()+" entra en el tunel "+idTunel+" desde refugii");
            tuneles.get(idTunel).salirHaciaZonaRiesgo(h);
            esperarPausado();

            tuneles_medio.get(idTunel).remove(h);
            log.info(h.getNombre()+" sale al exterior por el tunel: "+idTunel);

        } catch (BrokenBarrierException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    public  void volverPorTunel(Humano h, int idTunel){
        if(h.vivo){
            esperarPausado();
            if(!h.vivo){return;}
            tuneles_derecha.get(idTunel).meter(h);
            log.info(h.getNombre()+ " quiere volver por el tunel "+ idTunel);
            try {
                esperarPausado();
                tuneles.get(idTunel).entrarDesdeZonaRiesgo(h);
                log.info(h.getNombre()+" entra al tunel "+ idTunel+ " desde la zona de riesgo");
                esperarPausado();
                tuneles_derecha.get(idTunel).remove(h);
                esperarPausado();
                tuneles_medio.get(idTunel).meter(h);
                esperarPausado();
                tuneles.get(idTunel).salirHaciaRefugio(h);
                esperarPausado();
                tuneles_medio.get(idTunel).remove(h);
                log.info(h.getNombre()+ "vuelve al refugio por tunel"+  idTunel);


            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }


    public ArrayList<ListaHilos> getZonaRiesgoZ() { return zona_riesgoZ; }

    public ArrayList<ZonaRiesgo> getZona_riesgoZ() {
        return en_zona_riesgo;
    }

    public ListaHilos getZonaComun() {
        return zonaComun;
    }
    public ArrayList<ListaHilos> getTuneles_izquierda() {
        return tuneles_izquierda;
    }

    public ArrayList<ListaHilos> getTuneles_derecha() {
        return tuneles_derecha;
    }

    public ArrayList<Tunel> getTuneles() {
        return tuneles;
    }

    public ArrayList<ZonaRiesgo> getEn_zona_riesgo() {
        return en_zona_riesgo;
    }

    public ArrayList<ListaHilos> getTuneles_medio() {
        return tuneles_medio;
    }

    public ListaHilos getZonaDescanso() {
        return zonaDescanso;
    }

    public ListaHilos getComedor() {
        return comedor;
    }

    public List<String> getTopZombis() {
        List<Zombi> todos= Zombi.getTodos();
        List<Zombi> top= new ArrayList<>();

        for( int i=0; i<3; i++){
            Zombi max= null;
            for(Zombi z: todos){
                if(!top.contains(z)){
                    if(max==null|| z.getNumMuertes()> max.getNumMuertes()){
                        max= z;
                    }
                }
            }
            if(max!=null){
                top.add(max);
            }


        }
        List<String> resultado= new ArrayList<>();
        for(Zombi z: top){
            resultado.add(z.getNombre()+ " - "+ z.getNumMuertes()+ " muertes");

        }
        return resultado;
    }


}
