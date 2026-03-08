package com.jroblero.posapp.view.print;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.jroblero.posapp.R;
import com.jroblero.posapp.data.model.Sale;
import com.jroblero.posapp.data.repository.SaleRepository;
import com.jroblero.posapp.printer.PrinterManager;

public class PrintSaleActivity extends AppCompatActivity {

    private TextView tvFactura;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_print_sale);

        tvFactura = findViewById(R.id.tvFactura);
        btnVolver = findViewById(R.id.btnVolver);

        String saleId = getIntent().getStringExtra("sale_id");

        cargarVenta(saleId);

        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarVenta(String saleId){

        SaleRepository repo = new SaleRepository(this);

        Sale sale = repo.getSaleById(saleId);

        if(sale==null){
            tvFactura.setText("No existe venta");
            return;
        }

        PrinterManager printer = new PrinterManager();

        String ticket = printer.generarTicket(sale);

        tvFactura.setText(ticket);
    }
}