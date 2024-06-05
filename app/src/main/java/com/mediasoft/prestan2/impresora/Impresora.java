package com.mediasoft.prestan2.impresora;


import com.zj.usbsdk.PrintPic;

/**
 * Created by Ezequiel on 12/14/2014.
 */
public class Impresora {

    public Impresora(){

    }

    public byte[] printImage(String sImg) {

        PrintPic pg = new PrintPic();
        pg.initCanvas(385);
        pg.initPaint();
        pg.drawImage(0, 0, sImg);

        return pg.printDraw();
    }

    public byte[] printImage(String sImg, int x, int y) {

        PrintPic pg = new PrintPic();
        pg.initCanvas(385);
        pg.initPaint();
        pg.drawImage(x, y, sImg);

        return pg.printDraw();
    }
}
