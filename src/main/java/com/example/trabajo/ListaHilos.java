package com.example.trabajo;



import javafx.application.Platform;
import javafx.scene.text.Text;

import java.util.ArrayList;

public class ListaHilos {

    private ArrayList<Thread> hilos =new ArrayList<>();
    private Text text;
    public ListaHilos(Text text){
        this.text=text;
    }



    public synchronized void imprimir(){
        StringBuilder contenido= new StringBuilder();
        for(Thread h:hilos){
            contenido.append(h.getName()).append("");
        }
        String texto= contenido.toString();

        if (text!=null){
            Platform.runLater(()->{
                if(text.getScene()!=null){
                    text.setText(texto);
                }
            });
        }
    }

    public Thread get(int i){
        return hilos.get(i);
    }
    public int getSize(){
        return hilos.size();
    }


    public synchronized void meter(Thread h){
        hilos.add(h);
        imprimir();
    }
    public synchronized void remove(Thread h){
        hilos.remove(h);
        imprimir();
    }
}
