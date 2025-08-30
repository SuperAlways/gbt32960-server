package org.alwayssuper.protocol;

import org.alwayssuper.protostar.ProtostarUtil;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.gbt32960.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * GBT32960协议单元测试数据工厂
 * 参考JT808Beans设计，为各种协议消息创建标准测试数据
 * @author alwaysSuper
 */
public class GBT32960Beans {

    public static final String DEVICE_ID = "LFPH2A1B0K1A12345";
    public static final String VIN = "LSGGH52U4DG000001";
    public static final LocalDateTime TEST_TIME = LocalDateTime.now();
    public static final LocalDateTime START_TIME = LocalDateTime.now();
    public static final LocalDateTime END_TIME = LocalDateTime.of(2025, 8, 26, 23, 59, 59);

    /** 2016版消息头 */
    public static <T extends GBTMessage> T H2016(T message) {
        message.setClientId(DEVICE_ID);
        message.setEncryptionType(0x01);
        message.setProtocolVersion(0);
        
        // 设置消息ID
        int messageId = message.reflectMessageId();
        if (messageId != 0) {
            message.setMessageId(messageId);
        }
        
        // 设置应答标识（0xFE表示命令包）
        message.setResponseType(0xFE);

        
        return message;
    }

    /** 2025版消息头 */
    public static <T extends GBTMessage> T H2025(T message) {
        message.setClientId(DEVICE_ID);
        message.setEncryptionType(0x01);
        message.setProtocolVersion(1);
        
        // 设置消息ID
        int messageId = message.reflectMessageId();
        if (messageId != 0) {
            message.setMessageId(messageId);
        }

        // 设置应答标识（0xFE表示命令包）
        message.setResponseType(0xFE);

        
        return message;
    }

    /**
     * G01 车辆登入消息 - 2016版本
     */
    public static G01 G01_2016() {
        G01 bean = new G01();
        bean.setCollectTime(TEST_TIME);
        bean.setLoginSeqNo(1);
        bean.setIccId("89860123456789012345");
        bean.setSubsysCount(2);
        bean.setSubsysCodeLen(0);

        
        return bean;
    }

