
package com.uas.jastipgo.models;

public class TripModel {

    private long id;
    private long jastiperId;

    private String destination;
    private String country;
    private String description;
    private String imagePath;

    private String departureDate;
    private String returnDate;
    private String jastipDeadline;

    private int quotaTotal;
    private int quotaFilled;

    private String status;
    private String currencyCode;
    private int serviceFeeBps;

    public TripModel(
            long id,
            long jastiperId,
            String destination,
            String country,
            String description,
            String departureDate,
            String returnDate,
            String jastipDeadline,
            int quotaTotal,
            int quotaFilled,
            String status
    ) {
        this(id, jastiperId, destination, country, description, departureDate,
                returnDate, jastipDeadline, quotaTotal, quotaFilled, status, null, "IDR", 1000);
    }

    public TripModel(
            long id,
            long jastiperId,
            String destination,
            String country,
            String description,
            String departureDate,
            String returnDate,
            String jastipDeadline,
            int quotaTotal,
            int quotaFilled,
            String status,
            String imagePath
    ) {
        this(id, jastiperId, destination, country, description, departureDate, returnDate,
                jastipDeadline, quotaTotal, quotaFilled, status, imagePath, "IDR", 1000);
    }

    public TripModel(
            long id,
            long jastiperId,
            String destination,
            String country,
            String description,
            String departureDate,
            String returnDate,
            String jastipDeadline,
            int quotaTotal,
            int quotaFilled,
            String status,
            String imagePath,
            String currencyCode,
            int serviceFeeBps
    ) {
        this.id = id;
        this.jastiperId = jastiperId;
        this.destination = destination;
        this.country = country;
        this.description = description;
        this.imagePath = imagePath;
        this.departureDate = departureDate;
        this.returnDate = returnDate;
        this.jastipDeadline = jastipDeadline;
        this.quotaTotal = quotaTotal;
        this.quotaFilled = quotaFilled;
        this.status = status;
        this.currencyCode = currencyCode == null ? "IDR" : currencyCode;
        this.serviceFeeBps = serviceFeeBps;
    }

    public TripModel(
            String destination,
            String country,
            String jastiperName,
            String departureDate,
            String timeRemaining,
            int quotaCurrent,
            int quotaMax
    ) {
        this.destination = destination;
        this.country = country;
        this.departureDate = departureDate;
        this.quotaFilled = quotaCurrent;
        this.quotaTotal = quotaMax;
        this.status = "OPEN";
        this.currencyCode = "IDR";
        this.serviceFeeBps = 1000;
    }

    public long getId() {
        return id;
    }

    public long getJastiperId() {
        return jastiperId;
    }

    public String getDestination() {
        return destination;
    }

    public String getCountry() {
        return country;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDepartureDate() {
        return departureDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public String getJastipDeadline() {
        return jastipDeadline;
    }

    public int getQuotaTotal() {
        return quotaTotal;
    }

    public int getQuotaFilled() {
        return quotaFilled;
    }

    public String getStatus() {
        return status;
    }

    public String getCurrencyCode() { return currencyCode; }
    public int getServiceFeeBps() { return serviceFeeBps; }

    // Alias agar kompatibel dengan kode UI lama
    public int getQuotaCurrent() {
        return quotaFilled;
    }

    public int getQuotaMax() {
        return quotaTotal;
    }

    public void setId(long id) {
        this.id = id;
    }
}
