package com.jroblero.posapp.view.products;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.jroblero.posapp.R;
import com.jroblero.posapp.data.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> productList;




    private List<Product> selectedProducts = new ArrayList<>();

    // Listener para enviar cambios de total al Activity
    public interface OnProductCheckedListener {
        void onProductChecked(double price, boolean isChecked);

        //void actualizarTotal(double precio, boolean seleccionado);


    }

    private OnProductCheckedListener listener;

    public ProductAdapter(Context context, List<Product> productList, OnProductCheckedListener listener) {
        this.context = context;
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_product, parent, false);

        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        Product product = productList.get(position);

        holder.tvTitle.setText(product.getTitle());
        holder.tvPrice.setText("Precio: $" + product.getPrice());
        holder.tvStock.setText("Stock: " + product.getStock());

        // jroblero
        holder.chkProduct.setChecked(product.isSelected());

        // Filas intercaladas
        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.parseColor("#6BE8E4"));
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
        }

        // Evitar reciclado incorrecto
        holder.chkProduct.setOnCheckedChangeListener(null);

        holder.chkProduct.setChecked(selectedProducts.contains(product));

        holder.chkProduct.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if (isChecked) {
                selectedProducts.add(product);
            } else {
                selectedProducts.remove(product);
            }

            // LLAMADA AL METODO EN LA ACTIVITY
            //listener.actualizarTotal(product.getPrice(), isChecked);

            // Informar al Activity para actualizar total
            if (listener != null) {
                listener.onProductChecked(product.getPrice(), isChecked);
            }

        });

    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public List<Product> getSelectedProducts() {
        return selectedProducts;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitle;
        TextView tvPrice;
        TextView tvStock;
        CheckBox chkProduct;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            chkProduct = itemView.findViewById(R.id.chkProduct);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvStock = itemView.findViewById(R.id.tvStock);
        }
    }

    public void setProducts(List<Product> products) {

        this.productList = products;

        notifyDataSetChanged();
    }



    public void LimpiarListaProducto() {

        try {

            for (Product p : productList) {
                p.setSelected(false);   // o p.selected = false dependiendo de tu modelo
            }

            notifyDataSetChanged();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }





}
