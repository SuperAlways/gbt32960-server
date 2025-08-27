package org.alwayssuper.protocol;

import io.github.yezhihao.protostar.ProtostarUtil;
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
    public static final LocalDateTime TEST_TIME = LocalDateTime.of(2025, 8, 26, 14, 30, 45);
    public static final LocalDateTime START_TIME = LocalDateTime.of(2025, 8, 26, 0, 0, 0);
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
        bean.setSubsysCodeLen(10);
        bean.setSubsysCodes("BATTERY001BATTERY002");

        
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
        bean.setRealTimeData(realTimeData);
        
        // 2025版本特有字段
        bean.setSignatureType((byte) 0x01);
        bean.setRValue(new byte[32]); // SM2 R值，32字节
        bean.setSValue(new byte[32]); // SM2 S值，32字节

        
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
        bean.setRealTimeData(realTimeData);
        
        // 2025版本特有字段
        bean.setSignatureType((byte) 0x01);
        // R值和S值使用lengthUnit=2，需要前置2字节长度，这里创建实际的签名数据
        byte[] rValueData = new byte[32]; // 实际的R值数据
        for (int i = 0; i < 32; i++) {
            rValueData[i] = (byte) (0x12); // 填充测试数据
        }
        byte[] sValueData = new byte[32]; // 实际的S值数据  
        for (int i = 0; i < 32; i++) {
            sValueData[i] = (byte) (0x34); // 填充测试数据
        }
        bean.setRValue(rValueData);
        bean.setSValue(sValueData);

        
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
        bean.setRealTimeData(realTimeData);
        
        // 2025版本特有字段
        bean.setSignatureType((byte) 0x01);
        bean.setRValue(new byte[32]);
        bean.setSValue(new byte[32]);
        
        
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
}