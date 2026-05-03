package org.example.carmanageapi.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "car_dispatch")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Dispatch extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dispatch_id")
    private Long dispatchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dispatch_car"))
    private Car car;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "applicant_user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_dispatch_applicant"))
    private User applicant;

    @Column(name = "applicant_department", length = 100)
    private String applicantDepartment;

    @Column(name = "applicant_phone", length = 20)
    private String applicantPhone;

    @Column(name = "use_purpose", nullable = false, length = 200)
    private String usePurpose;

    @Column(name = "destination", nullable = false, length = 200)
    private String destination;

    @Column(name = "departure_time", nullable = false)
    private LocalDateTime departureTime;

    @Column(name = "return_time")
    private LocalDateTime returnTime;

    @Column(name = "actual_return_time")
    private LocalDateTime actualReturnTime;

    @Column(name = "departure_mileage", precision = 10, scale = 2)
    private BigDecimal departureMileage;

    @Column(name = "return_mileage", precision = 10, scale = 2)
    private BigDecimal returnMileage;

    @Column(name = "driver_name", length = 50)
    private String driverName;

    @Column(name = "driver_phone", length = 20)
    private String driverPhone;

    @Column(name = "passenger_count")
    private Integer passengerCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approval_user_id", foreignKey = @ForeignKey(name = "fk_dispatch_approval"))
    private User approvalUser;

    @Column(name = "approval_status")
    private Integer approvalStatus = 0;

    @Column(name = "approval_time")
    private LocalDateTime approvalTime;

    @Column(name = "approval_remark", length = 200)
    private String approvalRemark;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dispatcher_user_id", foreignKey = @ForeignKey(name = "fk_dispatch_dispatcher"))
    private User dispatcher;

    @Column(name = "dispatch_time")
    private LocalDateTime dispatchTime;

    @Column(name = "status")
    private Integer status = 0;

    @Column(name = "remark", columnDefinition = "TEXT")
    private String remark;

    public Long getDispatchId() { return dispatchId; }
    public void setDispatchId(Long dispatchId) { this.dispatchId = dispatchId; }
    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }
    public User getApplicant() { return applicant; }
    public void setApplicant(User applicant) { this.applicant = applicant; }
    public String getApplicantDepartment() { return applicantDepartment; }
    public void setApplicantDepartment(String applicantDepartment) { this.applicantDepartment = applicantDepartment; }
    public String getApplicantPhone() { return applicantPhone; }
    public void setApplicantPhone(String applicantPhone) { this.applicantPhone = applicantPhone; }
    public String getUsePurpose() { return usePurpose; }
    public void setUsePurpose(String usePurpose) { this.usePurpose = usePurpose; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public LocalDateTime getReturnTime() { return returnTime; }
    public void setReturnTime(LocalDateTime returnTime) { this.returnTime = returnTime; }
    public LocalDateTime getActualReturnTime() { return actualReturnTime; }
    public void setActualReturnTime(LocalDateTime actualReturnTime) { this.actualReturnTime = actualReturnTime; }
    public BigDecimal getDepartureMileage() { return departureMileage; }
    public void setDepartureMileage(BigDecimal departureMileage) { this.departureMileage = departureMileage; }
    public BigDecimal getReturnMileage() { return returnMileage; }
    public void setReturnMileage(BigDecimal returnMileage) { this.returnMileage = returnMileage; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public Integer getPassengerCount() { return passengerCount; }
    public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
    public User getApprovalUser() { return approvalUser; }
    public void setApprovalUser(User approvalUser) { this.approvalUser = approvalUser; }
    public Integer getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(Integer approvalStatus) { this.approvalStatus = approvalStatus; }
    public LocalDateTime getApprovalTime() { return approvalTime; }
    public void setApprovalTime(LocalDateTime approvalTime) { this.approvalTime = approvalTime; }
    public String getApprovalRemark() { return approvalRemark; }
    public void setApprovalRemark(String approvalRemark) { this.approvalRemark = approvalRemark; }
    public User getDispatcher() { return dispatcher; }
    public void setDispatcher(User dispatcher) { this.dispatcher = dispatcher; }
    public LocalDateTime getDispatchTime() { return dispatchTime; }
    public void setDispatchTime(LocalDateTime dispatchTime) { this.dispatchTime = dispatchTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
