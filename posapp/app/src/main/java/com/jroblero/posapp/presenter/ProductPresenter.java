package com.jroblero.posapp.presenter;

import android.content.Context;

import com.jroblero.posapp.data.model.Product;
import com.jroblero.posapp.data.repository.ProductRepository;
import com.jroblero.posapp.view.products.ProductView;

import java.util.List;

public class ProductPresenter {

    private ProductView view;
    private ProductRepository repository;

    public ProductPresenter(Context context, ProductView view){
        this.view = view;
        repository = new ProductRepository(context);
    }

    public void loadProducts(){
        view.showLoading();
        repository.getProducts(new ProductRepository.ProductsCallback() {
            @Override
            public void onSuccess(List<Product> products) {
                view.hideLoading();
                view.showProducts(products);
            }

            @Override
            public void onError(String message) {
                view.hideLoading();
                view.showError(message);
            }
        });
    }
}
