package com.mediasoft.prestan2.servidor;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mediasoft.prestan2.Position;
import com.mediasoft.prestan2.modelo.PerTipo;

import java.util.HashMap;
import java.util.Map;

public class FirebaseServices {

    private static FirebaseAuth mAuth;
    private static FirebaseDatabase databaseFirebase;
    private static DatabaseReference referenciaFirebase;

    public static void enviarCoordenadas(Position position, PerTipo perTipo){

        if (databaseFirebase == null) {
            databaseFirebase = FirebaseDatabase.getInstance();
        }

        if (referenciaFirebase == null) {
            referenciaFirebase = databaseFirebase.getReference("coordenadas2");
        }

        if (databaseFirebase != null && referenciaFirebase != null && perTipo != null) {
            Map<String, Position> coordenadaUser = new HashMap<>();
            Log.i("FIREBASE_SERVICE","se envio");
            coordenadaUser.put("coordenada", position);

            try {
                String key = referenciaFirebase.child("" + perTipo.getIdRemote()).child("registros").push().getKey();
                referenciaFirebase.child(perTipo.getEmp()).child("" + perTipo.getIdRemote()).child("registros").setValue(position);
//                referenciaFirebase.child(perTipo.getEmp()).child("" + perTipo.getIdRemote()).child("registros").child(key).setValue(position).addOnCompleteListener(new OnCompleteListener<Void>() {

                referenciaFirebase.child(perTipo.getEmp()).child("" + perTipo.getIdRemote()).child("registros").setValue(position).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        task.isComplete();

                        Log.i("FIREBASE_SEND","Se envio : "+ task.isComplete());
                        Log.i("FIREBASE_SEND","Se envio emp : "+ perTipo.getEmp());

                        if(!task.isComplete()){
                            Log.i("FIREBASE_SEND","No se  envio : "+ task.isComplete());
                        }
                    }
                });
            } catch (Exception e) {
                Log.i("TRACKING_CONTROLLER", "NO ENTRO: ");
            }
        }
    }

    public static FirebaseDatabase getDatabaseFirebase() {
        return databaseFirebase;
    }

    public static DatabaseReference getReferenciaFirebase() {
        return referenciaFirebase;
    }

    public static void verificarConexion(){
    }
}
