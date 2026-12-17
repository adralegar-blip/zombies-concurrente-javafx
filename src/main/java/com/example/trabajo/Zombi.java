package com.example.trabajo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

public class Zombi extends Thread {

    private Juego juego;
    private int id;


    private Integer num_muertes = 0;
    public String nombre;
    private static List<Zombi> todos = new ArrayList<>();



    private static final Logger log = Config_log.getLogger();
    public Random rand = new Random();


    public Zombi(Juego juego, int id) {
        this.juego = juego;
        this.id = id;
        this.setNombre("Z"+String.format("%04d ",id));
        super.setName(nombre);

        synchronized (todos) {
            if(todos.stream().noneMatch(z-> z.id ==this.id)){
                todos.add(this);

            }
        }
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getNombre() {
        return nombre;
    }

    public void mimir(long tiempo) {
        try {
            sleep(tiempo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }



    public static List<Zombi> getTodos() {
        return todos;
    }

    public int getNumMuertes() {
        return num_muertes;
    }


    public synchronized void asesinato(Humano h, int zona) throws InterruptedException {


        mimir((long) (2000 + rand.nextDouble() * 500));


        if (h.isAlive()) {
            double ataque = rand.nextDouble();
            if (ataque > (double) 2 / 3) { // Ataque exitoso
                num_muertes++;
                h.zombificado(zona,this);
                log.info("El zombie " + getName() + " ha matado al humano " + h.getName());
            } else { // Ataque fallido
                log.info("El zombie " + getName() + " ha herido al humano " + h.getName());
                h.herido=true;
            }
            h.ha_sido_atacado=(false);
        }

    }
    @Override
    public void run() {
        try{
            while(!Thread.interrupted()) {
                int zona = rand.nextInt(4);
                juego.esperarPausado();
                juego.entra_zona_riesgoZ(this,zona);
                Humano ataque = juego.getZona_riesgoZ().get(zona).getHumano();
                juego.esperarPausado();
                if(ataque!=null){
                    asesinato(ataque,zona);
                    juego.esperarPausado();

                }
                mimir((long)(2000+ rand.nextInt(3000)));
                juego.esperarPausado();

                juego.sale_zona_riesgoZ(this,zona);
            }
        } catch (Exception e) {
            System.out.println("Zombi"+getNombre()+"ha petado");
        }

    }

    public void setNum_muertes(Integer num_muertes) {
        this.num_muertes = num_muertes;
    }

}
