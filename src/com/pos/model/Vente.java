package com.pos.model;

import java.sql.Timestamp;

public class Vente {

    private int id;
    private Timestamp dateVente;
    private double total;
    private int userId;
    private Integer clientId;

    public Vente() {
    }

    public Vente(int id, Timestamp dateVente, double total, int userId, Integer clientId) {
        this.id = id;
        this.dateVente = dateVente;
        this.total = total;
        this.userId = userId;
        this.clientId = clientId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Timestamp getDateVente() {
        return dateVente;
    }

    public void setDateVente(Timestamp dateVente) {
        this.dateVente = dateVente;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getClientId() {
        return clientId;
    }

    public void setClientId(Integer clientId) {
        this.clientId = clientId;
    }
}
