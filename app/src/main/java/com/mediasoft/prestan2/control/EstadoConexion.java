package com.mediasoft.prestan2.control;

/**
 * Created by Ezequiel on 25/9/2015.
 */
public class EstadoConexion {

    private static boolean CONECTADO = true;

    public static boolean isCONECTADO() {
        return CONECTADO;
    }

    public static void setCONECTADO(boolean CONECTADO) {

        EstadoConexion.CONECTADO = CONECTADO;
    }
}
