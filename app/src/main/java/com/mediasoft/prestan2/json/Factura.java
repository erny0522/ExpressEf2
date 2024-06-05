package com.mediasoft.prestan2.json;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Created by Ezequiel on 12/11/2014.
 */
public class Factura {

    private ArrayList<String> factura;
    private JSONObject jsonObjecto;
    private JSONArray jsonArray;

    public Factura(String json){

        try {
            //jsonObjecto = new JSONObject(json);
            jsonArray = new JSONArray(json);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public int getCantidad(){

        return jsonArray.length();
    }

    public JSONArray getFacturas(){

        return jsonArray;
    }
}
