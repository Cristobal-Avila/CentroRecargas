package com.example.centrorecargas;

import com.example.centrorecargas.conexion.ConexionDB;
import javafx.application.Application;

public class Launcher {

    public static void main(String[] args) {

        ConexionDB.conectar();

        Application.launch(HelloApplication.class, args);
    }
}