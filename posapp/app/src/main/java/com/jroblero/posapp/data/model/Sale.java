package com.jroblero.posapp.data.model;

import java.util.List;

public class Sale {

    private String id;
    private double total;
    private List<SaleItem> items;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public List<SaleItem> getItems() {
        return items;
    }






    public void setItems(List<SaleItem> items) {
        this.items = items;
    }
}