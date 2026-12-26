package com.example.perf_homework.hexagonal.domain;

public class PriceRecord {

    private String product;
    private double price;

    public PriceRecord() {
    }

    public PriceRecord(String product, double price) {
        this.product = product;
        this.price = price;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}