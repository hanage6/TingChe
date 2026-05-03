package org.example.carmanageapi.controller;

import org.example.carmanageapi.entity.Car;
import org.example.carmanageapi.entity.Dispatch;
import org.example.carmanageapi.entity.Maintenance;
import org.example.carmanageapi.entity.User;
import org.example.carmanageapi.repository.CarRepository;
import org.example.carmanageapi.repository.DispatchRepository;
import org.example.carmanageapi.repository.MaintenanceRepository;
import org.example.carmanageapi.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

// @RestController
// @RequestMapping("/data-init")
public class DataInitController {

    private final CarRepository carRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final DispatchRepository dispatchRepository;
    private final UserRepository userRepository;

    private final Random random = new Random();

    private final String[] BRANDS = {"奔驰", "宝马", "奥迪", "丰田", "本田", "大众", "别克", "福特", "日产", "马自达", "红旗", "比亚迪", "特斯拉", "蔚来", "小鹏"};
    private final String[] MODELS = {"E300L", "530Li", "A6L", "凯美瑞", "雅阁", "帕萨特", "君越", "蒙迪欧", "天籁", "阿特兹", "H9", "汉", "Model 3", "ES6", "P7"};
    private final String[] COLORS = {"黑色", "白色", "银色", "灰色", "蓝色", "红色", "香槟色"};
    private final String[] CAR_TYPES = {"轿车", "SUV", "MPV", "商务车", "越野车"};
    private final String[] FUEL_TYPES = {"汽油", "柴油", "混动", "纯电"};
    private final String[] TRANSMISSIONS = {"自动", "手动", "手自一体"};
    private final String[] INSURANCE_COMPANIES = {"平安保险", "人保财险", "太平洋保险", "中国人寿", "阳光保险"};
    private final String[] LOCATIONS = {"北京市", "上海市", "广州市", "深圳市", "杭州市", "南京市", "成都市", "武汉市", "西安市", "郑州市"};
    private final String[] PURPOSES = {"商务出差", "机场接送", "客户接待", "公司活动", "会议用车", "员工通勤", "考察调研", "贵宾接待", "物流运输", "紧急用车"};
    private final String[] DEPARTMENTS = {"总经办", "销售部", "市场部", "技术部", "财务部", "人力资源部", "行政部", "物流部", "客服部", "运营部"};
    private final String[] DRIVERS = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十", "郑十一", "王十二"};
    private final String[] PHONES = {"13800138001", "13800138002", "13800138003", "13800138004", "13800138005", "13800138006", "13800138007", "13800138008", "13800138009", "13800138010"};
    private final String[] MAINTENANCE_TYPES = {"常规保养", "机油更换", "轮胎更换", "刹车片更换", "空调保养", "发动机检修", "变速箱保养", "电池更换", "喷漆修复", "内饰清洁"};
    private final String[] SERVICE_PROVIDERS = {"4S店官方服务中心", "途虎养车", "天猫养车", "京东京车会", "附近汽修厂", "品牌专修店"};

    public DataInitController(CarRepository carRepository,
                              MaintenanceRepository maintenanceRepository,
                              DispatchRepository dispatchRepository,
                              UserRepository userRepository) {
        this.carRepository = carRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.dispatchRepository = dispatchRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/all")
    @Transactional
    public Map<String, Object> initAllData(@RequestParam(defaultValue = "40") int carCount,
                                           @RequestParam(defaultValue = "30") int maintenanceCount,
                                           @RequestParam(defaultValue = "100") int dispatchCount) {
        Map<String, Object> result = new HashMap<>();

        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            result.put("error", "请先创建用户账号");
            return result;
        }
        User defaultUser = users.get(0);

        List<Car> cars = generateCars(carCount, defaultUser);
        result.put("carsGenerated", cars.size());

        List<Maintenance> maintenances = generateMaintenances(maintenanceCount, cars, defaultUser);
        result.put("maintenancesGenerated", maintenances.size());

        List<Dispatch> dispatches = generateDispatches(dispatchCount, cars, defaultUser, users);
        result.put("dispatchesGenerated", dispatches.size());

        result.put("success", true);
        result.put("message", "数据初始化完成");
        return result;
    }

