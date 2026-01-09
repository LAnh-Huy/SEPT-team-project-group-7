package com.rentmate.dto.admin;

/**
 * DTO for monthly user growth analytics.
 */
public class MonthlyUserGrowthDto {

    private int year;
    private int month;
    private String monthName;
    private long newUsers;
    private long newTenants;
    private long newLandlords;
    private long newPropertyManagers;
    private long totalUsersAtEndOfMonth;

    public MonthlyUserGrowthDto() {
    }

    public MonthlyUserGrowthDto(int year, int month, String monthName) {
        this.year = year;
        this.month = month;
        this.monthName = monthName;
    }

    // Getters and setters
    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public long getNewUsers() {
        return newUsers;
    }

    public void setNewUsers(long newUsers) {
        this.newUsers = newUsers;
    }

    public long getNewTenants() {
        return newTenants;
    }

    public void setNewTenants(long newTenants) {
        this.newTenants = newTenants;
    }

    public long getNewLandlords() {
        return newLandlords;
    }

    public void setNewLandlords(long newLandlords) {
        this.newLandlords = newLandlords;
    }

    public long getNewPropertyManagers() {
        return newPropertyManagers;
    }

    public void setNewPropertyManagers(long newPropertyManagers) {
        this.newPropertyManagers = newPropertyManagers;
    }

    public long getTotalUsersAtEndOfMonth() {
        return totalUsersAtEndOfMonth;
    }

    public void setTotalUsersAtEndOfMonth(long totalUsersAtEndOfMonth) {
        this.totalUsersAtEndOfMonth = totalUsersAtEndOfMonth;
    }
}
