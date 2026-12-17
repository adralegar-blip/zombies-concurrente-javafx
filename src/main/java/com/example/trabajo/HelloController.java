package com.example.trabajo;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.ResourceBundle;

public class HelloController implements Initializable {
    private Juego juego ;


    @FXML
    private Button esperar;
    @FXML
    private Button reanudar;
    @FXML
    private Text zonaComunText;
    @FXML
    private Text descansoText;
    @FXML
    private Text comedorText;
    @FXML
    private Text Tunel1Izquierda;
    @FXML
    private Text Tunel1Derecha;
    @FXML
    private Text Tunel1Centro;
    @FXML
    private Text comidaTxt ;

    @FXML
    private Text colaComedorTxt;
    @FXML
    private Text Tunel2Izquierda,Tunel2Centro,Tunel2Derecha;
    @FXML
    private Text Tunel3Izquierda,
             Tunel3Centro,
             Tunel3Derecha;
    @FXML
    private Text Tunel4Izquierda,  Tunel4Centro, Tunel4Derecha
            ;
    @FXML
    private Text ZonadeRiesgo1H , ZonadeRiesgo2H, ZonadeRiesgo3H , ZonadeRiesgo4H  , ZonadeRiesgo1Z,ZonadeRiesgo2Z,ZonadeRiesgo3Z , ZonadeRiesgo4Z;
    private Stage scene;




    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.print("Inicialización en ejecución del controlador\n");

        ListaHilos zonacomun = new ListaHilos(zonaComunText);
        ListaHilos descanso = new ListaHilos(descansoText);
        ListaHilos comedor = new ListaHilos(comedorText);

        ListaHilos colaComedor = new ListaHilos(colaComedorTxt);

        ListaHilos Tunel1Izq = new ListaHilos(Tunel1Izquierda);
        ListaHilos Tunel1Mid = new ListaHilos(Tunel1Centro);
        ListaHilos Tunel1Der = new ListaHilos(Tunel1Derecha);

        ListaHilos Tunel2Izq = new ListaHilos(Tunel2Izquierda);
        ListaHilos Tunel2Mid = new ListaHilos(Tunel2Centro);
        ListaHilos Tunel2Der = new ListaHilos(Tunel2Derecha);

        ListaHilos Tunel3Izq = new ListaHilos(Tunel3Izquierda);
        ListaHilos Tunel3Mid = new ListaHilos(Tunel3Centro);
        ListaHilos Tunel3Der = new ListaHilos(Tunel3Derecha);

        ListaHilos Tunel4Izq = new ListaHilos(Tunel4Izquierda);
        ListaHilos Tunel4Mid = new ListaHilos(Tunel4Centro);
        ListaHilos Tunel4Der = new ListaHilos(Tunel4Derecha);


        ListaHilos ZonaRiesgo1 = new ListaHilos(ZonadeRiesgo1H);
        ZonaRiesgo zonaRiesgo1 = new ZonaRiesgo(ZonaRiesgo1);

        ListaHilos ZonaRiesgo2 = new ListaHilos(ZonadeRiesgo2H);
        ZonaRiesgo zonaRiesgo2 = new ZonaRiesgo(ZonaRiesgo2);

        ListaHilos ZonaRiesgo3 = new ListaHilos(ZonadeRiesgo3H);
        ZonaRiesgo zonaRiesgo3 = new ZonaRiesgo(ZonaRiesgo3);

        ListaHilos ZonaRiesgo4 = new ListaHilos(ZonadeRiesgo4H);
        ZonaRiesgo zonaRiesgo4 = new ZonaRiesgo(ZonaRiesgo4);


        ListaHilos ZonaRiesgo1Zombie = new ListaHilos(ZonadeRiesgo1Z);
        ListaHilos ZonaRiesgo2Zombie= new ListaHilos(ZonadeRiesgo2Z);
        ListaHilos ZonaRiesgo3Zombie= new ListaHilos(ZonadeRiesgo3Z);
        ListaHilos ZonaRiesgo4Zombie= new ListaHilos(ZonadeRiesgo4Z);



        ArrayList<ListaHilos> ZonaIzquierda= new ArrayList<>(); //Lo creamos para tener todas las listas agrupadas en una lista mas grande y que asi se nos hagas mas facil en el futuro programarlo
        ZonaIzquierda.add(Tunel1Izq);
        ZonaIzquierda.add(Tunel2Izq);
        ZonaIzquierda.add(Tunel3Izq);
        ZonaIzquierda.add(Tunel4Izq);

        ArrayList<ListaHilos> ZonaDelMedio= new ArrayList<>(); //Lo creamos para tener todas las listas agrupadas en una lista mas grande y que asi se nos hagas mas facil en el futuro programarlo
        ZonaDelMedio.add(Tunel1Mid);
        ZonaDelMedio.add(Tunel2Mid);
        ZonaDelMedio.add(Tunel3Mid);
        ZonaDelMedio.add(Tunel4Mid);

        ArrayList<ListaHilos> ZonaDerecha= new ArrayList<>(); //Lo creamos para tener todas las listas agrupadas en una lista mas grande y que asi se nos hagas mas facil en el futuro programarlo
        ZonaDerecha.add(Tunel1Der);
        ZonaDerecha.add(Tunel2Der);
        ZonaDerecha.add(Tunel3Der);
        ZonaDerecha.add(Tunel4Der);

        ArrayList<ListaHilos> riesgosZ = new ArrayList<>();
        riesgosZ.addAll(Arrays.asList(ZonaRiesgo1Zombie,ZonaRiesgo2Zombie,ZonaRiesgo3Zombie,ZonaRiesgo4Zombie));


        ///Unir lista de tuneles con la de los humanos en los tuneles como en la zona de riesgo
        ArrayList<ZonaRiesgo> riesgosH= new ArrayList<>();
        riesgosH.addAll((Arrays.asList(zonaRiesgo1,zonaRiesgo2,zonaRiesgo3,zonaRiesgo4)));
        juego=new Juego(zonacomun,descanso,comedor,riesgosH,riesgosZ,ZonaIzquierda,comidaTxt,colaComedor,ZonaDerecha,ZonaDelMedio);





    }







    public Juego getJuego(){
        return juego;
    }

    public void setStage(Stage s){
        this.scene = s;
    }


    @FXML
    private void pausarJuego() {
        juego.pausar();
        esperar.setDisable(true);
        reanudar.setDisable(false);
    }

    @FXML
    private void reanudarJuego() {
        juego.reanudar();
        esperar.setDisable(false);
        reanudar.setDisable(true);
    }
}