package com.example.trabajo;

import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class Humano extends Thread{
    private Juego juego;
    private int id;



    private int tunel;
    public boolean ha_sido_atacado;
    public int comida;
    public boolean siendo_atacado;
    public boolean vivo=true;
    public boolean herido;
    public String nombre;


    private static final Logger log = Config_log.getLogger();


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Humano(Juego juego, int id){
        this.juego=juego;
        this.id=id;
        //Para crearle el nombre juntamos el id con una forma general
        // de la forma HXXXX
        this.setNombre("H"+String.format("%04d ",id));
        super.setName(nombre);
    }

    //Aqui hago todos los getters pero luego cunado el hilo
    //pase por los diferentes sitios tengo que setar los nuevos valores

    public boolean getAtaque(){
        return ha_sido_atacado;
    }


    public boolean es_Herido(){
        return herido;
    }
    public void mimir(long tiempo) {
        try{
            sleep(tiempo);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    public synchronized void zombificado(int zona, Zombi asesino){
        vivo=false;
        juego.sale_zona_riesgoH(this,zona);
        log.info("El humano "+nombre+" ha sido zomibificado");
        this.interrupt();
        Zombi z= new Zombi(juego, id);
        z.start();

        //Le sacamos de la zona de riesgo
        //Logg
        //creamos zombie con el mismo id
        //lo start


    }
    //Seguir haciendo las funciones de las cosas que hace el pibe
    ScheduledExecutorService timeoutScheduler = Executors.newSingleThreadScheduledExecutor();
    Thread thisThread = Thread.currentThread();

    @Override
    public void run() {


        Random random=new Random();
        while(vivo && !Thread.interrupted()){
            try{
                juego.esperarPausado();
                juego.entra_zona_comun(this);
                log.info("Humano "+nombre+" mimiendo");
                mimir((long) (1000 + random.nextDouble()*2000));
                juego.esperarPausado();

                juego.sale_zona_comun(this);

                //Entrar tunel es una movie
                //Cuando hay muchos humanos a veces alguno no sabe que esta muerto asi que metemos un timer para matarlo
                int t = random.nextInt(4);
                ScheduledFuture<?> timeout = timeoutScheduler.schedule(() -> {
                    log.warning("El humano " + nombre + " lleva demasiado tiempo en salirPorTunel(). Se interrumpe.");
                    thisThread.interrupt();
                }, 6, TimeUnit.SECONDS);

                try {
                    juego.salirPorTunel(this, t);
                } finally {
                    timeout.cancel(true);
                }



                juego.entra_zona_riesgoH(this,t);
                juego.esperarPausado();
                mimir((long) (3000 + random.nextDouble()*5000));
                juego.esperarPausado();
                this.comida=2;

                juego.esperarPausado();

                if (!vivo || Thread.interrupted()) break;

                while(siendo_atacado && vivo){
                    juego.esperarPausado();
                    mimir((long)(5000 + random.nextDouble()*1500));
                    juego.esperarPausado();
                    comida=0;

                }
                if(!vivo || Thread.interrupted()) {
                    this.zombificado(t,null);
                    juego.sale_zona_riesgoH(this,0);
                }
                juego.sale_zona_riesgoH(this,t);
                sleep(2000);


                if(vivo){

                    juego.volverPorTunel(this,t);
                    if(comida>0){
                        juego.dejar_comida(this);
                        comida=0;
                    }


                    juego.entrar_zona_descanso(this);
                    juego.esperarPausado();
                    mimir((long) (2000 + random.nextDouble()*4000));
                    juego.esperarPausado();
                    juego.sale_zona_descanso(this);


                    juego.comer(this);

                    if(this.getAtaque() && vivo){
                        juego.entrar_zona_descanso(this);
                        juego.esperarPausado();
                        mimir((long) (3000 + random.nextDouble()*5000));
                        juego.esperarPausado();
                        this.herido=false;
                        juego.sale_zona_descanso(this);

                    }

                }
                else if(!vivo){
                    juego.sale_zona_riesgoH(this,t);
                }



            } catch (Exception e) {
                System.out.println("Error en hilo de humano");
                Thread.currentThread().interrupt();
            }



        }
    }






}
