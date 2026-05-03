package org.example.carmanageapi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 保养记录表
 */
@Entity
@Table(name = "sys_maintenance_apply")
public class MaintenanceApply extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "apply_id")
    private Long applyId;

    @Column(name = "apply_user_id", nullable = false)
    private Long applyUserId;

    @Column(name = "apply_username", length = 50)
    private String applyUsername;

    @Column(name = "car_id")
    private Long carId;

    @Column(name = "car_name", length = 100)
    private String carName;

    @Column(name = "maintenance_type", length = 50)
    private String maintenanceType;

    @Column(name = "maintenance_date")
    private LocalDateTime maintenanceDate;

    @Column(name = "mileage")
    private Integer mileage;

    @Column(name = "cost")
    private Double cost;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "garage", length = 100)
    private String garage;

    public Long getApplyId() { return applyId; }
    public void setApplyId(Long applyId) { this.applyId = applyId; }
    public Long getApplyUserId() { return applyUserId; }
    public void setApplyUserId(Long applyUserId) { this.applyUserId = applyUserId; }
    public String getApplyUsername() { return applyUsername; }
    public void setApplyUsername(String applyUsername) { this.applyUsername = applyUsername; }
    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }
    public String getCarName() { return carName; }
    public void setCarName(String carName) { this.carName = carName; }
    public String getMaintenanceType() { return maintenanceType; }
    public void setMaintenanceType(String maintenanceType) { this.maintenanceType = maintenanceType; }
    public LocalDateTime getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDateTime maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public Integer getMileage() { return mileage; }
    public void setMileage(Integer mileage) { this.mileage = mileage; }
    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGarage() { return garage; }
    public void setGarage(String garage) { this.garage = garage; }
}
