package com.jroblero.posapp.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.jroblero.posapp.data.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private DatabaseHelper dbHelper;

    public ProductDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    // Insertar o actualizar producto
    public void insertOrUpdate(Product product) {

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("id", product.getId());
        values.put("title", product.getTitle());
        values.put("price", product.getPrice());
        values.put("stock", product.getStock());
        values.put("updated_at", product.getUpdatedAt());

        // Intentar actualizar primero
        int rows = db.update(DatabaseHelper.TABLE_PRODUCTS, values,
                "id = ?", new String[]{String.valueOf(product.getId())});

        if (rows == 0) {
            // No existía → insertar
            db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values);
        }

        db.close();
    }

    // Obtener todos los productos
    public List<Product> getAll() {

        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(DatabaseHelper.TABLE_PRODUCTS,
                null, null, null, null, null, "id ASC");

        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                p.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                p.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                p.setStock(cursor.getInt(cursor.getColumnIndexOrThrow("stock")));
                p.setUpdatedAt(cursor.getString(cursor.getColumnIndexOrThrow("updated_at")));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}
