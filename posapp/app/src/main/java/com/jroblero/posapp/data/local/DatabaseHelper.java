package com.jroblero.posapp.data.local;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "posapp.db";
    private static final int DB_VERSION = 3;
    public static final String TABLE_PRODUCTS = "products";
    private static SQLiteDatabase database;


    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + "(" +
                "id INTEGER PRIMARY KEY," +
                "title TEXT," +
                "price REAL," +
                "stock INTEGER," +
                "updated_at TEXT" +
                ")";
        db.execSQL(CREATE_PRODUCTS_TABLE);


        // TABLA SALES
        db.execSQL(
                "CREATE TABLE sales (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "total REAL," +
                        "status TEXT," +
                        "created_at TEXT," +
                        "nombre_usuario TEXT," +
                        "firebase_synced INTEGER DEFAULT 0)"
        );

        // TABLA SALE DETAIL
        db.execSQL(
                "CREATE TABLE sale_detail (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "sale_id INTEGER," +
                        "product_id INTEGER," +
                        "quantity INTEGER," +
                        "price REAL)"
        );
    }


    // Abrir base de datos
    public static SQLiteDatabase openDatabase(Context context) {

        try {

            if (database == null || !database.isOpen()) {

                DatabaseHelper dbHelper = new DatabaseHelper(context);
                database = dbHelper.getWritableDatabase();

            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return database;
    }

    // Obtener instancia abierta
    public static SQLiteDatabase getDatabase() {
        return database;
    }



    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS sales");
        db.execSQL("DROP TABLE IF EXISTS sale_detail");
        onCreate(db);
    }
}
