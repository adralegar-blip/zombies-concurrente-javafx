package com.example.trabajo;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Config_log {
    private static final Logger log= Logger.getLogger("ResgistroApocalipsis");
    static{
        configurarLogger();
    }

    private static void configurarLogger(){
        try{
            FileHandler archivoLog= new FileHandler("registro.txt", true);
            archivoLog.setFormatter(new SimpleFormatter());
            archivoLog.setLevel(Level.ALL);

            log.setUseParentHandlers(false);
            log.addHandler(archivoLog);
            log.setLevel(Level.ALL);
        }catch (IOException e){
            System.err.println("Error al inicializar el sistema de losgs: "+e.getMessage());

        }


    }
    public static Logger getLogger(){
        return log;
    }
}
