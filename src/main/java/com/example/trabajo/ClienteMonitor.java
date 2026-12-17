package com.example.trabajo;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.management.monitor.Monitor;
import javax.print.DocFlavor;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;

public class ClienteMonitor extends Application {
    private MonitorRemoto monitor;

    private TextField refugioField;
    private List<TextField> tunelesField =new ArrayList<>();
    private List<TextField> riesgoHumanoField = new ArrayList<>();
    private List<TextField> riesgoZombisField = new ArrayList<>();
    private List<Label> rankingLabels= new ArrayList<>();

    private Button control;
    private boolean pausado= false;

    public void start(Stage primaryStage) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        monitor = (MonitorRemoto) registry.lookup("MonitorApocalipsis");

        VBox root = new VBox();
        root.setStyle("-fx-padding: 10;");

        control = new Button("Pausar");
        control.setOnAction(e -> {
            try {
                if(pausado){
                    monitor.reanudar();
                    control.setText("Pausar");
                }else {
                    monitor.pausar();
                    control.setText("Reanudar");
                }
                pausado= !pausado;
            } catch (RemoteException ex) {
                throw new RuntimeException(ex);
            }
        });

        refugioField= crearCampo("Humanos en refugio: ");
        root.getChildren().add(crearFila("Humanos en refugio: ",refugioField));


        List<Integer> tuneles= monitor.getNumHumanosPorTunel();
        for(int i=0; i<tuneles.size(); i++){
            TextField campo= crearCampo("Tunel "+ (i+1));
            tunelesField.add(campo);
            root.getChildren().add(crearFila("Tunel "+ (i+1)+ ": ", campo ));
        }

        List<Integer> riesgoH= monitor.getNumHumanosZonasRiesgo();
        for(int i=0; i<riesgoH.size(); i++){
            TextField campo= crearCampo("Zona H "+ (i+1));
            riesgoHumanoField.add(campo);
            root.getChildren().add(crearFila("Zona de riesgo humanos: "+ (i+1)+ " : ",campo));
        }

        List<Integer> riesgoZ= monitor.getNumZombisZonasRiesgo();
        for(int i=0; i<riesgoZ.size(); i++){
            TextField campo= crearCampo("Zona Z "+ (i+1));
            riesgoZombisField.add(campo);
            root.getChildren().add(crearFila("Zona de riesgo zombis "+ (i+1)+ ": ", campo ));
        }

        root.getChildren().add(new Label("Top 3 Zombis mas letales: "));
        for (int i=0; i<3; i++) {
            Label lbl = new Label();
            rankingLabels.add(lbl);
            root.getChildren().add(lbl);
        }

        root.getChildren().add(control);

        Scene scene = new Scene(root,500,500);
        primaryStage.setTitle("Monitor Apocalipsis Zombi: ");
        primaryStage.setScene(scene);
        primaryStage.show();

        iniciarActualizacion();
    }
    private TextField crearCampo(String placeholder ){
        TextField campo= new TextField();
        campo.setEditable(false);
        campo.setPromptText(placeholder);
        campo.setMinWidth(150);
        return campo;
    }

    private HBox crearFila(String placeholder , TextField campo){
        HBox fila= new HBox(10);
        Label lbl= new Label(placeholder);
        fila.getChildren().addAll(lbl, campo);
        return fila;
    }

    private void iniciarActualizacion(){
        Thread  refrescar = new Thread(() -> {
            while(true){
                try{
                    Platform.runLater(() -> {
                        try{
                            refugioField.setText(String.valueOf(monitor.getNumHumanosRefugio()));

                            List<Integer> tuneles= monitor.getNumHumanosPorTunel();
                            for(int i=0; i<tuneles.size(); i++){
                                tunelesField.get(i).setText(String.valueOf(tuneles.get(i)));
                            }

                            List<Integer> riesgoH= monitor.getNumHumanosZonasRiesgo();
                            for( int i=0; i<riesgoH.size(); i++){
                                riesgoHumanoField.get(i).setText(String.valueOf(riesgoH.get(i)));
                            }

                            List<Integer> riesgoZ= monitor.getNumZombisZonasRiesgo();
                            for( int i=0; i<riesgoZ.size(); i++){
                                riesgoZombisField.get(i).setText(String.valueOf(riesgoZ.get(i)));
                            }

                            List<String> ranking = monitor.getRankingZombis();
                            for(int i=0; i<rankingLabels.size(); i++){
                                String texto= (i<ranking.size() )? (i+1) + ". "+ ranking.get(i): (i+1)+ ".---";
                                rankingLabels.get(i).setText(texto);
                            }
                        } catch (RemoteException e) {
                            throw new RuntimeException(e);
                        }
                    });
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        refrescar.setDaemon(true);
        refrescar.start();

}
    public static void main(String[] args) {
        launch();
    }
}
