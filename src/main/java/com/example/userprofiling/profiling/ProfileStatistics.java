package com.example.userprofiling.profiling;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

public class ProfileStatistics {
    private int totalOperations;
    private int readOperations;
    private int writeOperations;
    private int searchOperations;
    private double readWriteRatio;
    private Double mostExpensiveProductSearched;
    private Double averageProductPriceSearched;
    private String mostFrequentOperation;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime firstActivity;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime lastActivity;
    private long activeDays;

    public ProfileStatistics() {
    }

    // Getters and Setters
    public int getTotalOperations() {
        return totalOperations;
    }

    public void setTotalOperations(int totalOperations) {
        this.totalOperations = totalOperations;
    }

    public int getReadOperations() {
        return readOperations;
    }

    public void setReadOperations(int readOperations) {
        this.readOperations = readOperations;
    }

    public int getWriteOperations() {
        return writeOperations;
    }

    public void setWriteOperations(int writeOperations) {
        this.writeOperations = writeOperations;
    }

    public int getSearchOperations() {
        return searchOperations;
    }

    public void setSearchOperations(int searchOperations) {
        this.searchOperations = searchOperations;
    }

    public double getReadWriteRatio() {
        return readWriteRatio;
    }

    public void setReadWriteRatio(double readWriteRatio) {
        this.readWriteRatio = readWriteRatio;
    }

    public Double getMostExpensiveProductSearched() {
        return mostExpensiveProductSearched;
    }

    public void setMostExpensiveProductSearched(Double mostExpensiveProductSearched) {
        this.mostExpensiveProductSearched = mostExpensiveProductSearched;
    }

    public Double getAverageProductPriceSearched() {
        return averageProductPriceSearched;
    }

    public void setAverageProductPriceSearched(Double averageProductPriceSearched) {
        this.averageProductPriceSearched = averageProductPriceSearched;
    }

    public String getMostFrequentOperation() {
        return mostFrequentOperation;
    }

    public void setMostFrequentOperation(String mostFrequentOperation) {
        this.mostFrequentOperation = mostFrequentOperation;
    }

    public LocalDateTime getFirstActivity() {
        return firstActivity;
    }

    public void setFirstActivity(LocalDateTime firstActivity) {
        this.firstActivity = firstActivity;
    }

    public LocalDateTime getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(LocalDateTime lastActivity) {
        this.lastActivity = lastActivity;
    }

    public long getActiveDays() {
        return activeDays;
    }

    public void setActiveDays(long activeDays) {
        this.activeDays = activeDays;
    }
}

