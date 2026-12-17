package com.example.trabajo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.management.remote.rmi.RMIServerImpl;
import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/trabajo/pantallai-inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 650, 700);
        stage.setTitle("Apocalipsis:Inicio");
        stage.setScene(scene);
        stage.show();

        //Aqui tengo que meter un hilo que me actualice la info en timepo real
        //o buscar otra forma de que se vaya actualizando
    }



    public static void main(String[] args) {
        launch(args);
    }


}