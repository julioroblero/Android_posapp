package com.jroblero.posapp.view.products;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jroblero.posapp.R;
import com.jroblero.posapp.data.model.Product;
import com.jroblero.posapp.presenter.ProductPresenter;
import com.jroblero.posapp.data.repository.SaleRepository;
import com.jroblero.posapp.realtime.FirebaseCommandListener;
import com.jroblero.posapp.view.home.HomeActivity;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import android.widget.Button;


public class ProductActivity extends AppCompatActivity implements ProductView {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private ProductPresenter presenter;
    private ProductAdapter adapter;
    private TextView tvUser;

    private double total = 0;
    private TextView tvTotal;
    private TextView tvEstado;
    private List<Product> productList;

    private Button btnGuardar;
    private String username;

    private Button btnVolver;
    private Button btnEnviar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        tvUser = findViewById(R.id.tvUser);

        tvTotal = findViewById(R.id.tvTotal);
        tvEstado = findViewById(R.id.tvEstado);
        tvTotal.setText("0");

        // Activar listener
        FirebaseCommandListener listener = new FirebaseCommandListener(this,"store_1");
        listener.startListening();
        //Ahora la app escucha en tiempo real:
        // /pos/store_1/commands


        username = getIntent().getStringExtra("username");
        if(username != null){
            // Mostrar en un TextView, por ejemplo
            tvUser.setText("Usuario: " + username);
        }

        //------------------------


        SaleRepository repo1 = new SaleRepository(this);
        String estado1 = repo1.VerificaPendientes();
        if(estado1.equals("PENDING")){
            tvEstado.setText("Estado: PENDING");
        }else{
            tvEstado.setText("Estado: SYNCED");
        }

        // ----------------------

        btnEnviar = findViewById(R.id.btnEnviar);
        btnEnviar.setOnClickListener(v -> {

            enviarVentas();
            adapter.LimpiarListaProducto();
            //Intent intent = new Intent(ProductActivity.this, HomeActivity.class);
            //intent.putExtra("username", username);
            //startActivity(intent);
        });

        // ----------------------

        btnVolver = findViewById(R.id.btnVolver);
        btnVolver.setOnClickListener(v -> {
            //tvUser.setText("Nueva ventana abierta - Usuario: " + username);
            Intent intent = new Intent(ProductActivity.this, HomeActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });


        //------------------------

        btnGuardar = findViewById(R.id.btnGuardar);
        btnGuardar.setOnClickListener(v -> {

            List<Product> selectedProducts = adapter.getSelectedProducts();

            if(selectedProducts.isEmpty()){
                Toast.makeText(this,"Seleccione productos",Toast.LENGTH_SHORT).show();
                return;
            }

            SaleRepository repo = new SaleRepository(this);

            repo.saveSale(username, total, selectedProducts);

            tvEstado.setText("PENDING");

            Toast.makeText(this,"Venta guardada localmente",Toast.LENGTH_LONG).show();


        });



        //------------------------

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // IMPORTANTE: inicializar lista
        productList = new ArrayList<>();
        adapter = new ProductAdapter(this, productList, (price, isChecked) -> {

            if (isChecked) {
                total += price;
            } else {
                total -= price;
            }

            tvTotal.setText(String.format(java.util.Locale.US, "%.2f", total));

        });

        recyclerView.setAdapter(adapter);

        presenter = new ProductPresenter(this,this);
        presenter.loadProducts();
    }



    private void enviarVentas() {

        SaleRepository repo = new SaleRepository(this);
        String estado = repo.VerificaPendientes();



        if ("PENDING".equals(estado)) {
            repo.EnviarDatosApi(this);
            repo.ActualizaPendientes();
            tvEstado.setText("SYNCED");

            Toast.makeText(this,
                    "Ventas sincronizadas",
                    Toast.LENGTH_SHORT).show();

        } else {

            Toast.makeText(this,
                    "No hay ventas pendientes",
                    Toast.LENGTH_SHORT).show();
        }
    }







    @Override
    public void showLoading() { progressBar.setVisibility(android.view.View.VISIBLE); }

    @Override
    public void hideLoading() { progressBar.setVisibility(android.view.View.GONE); }

    @Override
    public void showProducts(List<Product> products) { adapter.setProducts(products); }

    @Override
    public void showError(String message) { Toast.makeText(this,message,Toast.LENGTH_LONG).show(); }
}
