
package com.uas.jastipgo.models;

import java.math.BigDecimal;

public class ExchangeRateModel {

    private final String date;
    private final String base;
    private final String quote;
    private final BigDecimal rate;

    public ExchangeRateModel(
            String date,
            String base,
            String quote,
            BigDecimal rate
    ) {
        if (date == null || base == null || quote == null || rate == null) {
            throw new IllegalArgumentException("Data kurs tidak boleh kosong");
        }

        if (rate.signum() <= 0) {
            throw new IllegalArgumentException("Kurs harus lebih besar dari nol");
        }

        this.date = date;
        this.base = base;
        this.quote = quote;
        this.rate = rate;
    }

    public String getDate() {
        return date;
    }

    public String getBase() {
        return base;
    }

    public String getQuote() {
        return quote;
    }

    public BigDecimal getRate() {
        return rate;
    }
}
