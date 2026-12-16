package com.example.centrorecargas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        URL ruta = HelloApplication.class.getResource("inicio-view.fxml");

        System.out.println("Ruta FXML: " + ruta);

        if (ruta == null) {
            throw new RuntimeException("No se encontró inicio-view.fxml");
        }

        FXMLLoader loader = new FXMLLoader(ruta);
        Scene scene = new Scene(loader.load());

        stage.setTitle("Centro de Recargas");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}