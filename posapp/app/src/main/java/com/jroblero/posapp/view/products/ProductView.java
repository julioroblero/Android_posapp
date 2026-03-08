package com.jroblero.posapp.view.products;

import com.jroblero.posapp.data.model.Product;
import java.util.List;

public interface ProductView {
    void showLoading();
    void hideLoading();
    void showProducts(List<Product> products);
    void showError(String message);
}
