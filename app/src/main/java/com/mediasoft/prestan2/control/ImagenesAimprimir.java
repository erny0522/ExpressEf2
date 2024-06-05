package com.mediasoft.prestan2.control;

/**
 * Created by Ezequiel on 21/2/2017.
 */

public class ImagenesAimprimir {

    private static boolean printLogo;
    private static boolean printQR;

    public static boolean isPrintLogo() {
        return printLogo;
    }

    public static void setPrintLogo(boolean printLogo) {
        ImagenesAimprimir.printLogo = printLogo;
    }

    public static boolean isPrintQR() {
        return printQR;
    }

    public static void setPrintQR(boolean printQR) {
        ImagenesAimprimir.printQR = printQR;
    }
}