    private List<Car> generateCars(int count, User defaultUser) {
        List<Car> cars = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Car car = new Car();
            car.setCarNumber(generateCarNumber());
            car.setBrand(BRANDS[random.nextInt(BRANDS.length)]);
            car.setModel(MODELS[random.nextInt(MODELS.length)]);
            car.setColor(COLORS[random.nextInt(COLORS.length)]);
            car.setCarType(CAR_TYPES[random.nextInt(CAR_TYPES.length)]);
            car.setFuelType(FUEL_TYPES[random.nextInt(FUEL_TYPES.length)]);
            car.setTransmission(TRANSMISSIONS[random.nextInt(TRANSMISSIONS.length)]);
            car.setSeats(4 + random.nextInt(4));
            car.setVin(generateVIN());
            car.setEngineNumber(generateEngineNumber());
            car.setDisplacement((1.5 + random.nextDouble() * 2.5) + "L");

            LocalDate purchaseDate = generateRandomDate(2019, 2025);
            car.setPurchaseDate(purchaseDate);
            car.setRegistrationDate(purchaseDate.plusDays(random.nextInt(30)));

            car.setMileage(BigDecimal.valueOf(10000 + random.nextInt(150000)));
            car.setInsuranceCompany(INSURANCE_COMPANIES[random.nextInt(INSURANCE_COMPANIES.length)]);
            car.setInsurancePolicyNumber(generatePolicyNumber());
            car.setInsuranceExpiryDate(generateRandomDate(2025, 2027));
            car.setAnnualInspectionDate(generateRandomDate(2025, 2026));
            car.setStatus(random.nextInt(5) == 0 ? 0 : 1);
            car.setCurrentLocation(LOCATIONS[random.nextInt(LOCATIONS.length)]);
            car.setRemark("测试车辆数据 - " + (i + 1));
            car.setCreateUser(defaultUser);

            cars.add(carRepository.save(car));
        }
        return cars;
    }

    private List<Maintenance> generateMaintenances(int count, List<Car> cars, User defaultUser) {
        List<Maintenance> maintenances = new ArrayList<>();
        if (cars.isEmpty()) return maintenances;

        String[] maintenanceTypes = {"常规保养", "机油更换", "轮胎更换", "刹车保养", "大修"};

        for (int i = 0; i < count; i++) {
            Maintenance maintenance = new Maintenance();
            Car car = cars.get(random.nextInt(cars.size()));

            maintenance.setCarId(car.getCarId());
            String type = maintenanceTypes[random.nextInt(maintenanceTypes.length)];
            maintenance.setMaintenanceType(type);
            maintenance.setMaintenanceContent("对车辆进行" + type + "，包括各项检查和更换零部件。");

            LocalDateTime serviceDate = generateRandomDateTime(2024, 2026);
            maintenance.setMaintenanceDate(serviceDate.toLocalDate());
            maintenance.setMileage(BigDecimal.valueOf(5000 + random.nextInt(100000)));
            maintenance.setCost(BigDecimal.valueOf(300 + random.nextInt(4000)));
            maintenance.setRemark("保养记录 - " + (i + 1));

            maintenances.add(maintenanceRepository.save(maintenance));
        }
        return maintenances;
    }

    private List<Dispatch> generateDispatches(int count, List<Car> cars, User defaultUser, List<User> users) {
        List<Dispatch> dispatches = new ArrayList<>();
        if (cars.isEmpty()) return dispatches;

        for (int i = 0; i < count; i++) {
            Dispatch dispatch = new Dispatch();
            Car car = cars.get(random.nextInt(cars.size()));

            dispatch.setCar(car);
            dispatch.setApplicant(users.get(random.nextInt(users.size())));
            dispatch.setApplicantDepartment(DEPARTMENTS[random.nextInt(DEPARTMENTS.length)]);
            dispatch.setApplicantPhone(PHONES[random.nextInt(PHONES.length)]);
            dispatch.setUsePurpose(PURPOSES[random.nextInt(PURPOSES.length)]);

            String destination = LOCATIONS[random.nextInt(LOCATIONS.length)];
            dispatch.setDestination(destination + "市区");

            LocalDateTime departureTime = generateRandomDateTime(2024, 2026);
            dispatch.setDepartureTime(departureTime);
            dispatch.setReturnTime(departureTime.plusHours(2 + random.nextInt(24)));

            if (random.nextBoolean()) {
                dispatch.setActualReturnTime(dispatch.getReturnTime().plusMinutes(random.nextInt(120) - 30));
            }

            dispatch.setDepartureMileage(BigDecimal.valueOf(10000 + random.nextInt(100000)));
            if (dispatch.getActualReturnTime() != null) {
                dispatch.setReturnMileage(dispatch.getDepartureMileage().add(BigDecimal.valueOf(50 + random.nextInt(500))));
            }

            dispatch.setDriverName(DRIVERS[random.nextInt(DRIVERS.length)]);
            dispatch.setDriverPhone(PHONES[random.nextInt(PHONES.length)]);
            dispatch.setPassengerCount(1 + random.nextInt(6));

            int approvalStatus = random.nextInt(3);
            dispatch.setApprovalStatus(approvalStatus);
            if (approvalStatus == 1 || approvalStatus == 2) {
                dispatch.setApprovalUser(defaultUser);
                dispatch.setApprovalTime(departureTime.minusDays(1 + random.nextInt(3)));
            }
            if (approvalStatus == 2) {
                dispatch.setApprovalRemark("已批准");
            }

            if (approvalStatus == 1 && random.nextBoolean()) {
                dispatch.setDispatcher(defaultUser);
                dispatch.setDispatchTime(departureTime.minusHours(1 + random.nextInt(12)));
            }

            int status = random.nextInt(4);
            dispatch.setStatus(status);
            dispatch.setRemark("调度记录 - " + (i + 1));

            dispatches.add(dispatchRepository.save(dispatch));
        }
        return dispatches;
    }

    private String generateCarNumber() {
        String[] provinces = {"京", "沪", "粤", "苏", "浙", "鲁", "川", "豫", "鄂", "陕"};
        String province = provinces[random.nextInt(provinces.length)];
        char letter = (char) ('A' + random.nextInt(26));
        String numbers = String.format("%05d", random.nextInt(100000));
        return province + letter + numbers;
    }

    private String generateVIN() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 17; i++) {
            sb.append((char) ('A' + random.nextInt(26)));
        }
        return sb.toString();
    }

    private String generateEngineNumber() {
        return "ENG" + System.currentTimeMillis() % 100000 + random.nextInt(1000);
    }

    private String generatePolicyNumber() {
        return "POL" + System.currentTimeMillis() % 1000000000;
    }

    private LocalDate generateRandomDate(int startYear, int endYear) {
        int year = startYear + random.nextInt(endYear - startYear + 1);
        int month = 1 + random.nextInt(12);
        int day = 1 + random.nextInt(28);
        return LocalDate.of(year, month, day);
    }

    private LocalDateTime generateRandomDateTime(int startYear, int endYear) {
        LocalDate date = generateRandomDate(startYear, endYear);
        int hour = 6 + random.nextInt(16);
        int minute = random.nextInt(60);
        return LocalDateTime.of(date.getYear(), date.getMonth(), date.getDayOfMonth(), hour, minute);
    }
}
