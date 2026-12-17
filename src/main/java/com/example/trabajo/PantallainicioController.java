package com.example.trabajo;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import javax.management.remote.rmi.RMIConnection;
import javax.management.remote.rmi.RMIServer;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.logging.Logger;

import static java.lang.Thread.sleep;

public class PantallainicioController implements Initializable {
    private static final Logger log= Config_log.getLogger();
    @FXML
    private Button nuevaPartida;


    @FXML
    protected void nuevaPartidaClick() {
        Stage ventanaActual= (Stage) nuevaPartida.getScene().getWindow();


        Stage stage = new Stage();
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/trabajo/hello-view.fxml"));
        try {
            Scene scene = new Scene(fxmlLoader.load(), 1400, 800);
            stage.setTitle("Establezca parámetros: ");
            stage.setScene(scene);
            HelloController p = fxmlLoader.getController();
            p.setStage(stage);
            stage.show();



            ServidorRMI.iniciar(p.getJuego());
            iniciarJuego(p);

            ventanaActual.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
    private void iniciarJuego(HelloController controller) throws InterruptedException {

        new Thread(()->{
            Random rand = new Random();

            log.info("Empezamos");

            Zombi z0 = new Zombi(controller.getJuego(), 0);
            z0.start();

            for (int i = 1; i <= 10000; i++) {

                Humano h = new Humano(controller.getJuego(), i);
                h.start();
                controller.getJuego().esperarPausado();
                try{

                    Thread.sleep((long) ((0.5 + 1.5 * rand.nextDouble()) * 1000));
                }catch (InterruptedException e){
                    Thread.currentThread().interrupt();
                }

            }
        }).start();



/*
        try{
            Servidor s= new Servidor(controller.getJuego());
            Registry r= LocateRegistry.createRegistry(1100);
            Naming.rebind("192.168.38.1", s);

            new Thread(()->{
                log.info("Empezamos");
                Zombi z0 = new Zombi(controller.getJuego(), 0);
                z0.start();

                for (int i = 1; i <= 15; i++) {
                    Humano h = new Humano(controller.getJuego(), i);
                    h.start();
                    controller.getJuego().esperarPausado();
                    try {
                        Thread.sleep((long) ((0.5 + 1.5 * rand.nextDouble()) * 1000));
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }


                }
            }).start();




        } catch (RemoteException e) {
            throw new RuntimeException(e);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        log.info("Empezamos");
                Zombi z0 = new Zombi(controller.getJuego(), 0);
                z0.start();

                for (int i = 1; i <= 15; i++) {
                    Humano h = new Humano(controller.getJuego(), i);
                    h.start();
                    controller.getJuego().esperarPausado();
                    try {
                        Thread.sleep((long) ((0.5 + 1.5 * rand.nextDouble()) * 1000));
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }


                }
 */

    }
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.print("Inicialización en ejecución del controlador\n");
    }
}