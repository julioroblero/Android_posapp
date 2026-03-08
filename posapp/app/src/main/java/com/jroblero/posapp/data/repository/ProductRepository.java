package com.jroblero.posapp.data.repository;

import android.content.Context;
import android.util.Log;

import com.jroblero.posapp.data.api.ApiClient;
import com.jroblero.posapp.data.api.AuthApi;
import com.jroblero.posapp.data.local.ProductDAO;
import com.jroblero.posapp.data.model.Product;
import com.jroblero.posapp.data.model.ProductsResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductRepository {

    private ProductDAO productDAO;
    private AuthApi api;

    public ProductRepository(Context context){
        productDAO = new ProductDAO(context);
        api = ApiClient.getClient(context).create(AuthApi.class);
    }

    // Obtener productos offline-first
    public void getProducts(ProductsCallback callback){

        // Primero, leer base local
        List<Product> localProducts = productDAO.getAll();
        if(!localProducts.isEmpty()){
            callback.onSuccess(localProducts);
        }

        // Intentar sincronizar desde API
        api.getProducts().enqueue(new Callback<ProductsResponse>() {
            @Override
            public void onResponse(Call<ProductsResponse> call, Response<ProductsResponse> response) {
                if(response.isSuccessful() && response.body()!=null){
                    List<Product> apiProducts = response.body().getProducts();
                    // Guardar / actualizar en SQLite
                    for(Product p : apiProducts){
                        productDAO.insertOrUpdate(p);
                    }
                    callback.onSuccess(apiProducts);
                }
            }

            @Override
            public void onFailure(Call<ProductsResponse> call, Throwable t) {
                Log.e("ProductRepository","Error API: "+t.getMessage());
                if(localProducts.isEmpty()){
                    callback.onError("No hay productos disponibles");
                }
            }
        });
    }

    public interface ProductsCallback {
        void onSuccess(List<Product> products);
        void onError(String message);
    }
}