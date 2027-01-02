package com.uas.jastipgo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.uas.jastipgo.utils.CurrencyUtils;

import org.junit.Test;

import java.math.BigDecimal;

public class CurrencyUtilsTest {
    @Test
    public void mapsCanonicalAndLegacyCountryNames() {
        assertEquals("JPY", CurrencyUtils.getCurrencyCode("Japan"));
        assertEquals("KRW", CurrencyUtils.getCurrencyCode("Korea Selatan"));
        assertEquals("IDR", CurrencyUtils.getCurrencyCode("Indonesia"));
        assertEquals("EUR", CurrencyUtils.getCurrencyCode("France"));
        assertEquals("GBP", CurrencyUtils.getCurrencyCode("United Kingdom"));
        assertEquals("KRW", CurrencyUtils.getCurrencyCode("Seoul, Korea Selatan"));
    }

    @Test
    public void convertsPercentageToBasisPointsWithinRange() {
        assertEquals(1000, CurrencyUtils.percentageToBasisPoints("10"));
        assertEquals(750, CurrencyUtils.percentageToBasisPoints("7.5"));
        assertEquals(1, CurrencyUtils.percentageToBasisPoints("0,01"));
        assertEquals(10000, CurrencyUtils.percentageToBasisPoints("100"));
        assertThrows(IllegalArgumentException.class, () -> CurrencyUtils.percentageToBasisPoints("100.01"));
    }

    @Test
    public void roundsConvertedSubtotalAndServiceFeeToWholeIdr() {
        assertEquals(102, CurrencyUtils.convertToIdr(100, new BigDecimal("1.02")));
        assertEquals(8, CurrencyUtils.calculateServiceFeeIdr(100, 750));
    }

    @Test
    public void wishlistConversionRejectsMissingOrNonPositiveRates() {
        assertThrows(IllegalArgumentException.class, () -> CurrencyUtils.convertToIdr(100, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> CurrencyUtils.convertToIdr(100, null));
    }
}