    /**
     * G01 车辆登入消息 - 2025版本
     */
    public static G01 G01_2025() {
        G01 bean = new G01();
        bean.setCollectTime(TEST_TIME);
        bean.setLoginSeqNo(1);
        bean.setIccId("89860123456789012345");
        
        // 创建BMS电池包数量列表
        G01.BmsPackCountEntry bms1 = new G01.BmsPackCountEntry().setBatteryPackCount(2);
        G01.BmsPackCountEntry bms2 = new G01.BmsPackCountEntry().setBatteryPackCount(3);
        bean.setBmsPackCounts(Arrays.asList(bms1, bms2));
        
        // 创建电池包编码列表
        G01.BatteryPackEncoding pack1 = new G01.BatteryPackEncoding()
            .setBatteryPackCode("PACK00001234567890123456");
        G01.BatteryPackEncoding pack2 = new G01.BatteryPackEncoding()
            .setBatteryPackCode("PACK00002345678901234567");
        G01.BatteryPackEncoding pack3 = new G01.BatteryPackEncoding()
            .setBatteryPackCode("PACK00003456789012345678");
        G01.BatteryPackEncoding pack4 = new G01.BatteryPackEncoding()
            .setBatteryPackCode("PACK00004567890123456789");
        G01.BatteryPackEncoding pack5 = new G01.BatteryPackEncoding()
            .setBatteryPackCode("PACK00005678901234567890");
        bean.setBatteryPackEncodings(Arrays.asList(pack1, pack2, pack3, pack4, pack5));
        

        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本
     */
    public static G02 G02_2016() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        // 创建简单的实时数据
        Map<Integer, Object> realTimeData = new HashMap<>();
        // 这里需要根据实际的转换器实现来填充数据
        // 由于转换器比较复杂，这里先创建一个基本的结构
        bean.setRealTimeData(realTimeData);

        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2025版本
     */
    public static G02 G02_2025() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        // 创建简单的实时数据
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加签名数据 (2025版本特有)
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)  // SM2算法
                .setRValue(new byte[32])         // SM2 R值，32字节
                .setSValue(new byte[32]);        // SM2 S值，32字节
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);

        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本 (带Vehicle数据)
     */
    public static G02 G02_2016_WithVehicle() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        // 创建包含Vehicle数据的实时数据
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加整车数据 (信息类型0x01)
        org.alwayssuper.protocol.commons.transform.realtimev2016.Vehicle vehicle = new org.alwayssuper.protocol.commons.transform.realtimev2016.Vehicle()
            .setVehicleStatus(0x01)        // 启动状态
            .setChargingStatus(0x03)       // 未充电
            .setOperationMode(0x01)        // 纯电模式
            .setSpeed(650)                 // 65.0 km/h
            .setOdometer(1234567)          // 123456.7 km
            .setTotalVoltage(4800)         // 480.0 V
            .setTotalCurrent(1150)         // 15.0 A (偏移1000A)
            .setSoc(85)                    // 85%
            .setDcDcStatus(0x01)           // 工作状态
            .setGearPosition(0x83)         // 前进挡位3 (bit7=1前进挡, bit0-3=3挡)
            .setInsulationResistance(5000) // 5000 kΩ
            .setReserved(10);               // 预留字段
            
        realTimeData.put(0x01, vehicle);
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本 (带DriveMotor数据)
     */
    public static G02 G02_2016_WithDriveMotor() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加驱动电机数据 (信息类型0x02)
        org.alwayssuper.protocol.commons.transform.realtimev2016.DriveMotor driveMotor = new org.alwayssuper.protocol.commons.transform.realtimev2016.DriveMotor();
        
        // 创建电机信息列表
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2016.DriveMotor.MotorInfo> motorInfoList = Arrays.asList(
            new org.alwayssuper.protocol.commons.transform.realtimev2016.DriveMotor.MotorInfo()
                .setMotorNumber(1)
                .setMotorStatus(0x01)         // 耗电
                .setControllerTemperature(75) // 35℃ (偏移40℃)
                .setMotorSpeed(22000)         // 2000 r/min (偏移20000)
                .setMotorTorque(21500)        // 150 N·m (偏移20000, 精度0.1)
                .setMotorTemperature(85)      // 45℃ (偏移40℃)
                .setInputVoltage(4800)        // 480.0 V (精度0.1V)
                .setDcBusCurrent(1150),       // 15.0 A (偏移1000A, 精度0.1A)
            new org.alwayssuper.protocol.commons.transform.realtimev2016.DriveMotor.MotorInfo()
                .setMotorNumber(2)
                .setMotorStatus(0x02)         // 发电
                .setControllerTemperature(68) // 28℃ (偏移40℃)
                .setMotorSpeed(25000)         // 5000 r/min (偏移20000)
                .setMotorTorque(19800)        // -22 N·m (偏移20000, 精度0.1)
                .setMotorTemperature(72)      // 32℃ (偏移40℃)
                .setInputVoltage(4750)        // 475.0 V (精度0.1V)
                .setDcBusCurrent(980)         // -2.0 A (偏移1000A, 精度0.1A)
        );
        
        driveMotor.setMotorInfoList(motorInfoList);
        realTimeData.put(0x02, driveMotor);
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本 (带VehiclePosition数据)
     */
    public static G02 G02_2016_WithVehiclePosition() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加车辆位置数据 (信息类型0x05)
        org.alwayssuper.protocol.commons.transform.realtimev2016.VehiclePosition vehiclePosition = new org.alwayssuper.protocol.commons.transform.realtimev2016.VehiclePosition()
            .setPositioningStatus(0x03)   // GPS+北斗双定位 (bit0+bit1)
            .setLongitude(116398700)      // 116.3987°经度 (精度0.000001°, 偏移126°)
            .setLatitude(39914800);       // 39.9148°纬度 (精度0.000001°, 偏移90°)
            
        realTimeData.put(0x05, vehiclePosition);
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本 (带ExtremeData数据)
     */
    public static G02 G02_2016_WithExtremeData() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加极值数据 (信息类型0x06)
        org.alwayssuper.protocol.commons.transform.realtimev2016.ExtremeData extremeData = new org.alwayssuper.protocol.commons.transform.realtimev2016.ExtremeData()
            .setMaxVoltageBatterySubsystemNo(1)     // 最高电压电池子系统号
            .setMaxVoltageBatteryCellNo(25)         // 最高电压电池单体代号
            .setMaxBatteryCellVoltage(4100)         // 4.1V电池单体电压最高值 (精度0.001V)
            .setMinVoltageBatterySubsystemNo(2)     // 最低电压电池子系统号
            .setMinVoltageBatteryCellNo(18)         // 最低电压电池单体代号
            .setMinBatteryCellVoltage(3950)         // 3.95V电池单体电压最低值 (精度0.001V)
            .setMaxTempSubsystemNo(1)               // 最高温度子系统号
            .setMaxTempProbeNo(12)                  // 最高温度探针序号
            .setMaxTemperature(85)                  // 45℃最高温度值 (偏移40℃)
            .setMinTempSubsystemNo(2)               // 最低温度子系统号
            .setMinTempProbeNo(5)                   // 最低温度探针序号
            .setMinTemperature(55);                 // 15℃最低温度值 (偏移40℃)
            
        realTimeData.put(0x06, extremeData);
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2016版本 (多种消息体组合)
     */
    public static G02 G02_2016_WithMultipleDataTypes() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加整车数据 (信息类型0x01)
        org.alwayssuper.protocol.commons.transform.realtimev2016.Vehicle vehicle = new org.alwayssuper.protocol.commons.transform.realtimev2016.Vehicle()
            .setVehicleStatus(0x01)        // 启动状态
            .setChargingStatus(0x03)       // 未充电
            .setOperationMode(0x01)        // 纯电模式
            .setSpeed(800)                 // 80.0 km/h
            .setOdometer(987654)           // 98765.4 km
            .setTotalVoltage(3900)         // 390.0 V
            .setTotalCurrent(1200)         // 20.0 A (偏移1000A)
            .setSoc(92)                    // 92%
            .setDcDcStatus(0x01)           // 工作状态
            .setGearPosition(0x85)         // 前进挡位5
            .setInsulationResistance(8500) // 8500 kΩ
            .setReserved(0);               // 预留字段
        realTimeData.put(0x01, vehicle);
        
        // 添加车辆位置数据 (信息类型0x05)
        org.alwayssuper.protocol.commons.transform.realtimev2016.VehiclePosition vehiclePosition = new org.alwayssuper.protocol.commons.transform.realtimev2016.VehiclePosition()
            .setPositioningStatus(0x01)   // GPS定位
            .setLongitude(121473700)      // 121.4737°经度 (上海)
            .setLatitude(31230400);       // 31.2304°纬度 (上海)
        realTimeData.put(0x05, vehiclePosition);
        
        // 添加极值数据 (信息类型0x06)
        org.alwayssuper.protocol.commons.transform.realtimev2016.ExtremeData extremeData = new org.alwayssuper.protocol.commons.transform.realtimev2016.ExtremeData()
            .setMaxVoltageBatterySubsystemNo(1)
            .setMaxVoltageBatteryCellNo(88)
            .setMaxBatteryCellVoltage(4050)         // 4.05V
            .setMinVoltageBatterySubsystemNo(3)
            .setMinVoltageBatteryCellNo(22)
            .setMinBatteryCellVoltage(3980)         // 3.98V
            .setMaxTempSubsystemNo(2)
            .setMaxTempProbeNo(7)
            .setMaxTemperature(78)                  // 38℃
            .setMinTempSubsystemNo(1)
            .setMinTempProbeNo(15)
            .setMinTemperature(62);                 // 22℃
        realTimeData.put(0x06, extremeData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 实时信息上报消息 - 2025版本 (带Vehicle数据)
     */
    public static G02 G02_2025_WithVehicle() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        // 创建包含Vehicle数据的实时数据
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加整车数据 (信息类型0x01)
        org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle vehicle = new org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle()
            .setVehicleStatus(0x01)        // 启动状态
            .setChargingStatus(0x03)       // 未充电
            .setOperationMode(0x01)        // 纯电模式
            .setSpeed(650)                 // 65.0 km/h
            .setOdometer(1234567)          // 123456.7 km
            .setTotalVoltage(4800)         // 480.0 V
            .setTotalCurrent(3150)         // 15.0 A (2025版偏移3000A)
            .setSoc(85)                    // 85%
            .setDcDcStatus(0x01)           // 工作状态
            .setGearPosition(0x03)         // 3挡
            .setInsulationResistance(5000); // 5000 kΩ
            
        realTimeData.put(0x01, vehicle);
        
        // 添加签名数据 (2025版本特有)
        byte[] rValueData = new byte[32]; // 实际的R值数据
        for (int i = 0; i < 32; i++) {
            rValueData[i] = (byte) (0x12); // 填充测试数据
        }
        byte[] sValueData = new byte[32]; // 实际的S值数据  
        for (int i = 0; i < 32; i++) {
            sValueData[i] = (byte) (0x34); // 填充测试数据
        }
        
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)  // SM2算法
                .setRValue(rValueData)           // SM2 R值
                .setSValue(sValueData);          // SM2 S值
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);

        
        return bean;
    }

    /**
     * G03 补发信息上报消息 - 2016版本
     */
    public static G03 G03_2016() {
        G03 bean = new G03();
        bean.setCollectTime(TEST_TIME);
        
        // 创建简单的实时数据，与G02结构相同
        Map<Integer, Object> realTimeData = new HashMap<>();
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G03 补发信息上报消息 - 2025版本
     */
    public static G03 G03_2025() {
        G03 bean = new G03();
        bean.setCollectTime(TEST_TIME);
        
        // 创建简单的实时数据，与G02结构相同
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 添加签名数据 (2025版本特有)
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)  // SM2算法
                .setRValue(new byte[32])         // SM2 R值，32字节
                .setSValue(new byte[32]);        // SM2 S值，32字节
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        
        return bean;
    }

    /**
     * G04 车辆登出消息
     */
    public static G04 G04() {
        G04 bean = new G04();
        bean.setLogoutTime(TEST_TIME);
        bean.setLogoutSeqNo(100);
        
        
        return bean;
    }

    /**
     * G05 平台登入消息
     */
    public static G05 G05() {
        G05 bean = new G05();
        bean.setLoginTime(TEST_TIME);
        bean.setLoginSeqNo(1);
        bean.setPlatformUsername("platform_user");
        bean.setPlatformPassword("platform_pass");
        bean.setEncryptionRule(0x01);
        
        
        return bean;
    }

    /**
     * G06 平台登出消息
     */
    public static G06 G06() {
        G06 bean = new G06();
        bean.setLogoutTime(TEST_TIME);
        bean.setLogoutSeqNo(200);
        
        
        return bean;
    }

    /**
     * G0B 数据单元加密密钥交换消息 - RSA算法
     */
    public static G0B G0B_RSA() {
        G0B bean = new G0B();
        bean.setKeyType(G0B.KEY_TYPE_RSA);
//        bean.setKeyLength(256);
        bean.setEncryptionKey(new byte[256]); // RSA密钥数据
        bean.setEnableTime(START_TIME);
        bean.setExpireTime(END_TIME);
        
        
        return bean;
    }

    /**
     * G0B 数据单元加密密钥交换消息 - SM2算法
     */
    public static G0B G0B_SM2() {
        G0B bean = new G0B();
        bean.setKeyType(G0B.KEY_TYPE_SM2);
//        bean.setKeyLength(64);
        bean.setEncryptionKey(new byte[64]); // SM2密钥数据
        bean.setEnableTime(START_TIME);
        bean.setExpireTime(END_TIME);
        
        
        return bean;
    }

    /**
     * 通用应答消息
     */
    public static CommonResponse CommonResponse() {
        CommonResponse bean = new CommonResponse();
        bean.setSendTime(TEST_TIME);
        
        
        return bean;
    }

    // ==================== 详尽的实时信息上报测试案例 ====================

    /**
     * G02 完整的2025版实时信息上报 - 包含所有信息体类型
     */
    public static G02 G02_2025_Complete() {
        G02 bean = new G02();
        bean.setCollectTime(LocalDateTime.of(2025, 8, 30, 15, 30, 45));
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 1. 整车数据 (0x01) - 必选
        org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle vehicle = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle()
                .setVehicleStatus(0x01)           // 启动状态
                .setChargingStatus(0x02)          // 行驶充电
                .setOperationMode(0x02)           // 混动模式
                .setSpeed(1200)                   // 120.0 km/h
                .setOdometer(999999)              // 99999.9 km
                .setTotalVoltage(8000)            // 800.0 V
                .setTotalCurrent(3500)            // 50.0 A (2025版偏移3000A)
                .setSoc(95)                       // 95%
                .setDcDcStatus(0x01)              // 工作状态
                .setGearPosition(0x05)            // 5挡
                .setInsulationResistance(60000);  // 60000 kΩ (最大值)
        realTimeData.put(0x01, vehicle);
        
        // 2. 驱动电机数据 (0x02) - 运行时必选
        org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData motorData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData();
        
        // 创建3个电机的详细数据
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData.DriveMotorInfo> motorInfoList = Arrays.asList(
            new org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData.DriveMotorInfo()
                .setDriveMotorSequence(1)
                .setDriveMotorStatus(0x01)        // 耗电
                .setControllerTemperature(120)    // 80℃ (偏移40℃)
                .setDriveMotorSpeed(37000)        // 5000 r/min (偏移32000)
                .setDriveMotorTorque(22000)       // 200 N·m (偏移20000)
                .setDriveMotorTemperature(100),   // 60℃ (偏移40℃)
            new org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData.DriveMotorInfo()
                .setDriveMotorSequence(2)
                .setDriveMotorStatus(0x02)        // 发电
                .setControllerTemperature(90)     // 50℃ (偏移40℃)
                .setDriveMotorSpeed(30000)        // -2000 r/min (偏移32000)
                .setDriveMotorTorque(19500)       // -50 N·m (偏移20000)
                .setDriveMotorTemperature(80),    // 40℃ (偏移40℃)
            new org.alwayssuper.protocol.commons.transform.realtimev2025.DriveMotorData.DriveMotorInfo()
                .setDriveMotorSequence(3)
                .setDriveMotorStatus(0x04)        // 准备
                .setControllerTemperature(70)     // 30℃ (偏移40℃)
                .setDriveMotorSpeed(32000)        // 0 r/min (偏移32000)
                .setDriveMotorTorque(20000)       // 0 N·m (偏移20000)
                .setDriveMotorTemperature(65)     // 25℃ (偏移40℃)
        );
        motorData.setDriveMotorList(motorInfoList);
        realTimeData.put(0x02, motorData);
        
        // 3. 车辆位置数据 (0x05) - 可选
        org.alwayssuper.protocol.commons.transform.realtimev2025.VehicleLocationData locationData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.VehicleLocationData()
                .setPositionStatus(0x00)          // 有效定位
                .setCoordinateSystem(0x01)        // WGS84坐标系
                .setLongitude(116380000)          // 116.380000° (北京)
                .setLatitude(39900000);           // 39.900000°
        realTimeData.put(0x05, locationData);
        
        // 4. 报警数据 (0x06) - 有报警时必选
        org.alwayssuper.protocol.commons.transform.realtimev2025.AlarmData alarmData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.AlarmData()
                .setMaxAlarmLevel(2)              // 2级报警
                .setGeneralAlarmFlags(0x12345678) // 通用报警标志
                .setBatteryFaultCodes(Arrays.asList(0x12345678, 0x87654321))
                .setMotorFaultCodes(Arrays.asList(0xABCDEF00))
                .setEngineFaultCodes(Arrays.asList(0x11223344, 0x55667788, 0x99AABBCC))
                .setOtherFaultCodes(Arrays.asList(0xDEADBEEF));
        realTimeData.put(0x06, alarmData);
        
        // 5. 签名数据 (0xFF) - 2025版本必选
        byte[] rValueData = new byte[32]; // SM2 R值
        byte[] sValueData = new byte[32]; // SM2 S值
        for (int i = 0; i < 32; i++) {
            rValueData[i] = (byte) (0xA0 + (i % 16));
            sValueData[i] = (byte) (0xB0 + (i % 16));
        }
        
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)    // SM2算法
                .setRValue(rValueData)             // SM2 R值
                .setSValue(sValueData);            // SM2 S值
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 最小2025版实时信息上报 - 仅必需信息体
     */
    public static G02 G02_2025_Minimal() {
        G02 bean = new G02();
        bean.setCollectTime(LocalDateTime.of(2025, 1, 1, 0, 0, 0));
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 最小必需：整车数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle vehicle = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle()
                .setVehicleStatus(0x02)           // 熄火状态
                .setChargingStatus(0x03)          // 未充电
                .setOperationMode(0x01)           // 纯电模式
                .setSpeed(0)                      // 0 km/h
                .setOdometer(0)                   // 0 km
                .setTotalVoltage(0)               // 0 V
                .setTotalCurrent(3000)            // 0 A (偏移3000A)
                .setSoc(0)                        // 0%
                .setDcDcStatus(0x02)              // 断开状态
                .setGearPosition(0x00)            // 空挡
                .setInsulationResistance(0);      // 0 kΩ
        realTimeData.put(0x01, vehicle);
        
        // 签名数据 (2025版本必选)
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x03)    // ECC算法 (最小签名长度)
                .setRValue(new byte[20])           // ECC-P160最小长度
                .setSValue(new byte[20]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 最大2025版实时信息上报 - 边界值测试
     */
    public static G02 G02_2025_Maximum() {
        G02 bean = new G02();
        bean.setCollectTime(LocalDateTime.of(2025, 12, 31, 23, 59, 59));
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 整车数据 - 最大值
        org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle vehicle = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle()
                .setVehicleStatus(0x01)           // 启动状态
                .setChargingStatus(0x01)          // 停车充电
                .setOperationMode(0x03)           // 燃油模式
                .setSpeed(2200)                   // 220.0 km/h (最大值)
                .setOdometer(9999999)             // 999999.9 km (最大值)
                .setTotalVoltage(10000)           // 1000.0 V (最大值)
                .setTotalCurrent(4000)            // 100.0 A (最大值，偏移3000A)
                .setSoc(100)                      // 100%
                .setDcDcStatus(0x01)              // 工作状态
                .setGearPosition(0x0F)            // 停车P挡
                .setInsulationResistance(60000);  // 60000 kΩ (最大值)
        realTimeData.put(0x01, vehicle);
        
        // 报警数据 - 最高级别
        org.alwayssuper.protocol.commons.transform.realtimev2025.AlarmData alarmData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.AlarmData()
                .setMaxAlarmLevel(3)              // 3级报警 (最高级)
                .setGeneralAlarmFlags(0xFFFFFFFF); // 所有报警标志
        
        // 创建最大数量的故障代码 (每类10个作为示例)
        java.util.List<Integer> maxFaultCodes = Arrays.asList(
            0x12345000, 0x12345001, 0x12345002, 0x12345003, 0x12345004,
            0x12345005, 0x12345006, 0x12345007, 0x12345008, 0x12345009
        );
        alarmData.setBatteryFaultCodes(maxFaultCodes);
        alarmData.setMotorFaultCodes(maxFaultCodes);
        alarmData.setEngineFaultCodes(maxFaultCodes);
        alarmData.setOtherFaultCodes(maxFaultCodes);
        realTimeData.put(0x06, alarmData);
        
        // 签名数据 - 最大长度 (RSA-2048)
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x02)    // RSA算法 (最大签名长度)
                .setRValue(new byte[256])          // RSA-2048最大长度
                .setSValue(new byte[256]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 异常值测试 - 包含异常和无效值
     */
    public static G02 G02_2025_WithExceptionalValues() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 整车数据 - 包含异常值
        org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle vehicle = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle()
                .setVehicleStatus(0xFE)           // 异常
                .setChargingStatus(0xFF)          // 无效
                .setOperationMode(0xFE)           // 异常
                .setSpeed(0xFFFE)                 // 异常
                .setOdometer(0xFFFFFFFF)          // 无效
                .setTotalVoltage(0xFFFE)          // 异常
                .setTotalCurrent(0xFFFE)          // 异常
                .setSoc(0xFF)                     // 无效
                .setDcDcStatus(0xFE)              // 异常
                .setGearPosition(0xFE)            // 异常
                .setInsulationResistance(0xFFFE); // 异常
        realTimeData.put(0x01, vehicle);
        
        // 签名数据 - 正常
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)    // SM2算法
                .setRValue(new byte[32])           // SM2标准长度
                .setSValue(new byte[32]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 2025版电池包电压数据测试
     */
    public static G02 G02_2025_WithBatteryVoltage() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 动力蓄电池最小并联单元电压数据 (0x07) - 2025新增
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData voltageData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData();
        
        // 创建2个电池包的电压数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.BatteryPackVoltageInfo pack1 = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.BatteryPackVoltageInfo();
        pack1.setBatteryPackId(1);
        pack1.setBatteryPackVoltage(40000); // 4000.0V
        pack1.setBatteryPackCurrent(3200);  // 20.0A
        
        // 创建100个并联单元电压数据
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.ParallelUnitVoltage> voltages1 = new java.util.ArrayList<>();
        for (int i = 0; i < 100; i++) {
            voltages1.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.ParallelUnitVoltage()
                .setParallelUnitVoltage(4000 + (i % 100))); // 4.000-4.099V
        }
        pack1.setParallelUnitVoltages(voltages1);
        
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.BatteryPackVoltageInfo pack2 = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.BatteryPackVoltageInfo();
        pack2.setBatteryPackId(2);
        pack2.setBatteryPackVoltage(38400); // 3840.0V
        pack2.setBatteryPackCurrent(2800);  // -20.0A
        
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.ParallelUnitVoltage> voltages2 = new java.util.ArrayList<>();
        for (int i = 0; i < 96; i++) {
            voltages2.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryPackVoltageData.ParallelUnitVoltage()
                .setParallelUnitVoltage(3950 + (i % 50))); // 3.950-3.999V
        }
        pack2.setParallelUnitVoltages(voltages2);
        
        voltageData.setBatteryPackVoltageInfos(Arrays.asList(pack1, pack2));
        realTimeData.put(0x07, voltageData);
        
        // 签名数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)
                .setRValue(new byte[32])
                .setSValue(new byte[32]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 2025版电池温度数据测试
     */
    public static G02 G02_2025_WithBatteryTemperature() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 动力蓄电池温度数据 (0x08) - 2025新增
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData tempData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData();
        
        // 创建2个电池包的温度数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryPackTempInfo pack1 = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryPackTempInfo();
        pack1.setBatteryPackNumber(1);
        
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryTemperatureValue> temps1 = new java.util.ArrayList<>();
        for (int i = 0; i < 20; i++) {
            temps1.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryTemperatureValue()
                .setTemperatureValue(65 + i)); // 25-44℃ (偏移40℃)
        }
        pack1.setTemperatureValues(temps1);
        
        org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryPackTempInfo pack2 = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryPackTempInfo();
        pack2.setBatteryPackNumber(2);
        
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryTemperatureValue> temps2 = new java.util.ArrayList<>();
        for (int i = 0; i < 18; i++) {
            temps2.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.BatteryTemperatureData.BatteryTemperatureValue()
                .setTemperatureValue(70 + i)); // 30-47℃ (偏移40℃)
        }
        pack2.setTemperatureValues(temps2);
        
        tempData.setBatteryPackTempInfoList(Arrays.asList(pack1, pack2));
        realTimeData.put(0x08, tempData);
        
        // 签名数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)
                .setRValue(new byte[32])
                .setSValue(new byte[32]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * G02 2025版超级电容器数据测试
     */
    public static G02 G02_2025_WithSupercapacitor() {
        G02 bean = new G02();
        bean.setCollectTime(TEST_TIME);
        
        Map<Integer, Object> realTimeData = new HashMap<>();
        
        // 超级电容器数据 (0x31) - 2025新增
        org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData supercapData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData();
        supercapData.setSupercapacitorManagementSystemNo(1);
        supercapData.setTotalVoltage(27000); // 2700.0 V
        supercapData.setTotalCurrent(3500);  // 50.0 A (偏移3000A)
        
        // 创建108个超级电容器单体电压数据
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData.SupercapacitorCellVoltage> cellVoltages = new java.util.ArrayList<>();
        for (int i = 0; i < 108; i++) {
            cellVoltages.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData.SupercapacitorCellVoltage()
                .setCellVoltage(2500 + (i % 100))); // 2.500-2.599V
        }
        supercapData.setSupercapacitorCellVoltages(cellVoltages);
        
        // 创建20个温度探针数据
        java.util.List<org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData.TemperatureValue> temperatures = new java.util.ArrayList<>();
        for (int i = 0; i < 20; i++) {
            temperatures.add(new org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorData.TemperatureValue()
                .setTemperatureValue(65 + (i % 20))); // 25-44℃ (偏移40℃)
        }
        supercapData.setTemperatureValues(temperatures);
        realTimeData.put(0x31, supercapData);
        
        // 超级电容器极值数据 (0x32) - 2025新增
        org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorExtremeData extremeData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SupercapacitorExtremeData()
                .setMaxVoltageSystemNo(1)          // 最高电压管理系统号
                .setMaxVoltageCellNo(25)           // 最高电压单体代号
                .setMaxVoltageValue(2650)          // 2.650 V
                .setMinVoltageSystemNo(2)          // 最低电压管理系统号
                .setMinVoltageCellNo(88)           // 最低电压单体代号
                .setMinVoltageValue(2420)          // 2.420 V
                .setMaxTemperatureSystemNo(1)      // 最高温度管理系统号
                .setMaxTemperatureProbeNo(12)      // 最高温度探针代号
                .setMaxTemperatureValue(85)        // 45℃ (偏移40℃)
                .setMinTemperatureSystemNo(2)      // 最低温度管理系统号
                .setMinTemperatureProbeNo(5)       // 最低温度探针代号
                .setMinTemperatureValue(65);       // 25℃ (偏移40℃)
        realTimeData.put(0x32, extremeData);
        
        // 签名数据
        org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData signatureData = 
            new org.alwayssuper.protocol.commons.transform.realtimev2025.SignatureData()
                .setSignatureType((byte) 0x01)
                .setRValue(new byte[32])
                .setSValue(new byte[32]);
        realTimeData.put(0xFF, signatureData);
        
        bean.setRealTimeData(realTimeData);
        
        return bean;
    }

    /**
     * 获取测试用例描述
     */
    public static void printTestCaseDescriptions() {
        System.out.println("=== GBT32960 实时信息上报测试用例说明 ===");
        System.out.println("G02_2025_Complete()      - 完整2025版，包含所有信息体类型");
        System.out.println("G02_2025_Minimal()       - 最小2025版，仅必需信息体");
        System.out.println("G02_2025_Maximum()       - 最大2025版，边界值测试");
        System.out.println("G02_2025_WithExceptionalValues() - 异常值测试");
        System.out.println("G02_2025_WithBatteryVoltage()    - 电池包电压数据测试");
        System.out.println("G02_2025_WithBatteryTemperature() - 电池温度数据测试");
        System.out.println("G02_2025_WithSupercapacitor()     - 超级电容器数据测试");
        System.out.println();
        System.out.println("使用方法：");
        System.out.println("G02 testCase = GBT32960Beans.H2025(GBT32960Beans.G02_2025_Complete());");
        System.out.println("System.out.println(\"测试数据: \" + testCase.getRealTimeData().size() + \" 个信息体\");");
    }
}