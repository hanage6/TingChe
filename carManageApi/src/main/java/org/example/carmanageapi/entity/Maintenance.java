package org.example.carmanageapi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "car_maintenance")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Maintenance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maintenance_id")
    private Long maintenanceId;

    @Column(name = "car_id")
    private Long carId;

    @Transient
    private Car car;

    @Column(name = "maintenance_type", length = 50)
    private String maintenanceType;

    @Column(name = "maintenance_content", columnDefinition = "TEXT")
    private String maintenanceContent;

    @Column(name = "maintenance_date")
    private LocalDate maintenanceDate;

    @Column(name = "mileage", precision = 10, scale = 2)
    private BigDecimal mileage;

    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(name = "cost_parts", precision = 10, scale = 2)
    private BigDecimal costParts;

    @Column(name = "cost_labor", precision = 10, scale = 2)
    private BigDecimal costLabor;

    @Column(name = "service_provider", length = 100)
    private String serviceProvider;

    @Column(name = "contact_person", length = 50)
    private String contactPerson;

    @Column(name = "contact_phone", length = 20)
    private String contactPhone;

    @Column(name = "next_maintenance_date")
    private LocalDate nextMaintenanceDate;

    @Column(name = "next_maintenance_mileage", precision = 10, scale = 2)
    private BigDecimal nextMaintenanceMileage;

    @Column(name = "status")
    private Integer status = 1;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    public Long getMaintenanceId() { return maintenanceId; }
    public void setMaintenanceId(Long maintenanceId) { this.maintenanceId = maintenanceId; }
    public Long getCarId() { return carId; }
    public void setCarId(Long carId) { this.carId = carId; }
    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }
    public String getMaintenanceType() { return maintenanceType; }
    public void setMaintenanceType(String maintenanceType) { this.maintenanceType = maintenanceType; }
    public String getMaintenanceContent() { return maintenanceContent; }
    public void setMaintenanceContent(String maintenanceContent) { this.maintenanceContent = maintenanceContent; }
    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDate maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public BigDecimal getMileage() { return mileage; }
    public void setMileage(BigDecimal mileage) { this.mileage = mileage; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public BigDecimal getCostParts() { return costParts; }
    public void setCostParts(BigDecimal costParts) { this.costParts = costParts; }
    public BigDecimal getCostLabor() { return costLabor; }
    public void setCostLabor(BigDecimal costLabor) { this.costLabor = costLabor; }
    public String getServiceProvider() { return serviceProvider; }
    public void setServiceProvider(String serviceProvider) { this.serviceProvider = serviceProvider; }
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public LocalDate getNextMaintenanceDate() { return nextMaintenanceDate; }
    public void setNextMaintenanceDate(LocalDate nextMaintenanceDate) { this.nextMaintenanceDate = nextMaintenanceDate; }
    public BigDecimal getNextMaintenanceMileage() { return nextMaintenanceMileage; }
    public void setNextMaintenanceMileage(BigDecimal nextMaintenanceMileage) { this.nextMaintenanceMileage = nextMaintenanceMileage; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
