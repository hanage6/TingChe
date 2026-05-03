package org.example.carmanageapi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "car_info")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Car extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "car_id")
    private Long carId;

    @Column(name = "car_number", nullable = false, length = 20, unique = true)
    private String carNumber;

    @Column(name = "car_type", length = 50)
    private String carType;

    @Column(name = "brand", length = 50)
    private String brand;

    @Column(name = "model", length = 50)
    private String model;

    @Column(name = "color", length = 20)
    private String color;

    @Column(name = "vin", length = 50)
    private String vin;

    @Column(name = "engine_number", length = 50)
    private String engineNumber;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @Column(name = "mileage", precision = 10, scale = 2)
    private BigDecimal mileage;

    @Column(name = "last_maintenance_mileage", precision = 10, scale = 2)
    private BigDecimal lastMaintenanceMileage;

    @Column(name = "next_maintenance_mileage", precision = 10, scale = 2)
    private BigDecimal nextMaintenanceMileage;

    @Column(name = "maintenance_interval")
    private Integer maintenanceInterval = 5000;

    @Column(name = "fuel_type", length = 20)
    private String fuelType;

    @Column(name = "displacement", length = 20)
    private String displacement;

    @Column(name = "transmission", length = 20)
    private String transmission;

    @Column(name = "seats")
    private Integer seats;

    @Column(name = "insurance_company", length = 100)
    private String insuranceCompany;

    @Column(name = "insurance_policy_number", length = 50)
    private String insurancePolicyNumber;

    @Column(name = "insurance_expiry_date")
    private LocalDate insuranceExpiryDate;

    @Column(name = "annual_inspection_date")
    private LocalDate annualInspectionDate;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "current_location", length = 200)
    private String currentLocation;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "create_user_id", foreignKey = @ForeignKey(name = "fk_car_create_user"))
    private User createUser;

    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }
    public String getCarNumber() { return carNumber; }
    public void setCarNumber(String carNumber) { this.carNumber = carNumber; }
    public String getCarType() { return carType; }
    public void setCarType(String carType) { this.carType = carType; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public String getEngineNumber() { return engineNumber; }
    public void setEngineNumber(String engineNumber) { this.engineNumber = engineNumber; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
    public BigDecimal getMileage() { return mileage; }
    public void setMileage(BigDecimal mileage) { this.mileage = mileage; }
    public BigDecimal getLastMaintenanceMileage() { return lastMaintenanceMileage; }
    public void setLastMaintenanceMileage(BigDecimal lastMaintenanceMileage) { this.lastMaintenanceMileage = lastMaintenanceMileage; }
    public BigDecimal getNextMaintenanceMileage() { return nextMaintenanceMileage; }
    public void setNextMaintenanceMileage(BigDecimal nextMaintenanceMileage) { this.nextMaintenanceMileage = nextMaintenanceMileage; }
    public Integer getMaintenanceInterval() { return maintenanceInterval; }
    public void setMaintenanceInterval(Integer maintenanceInterval) { this.maintenanceInterval = maintenanceInterval; }
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public String getDisplacement() { return displacement; }
    public void setDisplacement(String displacement) { this.displacement = displacement; }
    public String getTransmission() { return transmission; }
    public void setTransmission(String transmission) { this.transmission = transmission; }
    public Integer getSeats() { return seats; }
    public void setSeats(Integer seats) { this.seats = seats; }
    public String getInsuranceCompany() { return insuranceCompany; }
    public void setInsuranceCompany(String insuranceCompany) { this.insuranceCompany = insuranceCompany; }
    public String getInsurancePolicyNumber() { return insurancePolicyNumber; }
    public void setInsurancePolicyNumber(String insurancePolicyNumber) { this.insurancePolicyNumber = insurancePolicyNumber; }
    public LocalDate getInsuranceExpiryDate() { return insuranceExpiryDate; }
    public void setInsuranceExpiryDate(LocalDate insuranceExpiryDate) { this.insuranceExpiryDate = insuranceExpiryDate; }
    public LocalDate getAnnualInspectionDate() { return annualInspectionDate; }
    public void setAnnualInspectionDate(LocalDate annualInspectionDate) { this.annualInspectionDate = annualInspectionDate; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public User getCreateUser() { return createUser; }
    public void setCreateUser(User createUser) { this.createUser = createUser; }
}
