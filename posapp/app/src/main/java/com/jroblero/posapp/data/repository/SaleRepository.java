package com.jroblero.posapp.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.Cursor;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;

import com.jroblero.posapp.data.local.DatabaseHelper;
import com.jroblero.posapp.data.model.Product;
import com.jroblero.posapp.data.model.Sale;
import com.jroblero.posapp.data.model.SaleItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SaleRepository {

    private DatabaseHelper dbHelper;

    public SaleRepository(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void saveSale(String username, double total, List<Product> products) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues saleValues = new ContentValues();

        saleValues.put("total", total);
        saleValues.put("status", "PENDING");

        String date = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        saleValues.put("created_at", date);
        saleValues.put("nombre_usuario", username);
        saleValues.put("firebase_synced", 0);

        long saleId = db.insert("sales", null, saleValues);

        for (Product p : products) {

            ContentValues detailValues = new ContentValues();

            detailValues.put("sale_id", saleId);
            detailValues.put("product_id", p.getId());
            detailValues.put("quantity", 1);
            detailValues.put("price", p.getPrice());

            db.insert("sale_detail", null, detailValues);
        }

        db.close();
    }


    public String VerificaPendientes() {

        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String sql = "SELECT COUNT(*) FROM sales WHERE status = 'PENDING'";
            cursor = db.rawQuery(sql, null);

            if (cursor != null && cursor.moveToFirst()) {

                int count = cursor.getInt(0);

                if (count > 0) {
                    return "PENDING";
                }

            }

        } catch (Exception e) {
            e.printStackTrace();
            return "SYNCED"; // valor seguro en caso de error
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return "SYNCED";
    }

    public Sale getLastSale() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id,total FROM sales ORDER BY id DESC LIMIT 1", null );

        Sale sale = new Sale();

        if (cursor.moveToFirst()) {

            sale.setId(String.valueOf(cursor.getInt(0)));
            sale.setTotal(cursor.getDouble(1));

        }

        cursor.close();
        db.close();

        return sale;
    }


    public void ActualizaPendientes() {

        SQLiteDatabase db = null;

        try {

            db = dbHelper.getWritableDatabase();

            String sql = "UPDATE sales SET status='SYNCED' WHERE status='PENDING'";

            db.execSQL(sql);

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            if (db != null && db.isOpen()) {
                db.close();
            }

        }
    }


    public void EnviarDatosApi(Context context) {

        try {

            String estado = VerificaPendientes();

            if (!"PENDING".equals(estado)) {
                return;
            }

            SQLiteDatabase db = dbHelper.getReadableDatabase();

            Cursor cursor = db.rawQuery(
                    "SELECT * FROM sales WHERE status='PENDING' AND firebase_synced=0",
                    null
            );

            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                double total = cursor.getDouble(1);
                String status = cursor.getString(2);
                String created_at = cursor.getString(3);
                String usuario = cursor.getString(4);

                EnviarDatos(context, id, total, status, created_at, usuario);

            }

            cursor.close();
            db.close();

        } catch (Exception e) {

            e.printStackTrace();

        }

    }


    // Controla duplicación
    private void EnviarDatos(Context context,
                             int saleId,
                             double total,
                             String status,
                             String createdAt,
                             String usuario) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> sale = new HashMap<>();

        sale.put("id", saleId);
        sale.put("total", total);
        sale.put("status", status);
        sale.put("created_at", createdAt);
        sale.put("nombre_usuario", usuario);

        db.collection("sale")
                .document(String.valueOf(saleId))
                .set(sale)
                .addOnSuccessListener(aVoid -> {

                    enviarDetalleVenta(String.valueOf(saleId));
                    marcarVentaSincronizada(saleId);
                    ActualizaRealtime("store_1", String.valueOf(saleId));

                })
                .addOnFailureListener(e -> {

                    e.printStackTrace();

                });
    }



    // Controla duplicación
    private void enviarDetalleVenta(String saleId) {

        try {

            SQLiteDatabase dbLocal = dbHelper.getReadableDatabase();

            Cursor cursor = dbLocal.rawQuery(
                    "SELECT sale_id,product_id,quantity,price FROM sale_detail WHERE sale_id=?",
                    new String[]{String.valueOf(saleId)}
            );

            FirebaseFirestore db = FirebaseFirestore.getInstance();

            while (cursor.moveToNext()) {

                int productId = cursor.getInt(1);

                Map<String, Object> detail = new HashMap<>();

                detail.put("sale_id", saleId);
                detail.put("product_id", productId);
                detail.put("quantity", cursor.getInt(2));
                detail.put("price", cursor.getDouble(3));

                String docId = saleId + "_" + productId;

                db.collection("sale_detail")
                        .document(docId)
                        .set(detail);

            }

            cursor.close();
            dbLocal.close();

        } catch (Exception e) {

            e.printStackTrace();

        }
    }


    public void marcarVentaSincronizada(int saleId){

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("firebase_synced",1);

        db.update(
                "sales",
                values,
                "id=?",
                new String[]{String.valueOf(saleId)}
        );

        db.close();
    }


    public void ActualizaRealtime(String storeId, String saleId) {

        try {

            DatabaseReference ref = FirebaseDatabase
                    .getInstance()
                    .getReference("pos")
                    .child(storeId)
                    .child("commands");

            String commandId = saleId;

            Map<String, Object> data = new HashMap<>();
            data.put("type", "PRINT_LAST_SALE");

            ref.child(commandId).setValue(data);


        } catch (Exception e) {

            e.printStackTrace();

        }
    }


    public Sale getSaleById(String saleId) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id,total FROM sales WHERE id=?",
                new String[]{saleId});

        if(cursor != null && cursor.moveToFirst()){

            Sale sale = new Sale();

            sale.setId(cursor.getString(
                    cursor.getColumnIndexOrThrow("id")));

            sale.setTotal(cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total")));

            cursor.close();

            sale.setItems(getSaleItems(saleId));

            return sale;
        }

        if(cursor != null)
            cursor.close();

        return null;
    }





    public List<Sale> getAllSales() {

        List<Sale> sales = new ArrayList<>();

        try {

            // Aquí normalmente leerías desde SQLite, Room o memoria
            // Simulación simple

            // TODO: reemplazar con acceso real a base de datos

        } catch (Exception e) {
            e.printStackTrace();
        }

        return sales;
    }


    public List<SaleItem> getSaleItems(String saleId){

        List<SaleItem> items = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT product_id, quantity, price FROM sale_detail WHERE sale_id=?",
                new String[]{saleId});

        if(cursor != null){

            while(cursor.moveToNext()){

                SaleItem item = new SaleItem();

                item.setName(cursor.getString(
                        cursor.getColumnIndexOrThrow("product_id")));

                item.setQuantity(cursor.getInt(
                        cursor.getColumnIndexOrThrow("quantity")));

                item.setPrice(cursor.getDouble(
                        cursor.getColumnIndexOrThrow("price")));

                items.add(item);
            }

            cursor.close();
        }

        return items;
    }












}