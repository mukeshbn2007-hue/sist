package com.time.employeemanagement.dto;

/**
 * Per-department headcount and salary figures produced by a MongoDB aggregation.
 */
public class DepartmentStatsDTO {

    private String department;
    private long employeeCount;
    private double averageSalary;
    private double totalSalary;

    public DepartmentStatsDTO() {
    }

    public DepartmentStatsDTO(String department, long employeeCount, double averageSalary, double totalSalary) {
        this.department = department;
        this.employeeCount = employeeCount;
        this.averageSalary = averageSalary;
        this.totalSalary = totalSalary;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public long getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(long employeeCount) {
        this.employeeCount = employeeCount;
    }

    public double getAverageSalary() {
        return averageSalary;
    }

    public void setAverageSalary(double averageSalary) {
        this.averageSalary = averageSalary;
    }

    public double getTotalSalary() {
        return totalSalary;
    }

    public void setTotalSalary(double totalSalary) {
        this.totalSalary = totalSalary;
    }
}
