package com.jroblero.posapp.realtime;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.database.*;

import com.jroblero.posapp.view.print.PrintSaleActivity;
import com.jroblero.posapp.data.repository.SaleRepository;
import com.jroblero.posapp.data.model.Sale;

public class FirebaseCommandListener {

    private Context context;
    private String storeId;
    private DatabaseReference ref;
    private boolean isFirstLoad = true;

    public FirebaseCommandListener(Context context, String storeId) {
        this.context = context;
        this.storeId = storeId;
    }

    public void startListening() {

        ref = FirebaseDatabase
                .getInstance()
                .getReference("pos")
                .child(storeId)
                .child("commands");
                //.child("type");

        ref.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                // 🔴 Ignorar la primera lectura
                if (isFirstLoad) {
                    isFirstLoad = false;
                    return;
                }


                for (DataSnapshot command : snapshot.getChildren()) {

                    String type = command.child("type").getValue(String.class);

                    if ("PRINT_LAST_SALE".equals(type)) {
                        imprimirUltimaVenta();
                        limpiarComando();
                    }
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(context, "Firebase error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void limpiarComando() {

        if (ref != null) {
            ref.setValue(null);
        }

    }

    private void imprimirUltimaVenta() {

        try {

            SaleRepository repo = new SaleRepository(context);

            // Obtener última venta registrada
            Sale sale = repo.getLastSale();

            if (sale == null) {

                Toast.makeText(context,
                        "No hay ventas para imprimir",
                        Toast.LENGTH_SHORT).show();

                return;
            }

            // Lanzar Activity de impresión POS
            Intent intent = new Intent(context, PrintSaleActivity.class);
            intent.putExtra("sale_id", sale.getId());

            // Necesario porque se ejecuta desde un listener
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            context.startActivity(intent);

        } catch (Exception e) {

            e.printStackTrace();

            Toast.makeText(context,
                    "Error al iniciar impresión",
                    Toast.LENGTH_LONG).show();
        }
    }










}