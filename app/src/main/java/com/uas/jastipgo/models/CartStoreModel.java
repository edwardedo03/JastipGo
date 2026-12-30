package com.uas.jastipgo.models;

import com.uas.jastipgo.utils.CurrencyUtils;

import java.math.BigDecimal;
import java.util.List;

public class CartStoreModel {
    private final String name;
    private final String info;
    private final List<CartProductModel> products;
    private final String currencyCode;
    private final int serviceFeeBps;
    private BigDecimal exchangeRate;
    private boolean rateFailed;

    public CartStoreModel(String name, String info, List<CartProductModel> products) {
        this(name, info, products, "IDR", 1000);
    }

    public CartStoreModel(String name, String info, List<CartProductModel> products, String currencyCode) {
        this(name, info, products, currencyCode, 1000);
    }

    public CartStoreModel(String name, String info, List<CartProductModel> products,
                          String currencyCode, int serviceFeeBps) {
        this.name = name;
        this.info = info;
        this.products = products;
        this.currencyCode = currencyCode == null ? "IDR" : currencyCode;
        this.serviceFeeBps = serviceFeeBps;
    }

    public String getName() {
        return name;
    }

    public String getInfo() {
        return info;
    }

    public List<CartProductModel> getProducts() {
        return products;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public int getServiceFeeBps() {
        return serviceFeeBps;
    }

    public void setExchangeRate(BigDecimal exchangeRate) {
        this.exchangeRate = exchangeRate;
        this.rateFailed = false;
    }

    public BigDecimal getExchangeRate() {
        return exchangeRate;
    }

    public void setRateFailed() {
        this.exchangeRate = null;
        this.rateFailed = true;
    }

    public boolean isRateFailed() {
        return rateFailed;
    }

    public long getSubtotal() {
        long subtotal = 0;
        for (CartProductModel product : products) {
            subtotal = Math.addExact(subtotal, product.getSubtotal());
        }
        return subtotal;
    }

    public long getConvertedSubtotal() {
        if (exchangeRate == null) throw new IllegalStateException("Kurs belum tersedia");
        return CurrencyUtils.convertToIdr(getSubtotal(), exchangeRate);
    }

    public long getServiceFee() {
        return CurrencyUtils.calculateServiceFeeIdr(getConvertedSubtotal(), serviceFeeBps);
    }

    public long getTotal() {
        return Math.addExact(getConvertedSubtotal(), getServiceFee());
    }
}
