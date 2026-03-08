package com.jroblero.posapp.printer;

import com.jroblero.posapp.data.model.Sale;
import com.jroblero.posapp.data.model.SaleItem;

public class PrinterManager {

    public String generarTicket(Sale sale){

        StringBuilder ticket = new StringBuilder();

        ticket.append("------ STORE ------\n");

        if(sale.getItems()!=null){

            for(SaleItem item : sale.getItems()){

                ticket.append(item.getName())
                        .append(" x")
                        .append(item.getQuantity())
                        .append(" $")
                        .append(item.getPrice())
                        .append("\n");
            }
        }

        ticket.append("-------------------\n");
        ticket.append("TOTAL: $")
                .append(sale.getTotal())
                .append("\n");
        ticket.append("-------------------\n");

        return ticket.toString();
    }
}