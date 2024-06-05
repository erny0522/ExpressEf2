package com.mediasoft.prestan2.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.mediasoft.prestan2.modelo.PerTipo;

/**
 * Created by Ezequiel on 12/15/2014.
 */
public class DB extends SQLiteOpenHelper {

    private static String nombreDb = "prst2db";
    private static String nombreTabla = "printers";
    private static String tbTipo = "confPerf";
    private static String cola = "cola";
    private static int version1 = 6;

    private SQLiteDatabase db;
    private ContentValues stmt;
    private Cursor cursor;
    private String[] columna = new String[]{
            "id", "nombre", "direccion"
    };
    private PerTipo perTipo;
    private Cursor mCursor;

    public DB(Context context) {
        super(context, nombreDb, null, version1);
    }

    @Override
    public void onCreate(SQLiteDatabase sql) {

        sql.execSQL("create table if not exists " + nombreTabla + " (id integer primary key " +
                "autoincrement, nombre text not null, direccion text not null)");

        sql.execSQL("create table if not exists " + cola + " (id integer primary key " +
                "autoincrement, qr text" +
                " not null, factura text not null, estado integer default 1)");

        sql.execSQL("create table if not exists " + tbTipo +
                "(id integer primary key autoincrement, " +
                "emp text, " +
                "id_rem integer not null, " +
                "nombre text, " +
                "tipo integer not null, " +
                "gps integer default 0, " +
                "estado integer default 1)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sql, int i, int i2) {

        sql.execSQL("create table if not exists " + nombreTabla + " (id integer primary key " +
                "autoincrement, nombre text not null, direccion text not null)");

        sql.execSQL("create table if not exists " + cola + " (id integer primary key " +
                "autoincrement, qr text" +
                " not null, factura text not null, estado integer default 1)");

        sql.execSQL("create table if not exists " + tbTipo +
                "(id integer primary key autoincrement, " +
                "emp text," +
                "id_rem integer not null, " +
                "nombre text, " +
                "tipo integer not null, " +
                "gps integer default 0, " +
                "estado integer default 1)");

        if(!existsColumnInTable(sql, tbTipo, "gps")){
            sql.execSQL("alter table " + tbTipo + " add column gps integer");
        }

    }

    protected boolean existsColumnInTable(SQLiteDatabase inDatabase, String inTable, String columnToCheck) {
        mCursor = null;
        try {
            // Query 1 row
            mCursor = inDatabase.rawQuery("SELECT * FROM " + inTable + " LIMIT 0", null);

            // getColumnIndex() gives us the index (0 to ...) of the column - otherwise we get a -1
            if (mCursor.getColumnIndex(columnToCheck) != -1) {
                return true;
            }else {
                return false;
            }
        } catch (Exception Exp) {
            // Something went wrong. Missing the database? The table?
            //Log.d("... - existsColumnInTable", "When checking whether a column exists in the table, an error occurred: " + Exp.getMessage());
            return false;
        } finally {
            if (mCursor != null){
                mCursor.close();
            }
        }
    }

    public void abrir(){

        db = getWritableDatabase();
    }

    public long insertar(Dispositivo disp){

        stmt = new ContentValues();
        stmt.put(columna[1], disp.getNombre());
        stmt.put(columna[2], disp.getDireccion());
        boolean existe = false;
        cursor = db.query(nombreTabla, columna, null, null, null, null, null);

        for(cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            existe = true;
        }

        if(!existe){
            return db.insert(nombreTabla, null, stmt);
        }else{
            return modificar(disp);
        }
    }

    public String getDispositivo(){

        String temp = "";
        cursor = db.query(nombreTabla, columna, null, null, null, null, null);
        for(cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            temp = cursor.getString(2);
        }

        return temp;
    }

    public int modificar(Dispositivo disp){

        stmt = new ContentValues();
        stmt.put(columna[1], disp.getNombre());
        stmt.put(columna[2], disp.getDireccion());

        return db.update(nombreTabla, stmt, columna[0] + "=1", null);
    }

    public void insertarFactuta(String qr, String factura){

        stmt = new ContentValues();
        stmt.put("qr", qr);
        stmt.put("factura", factura);
        db.insert(cola, null, stmt);
    }

    public String[] getColas(){

        String[] temp = null;
        cursor = db.rawQuery("select qr, factura from " + cola + " " +
                "where estado = 1", new String[] {});
        for(cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            temp = new String[2];
            temp[0] = cursor.getString(0);
            temp[1] = cursor.getString(1);
        }

        return temp;
    }

    public void eliminarColas(){

        db.execSQL("delete from " + cola);
    }

    // Tipo
    public void insertarPerTipo(PerTipo perTipo){

        int est = 0;
        stmt = new ContentValues();
        stmt.put("emp", perTipo.getEmp());
        stmt.put("id_rem", perTipo.getIdRemote());
        stmt.put("nombre", perTipo.getNombre());
        stmt.put("tipo", perTipo.getTipo());
        stmt.put("gps", perTipo.getGps());
        stmt.put("estado", 1);
        est = db.update(tbTipo, stmt, "id = 1", null);
        if(est == 0){
            stmt.put("id", 1);
            db.insert(tbTipo, null, stmt);
        }

        Log.e("Inser", "" + perTipo.getNombre());
    }

    public PerTipo getPerTipo(){

        try{
            cursor = db.rawQuery("select id_rem, emp, tipo, nombre, gps from " + tbTipo + " " +
                    "where id = 1", new String[] {});

            if(cursor.moveToNext()) {
                if (!cursor.getString(0).isEmpty()) {
                    perTipo = new PerTipo();
                    perTipo.setIdRemote(cursor.getInt(0));
                    perTipo.setEmp(cursor.getString(1));
                    perTipo.setTipo(cursor.getInt(2));
                    perTipo.setNombre(cursor.getString(3));
                    perTipo.setGps(cursor.getInt(4));
                }
            }
            cursor.close();
        }catch (Exception e){}

        return perTipo;
    }

    public void eliminarPerTipo(){

        db.execSQL("delete from " + tbTipo);
    }
    // Fin tipo

    public void cerrar(){

        db.close();
    }
}
