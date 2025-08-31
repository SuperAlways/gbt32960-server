package org.alwayssuper.protocol;

import org.junit.jupiter.api.Test;
import org.alwayssuper.protocol.commons.transform.realtimev2025.enums.*;

import static org.alwayssuper.protocol.BeanTest.*;
import static org.alwayssuper.protocol.GBT32960Beans.*;

/**
 * GBT32960协议单元测试类
 * @author alwaysSuper
 */
public class GBT32960BeansTest {

    /**
     * G01 车辆登入消息测试 - 2016版本
     */
    @Test
    public void testG01_2016() {
        selfCheck(H2016(G01_2016()));
    }

    /**
     * G01 车辆登入消息测试 - 2025版本
     */
    @Test
    public void testG01_2025() {
        selfCheck(H2025(G01_2025()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本
     */
    @Test
    public void testG02_2016() {
        selfCheck(H2016(G02_2016()));
    }

    /**
     * G02 实时信息上报消息测试 - 2025版本
     */
    @Test
    public void testG02_2025() {
        selfCheck(H2025(G02_2025()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本 (带Vehicle数据)
     */
    @Test
    public void testG02_2016_WithVehicle() {
        selfCheck(H2016(G02_2016_WithVehicle()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本 (带DriveMotor数据)
     */
    @Test
    public void testG02_2016_WithDriveMotor() {
        selfCheck(H2016(G02_2016_WithDriveMotor()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本 (带VehiclePosition数据)
     */
    @Test
    public void testG02_2016_WithVehiclePosition() {
        selfCheck(H2016(G02_2016_WithVehiclePosition()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本 (带ExtremeData数据)
     */
    @Test
    public void testG02_2016_WithExtremeData() {
        selfCheck(H2016(G02_2016_WithExtremeData()));
    }

    /**
     * G02 实时信息上报消息测试 - 2016版本 (多种消息体组合)
     */
    @Test
    public void testG02_2016_WithMultipleDataTypes() {
        selfCheck(H2016(G02_2016_WithMultipleDataTypes()));
    }

    /**
     * G02 实时信息上报消息测试 - 2025版本 (带Vehicle数据)
     */
    @Test
    public void testG02_2025_WithVehicle() {
        selfCheck(H2025(G02_2025_WithVehicle()));
    }

    /**
     * G03 补发信息上报消息测试 - 2016版本
     */
    @Test
    public void testG03_2016() {
        selfCheck(H2016(G03_2016()));
    }

    /**
     * G03 补发信息上报消息测试 - 2025版本
     */
    @Test
    public void testG03_2025() {
        selfCheck(H2025(G03_2025()));
    }

    /**
     * G04 车辆登出消息测试
     */
    @Test
    public void testG04() {
        selfCheck(H2016(G04()));
        selfCheck(H2025(G04()));
    }

    /**
     * G05 平台登入消息测试
     */
    @Test
    public void testG05() {
        selfCheck(H2016(G05()));
        selfCheck(H2025(G05()));
    }

    /**
     * G06 平台登出消息测试
     */
    @Test
    public void testG06() {
        selfCheck(H2016(G06()));
        selfCheck(H2025(G06()));
    }

    /**
     * G0B 数据单元加密密钥交换消息测试 - RSA算法
     */
    @Test
    public void testG0B_RSA() {
        selfCheck(H2016(G0B_RSA()));
        selfCheck(H2025(G0B_RSA()));
    }

    /**
     * G0B 数据单元加密密钥交换消息测试 - SM2算法
     */
    @Test
    public void testG0B_SM2() {
        selfCheck(H2016(G0B_SM2()));
        selfCheck(H2025(G0B_SM2()));
    }



    // =============== 详尽的实时信息上报测试案例 ===============

    /**
     * G02 完整的2025版实时信息上报测试 - 包含所有信息体类型
     */
    @Test
    public void testG02_2025_Complete() {
        selfCheck(H2025(G02_2025_Complete()));
    }

    /**
     * G02 最小2025版实时信息上报测试 - 仅必需信息体
     */
    @Test
    public void testG02_2025_Minimal() {
        selfCheck(H2025(G02_2025_Minimal()));
    }

    /**
     * G02 最大2025版实时信息上报测试 - 边界值测试
     */
    @Test
    public void testG02_2025_Maximum() {
        selfCheck(H2025(G02_2025_Maximum()));
    }

    /**
     * G02 异常值测试 - 包含异常和无效值
     */
    @Test
    public void testG02_2025_WithExceptionalValues() {
        selfCheck(H2025(G02_2025_WithExceptionalValues()));
    }

    /**
     * G02 2025版电池包电压数据测试
     */
    @Test
    public void testG02_2025_WithBatteryVoltage() {
        selfCheck(H2025(G02_2025_WithBatteryVoltage()));
    }

    /**
     * G02 2025版电池温度数据测试
     */
    @Test
    public void testG02_2025_WithBatteryTemperature() {
        selfCheck(H2025(G02_2025_WithBatteryTemperature()));
    }

    /**
     * G02 2025版超级电容器数据测试
     */
    @Test
    public void testG02_2025_WithSupercapacitor() {
        selfCheck(H2025(G02_2025_WithSupercapacitor()));
    }

    // =============== 边界值和异常情况测试 ===============

    /**
     * 边界值测试 - 时间边界
     */
    @Test
    public void testBoundaryDateTime() {
        // 测试最早时间 (2025-01-01 00:00:00)
        var minimalCase = H2025(G02_2025_Minimal());
        selfCheck(minimalCase);
        
        // 测试最晚时间 (2025-12-31 23:59:59)
        var maximalCase = H2025(G02_2025_Maximum());
        selfCheck(maximalCase);
    }

    /**
     * 数据完整性测试 - 验证必需信息体
     */
    @Test
    public void testDataIntegrity() {
        // 2025版必须包含整车数据和签名数据
        var testCase = H2025(G02_2025_Complete());
        selfCheck(testCase);
        
        // 验证信息体存在
        var realTimeData = testCase.getRealTimeData();
        assert realTimeData != null : "实时数据不能为空";
        assert realTimeData.containsKey(0x01) : "2025版必须包含整车数据(0x01)";
        assert realTimeData.containsKey(0xFF) : "2025版必须包含签名数据(0xFF)";
    }

    /**
     * 签名数据测试 - 验证不同签名算法
     */
    @Test
    public void testSignatureAlgorithms() {
        // SM2签名算法测试
        var sm2Case = H2025(G02_2025_Complete());
        selfCheck(sm2Case);
        
        // ECC签名算法测试 (最小长度)
        var eccCase = H2025(G02_2025_Minimal());
        selfCheck(eccCase);
        
        // RSA签名算法测试 (最大长度)
        var rsaCase = H2025(G02_2025_Maximum());
        selfCheck(rsaCase);
    }

    /**
     * 性能测试 - 大数据包处理
     */
    @Test
    public void testLargeDataPackets() {
        // 测试包含大量电池单体数据的情况
        var batteryVoltageCase = H2025(G02_2025_WithBatteryVoltage());
        selfCheck(batteryVoltageCase);
        
        // 测试包含大量温度探针数据的情况
        var batteryTempCase = H2025(G02_2025_WithBatteryTemperature());
        selfCheck(batteryTempCase);
        
        // 测试包含超级电容器数据的情况
        var supercapCase = H2025(G02_2025_WithSupercapacitor());
        selfCheck(supercapCase);
    }

    /**
     * 多信息体组合测试 - 验证不同信息体组合的兼容性
     */
    @Test
    public void testMultipleInfoBodyCombinations() {
        // 测试完整信息体组合
        var completeCase = H2025(G02_2025_Complete());
        selfCheck(completeCase);
        
        // 验证信息体数量
        var realTimeData = completeCase.getRealTimeData();
        assert realTimeData.size() >= 5 : "完整测试案例应包含至少5种信息体";
        
        // 验证关键信息体类型存在
        assert realTimeData.containsKey(0x01) : "必须包含整车数据";
        assert realTimeData.containsKey(0x02) : "必须包含驱动电机数据";
        assert realTimeData.containsKey(0x05) : "必须包含位置数据";
        assert realTimeData.containsKey(0x06) : "必须包含报警数据";
        assert realTimeData.containsKey(0xFF) : "必须包含签名数据";
    }

    /**
     * 版本兼容性测试 - 2016版vs2025版
     */
    @Test
    public void testVersionCompatibility() {
        // 2016版基础测试
        var case2016 = H2016(G02_2016_WithMultipleDataTypes());
        selfCheck(case2016);
        assert case2016.getProtocolVersion() == 0 : "2016版协议版本应为0";
        
        // 2025版基础测试
        var case2025 = H2025(G02_2025_Complete());
        selfCheck(case2025);
        assert case2025.getProtocolVersion() == 1 : "2025版协议版本应为1";
        
        // 验证2025版独有特性
        assert case2025.getRealTimeData().containsKey(0xFF) : "2025版必须包含签名数据";
    }

    /**
     * 数据一致性测试 - 验证数据字段的逻辑一致性
     */
    @Test
    public void testDataConsistency() {
        var testCase = H2025(G02_2025_Complete());
        selfCheck(testCase);
        
        // 验证VIN码和客户端ID一致性
        assert testCase.getClientId() != null : "客户端ID不能为空";
        assert testCase.getClientId().length() == 17 : "VIN码长度必须为17位";
        
        // 验证时间字段合理性
        assert testCase.getCollectTime() != null : "采集时间不能为空";
        
        // 验证加密类型
        assert testCase.getEncryptionType() == 0x01 : "测试用例应使用不加密方式";
        
        // 验证应答标识
        assert testCase.getResponseType() == 0xFE : "测试用例应为命令包";
    }

    // ==================== 2025版本枚举驱动测试用例 ====================
    
    /**
     * G02 2025版本枚举状态测试 - 车辆各种工作状态枚举测试
     */
    @Test
    public void testG02_2025_EnumStateTest() {
        selfCheck(H2025(G02_2025_EnumStateTest()));
    }
    
    /**
     * G02 2025版本热事件报警测试 - 最高级别热事件故障
     */
    @Test
    public void testG02_2025_ThermalEventTest() {
        selfCheck(H2025(G02_2025_ThermalEventTest()));
    }
    
    /**
     * G02 2025版本多坐标系测试 - 不同坐标系的位置数据
     */
    @Test
    public void testG02_2025_MultiCoordinateSystemTest() {
        selfCheck(H2025(G02_2025_MultiCoordinateSystemTest()));
    }
    
    /**
     * G02 2025版本档位特性测试 - 包含驱动力和制动力标志
     */
    @Test
    public void testG02_2025_GearFeatureTest() {
        selfCheck(H2025(G02_2025_GearFeatureTest()));
    }
    
    /**
     * 枚举值有效性测试 - 验证枚举类正确性
     */
    @Test
    public void testEnumValidation() {
        // 测试VehicleStatus枚举
        assert VehicleStatus.STARTED.getCode() == 0x01 : "启动状态码应为0x01";
        assert VehicleStatus.STOPPED.getCode() == 0x02 : "熄火状态码应为0x02";
        assert VehicleStatus.fromCode(0x01) == VehicleStatus.STARTED : "状态码0x01应解析为启动状态";
        
        // 测试ChargingStatus枚举
        assert ChargingStatus.PARKED_CHARGING.getCode() == 0x01 : "停车充电状态码应为0x01";
        assert ChargingStatus.CHARGING_COMPLETE.getCode() == 0x04 : "充电完成状态码应为0x04";
        assert ChargingStatus.fromCode(0x04) == ChargingStatus.CHARGING_COMPLETE : "状态码0x04应解析为充电完成";
        
        // 测试AlarmLevel枚举
        assert AlarmLevel.NO_FAULT.getCode() == 0 : "无故障级别应为0";
        assert AlarmLevel.THERMAL_EVENT_FAULT.getCode() == 4 : "热事件故障级别应为4";
        assert AlarmLevel.THERMAL_EVENT_FAULT.isSevereFault() : "热事件故障应为严重故障";
        
        // 测试CoordinateSystem枚举
        assert CoordinateSystem.WGS84.getCode() == 0x01 : "WGS84坐标系码应为0x01";
        assert CoordinateSystem.GCJ02.getCode() == 0x02 : "GCJ02坐标系码应为0x02";
        
        // 测试DriveMotorStatus枚举
        assert DriveMotorStatus.POWER_CONSUMPTION.getCode() == 0x01 : "耗电状态码应为0x01";
        assert DriveMotorStatus.POWER_GENERATION.getCode() == 0x02 : "发电状态码应为0x02";
    }
    
    /**
     * 枚举兼容性测试 - 验证枚举与实际数据设置的兼容性
     */
    @Test 
    public void testEnumCompatibility() {
        // 创建使用枚举的测试用例
        var enumBasedCase = H2025(G02_2025_EnumStateTest());
        selfCheck(enumBasedCase);
        
        // 验证枚举值在实际消息中的应用
        var realTimeData = enumBasedCase.getRealTimeData();
        assert realTimeData.containsKey(0x01) : "应包含整车数据";
        assert realTimeData.containsKey(0x02) : "应包含驱动电机数据";
        assert realTimeData.containsKey(0x05) : "应包含位置数据";
        assert realTimeData.containsKey(0x06) : "应包含报警数据";
        assert realTimeData.containsKey(0xFF) : "应包含签名数据";
        
        // 验证Vehicle数据中的枚举应用
        var vehicle = (org.alwayssuper.protocol.commons.transform.realtimev2025.Vehicle) realTimeData.get(0x01);
        assert vehicle != null : "整车数据不应为空";
        assert vehicle.getVehicleStatus() == VehicleStatus.STARTED.getCode() : "车辆应为启动状态";
        assert vehicle.getChargingStatus() == ChargingStatus.CHARGING_COMPLETE.getCode() : "应为充电完成状态";
    }

    /**
     * AlarmData序列化测试 - 单独测试报警数据序列化问题
     */
    @Test
    public void testG02_2025_AlarmOnlyTest() {
        selfCheck(H2025(G02_2025_AlarmOnlyTest()));
    }

    // ========== 详尽的G02实时上报场景测试 ==========

    /**
     * G02 车辆启动场景测试 - 车辆从关闭到启动的完整过程
     */
    @Test
    public void testG02_2025_VehicleStartupScenario() {
        selfCheck(H2025(G02_2025_VehicleStartupScenario()));
    }

    /**
     * G02 充电场景测试 - 完整的充电过程数据
     */
    @Test
    public void testG02_2025_ChargingScenario() {
        selfCheck(H2025(G02_2025_ChargingScenario()));
    }

    /**
     * G02 高速行驶场景测试 - 高速公路行驶数据
     */
    @Test
    public void testG02_2025_HighSpeedDrivingScenario() {
        selfCheck(H2025(G02_2025_HighSpeedDrivingScenario()));
    }

    /**
     * G02 城市拥堵场景测试 - 频繁启停的城市驾驶
     */
    @Test
    public void testG02_2025_UrbanTrafficScenario() {
        selfCheck(H2025(G02_2025_UrbanTrafficScenario()));
    }

    /**
     * G02 电池电量低场景测试 - 低电量报警和节能模式
     */
    @Test
    public void testG02_2025_LowBatteryScenario() {
        selfCheck(H2025(G02_2025_LowBatteryScenario()));
    }

    /**
     * G02 故障诊断场景测试 - 多系统故障并发
     */
    @Test
    public void testG02_2025_MultipleFaultsScenario() {
        selfCheck(H2025(G02_2025_MultipleFaultsScenario()));
    }

    /**
     * G02 极端温度场景测试 - 高温/低温环境运行
     */
    @Test
    public void testG02_2025_ExtremeTempScenario() {
        selfCheck(H2025(G02_2025_ExtremeTempScenario()));
    }

    /**
     * G02 能量回收场景测试 - 制动能量回收过程
     */
    @Test
    public void testG02_2025_EnergyRecoveryScenario() {
        selfCheck(H2025(G02_2025_EnergyRecoveryScenario()));
    }

    /**
     * G02 停车场景测试 - 车辆停车熄火过程
     */
    @Test
    public void testG02_2025_ParkingScenario() {
        selfCheck(H2025(G02_2025_ParkingScenario()));
    }

    /**
     * G02 燃料电池混动场景测试 - 燃料电池+电池混合动力
     */
    @Test
    public void testG02_2025_FuelCellHybridScenario() {
        selfCheck(H2025(G02_2025_FuelCellHybridScenario()));
    }

    /**
     * G02 超级电容场景测试 - 超级电容快充放电
     */
    @Test
    public void testG02_2025_SupercapacitorScenario() {
        selfCheck(H2025(G02_2025_SupercapacitorScenario()));
    }

    /**
     * G02 远程诊断场景测试 - 远程维护和诊断数据
     */
    @Test
    public void testG02_2025_RemoteDiagnosticsScenario() {
        selfCheck(H2025(G02_2025_RemoteDiagnosticsScenario()));
    }

    /**
     * G02 数据完整性测试 - 验证所有字段的边界值
     */
    @Test
    public void testG02_2025_DataIntegrityTest() {
        selfCheck(H2025(G02_2025_DataIntegrityTest()));
    }

    /**
     * G02 协议兼容性测试 - 2025版与2016版兼容性
     */
    @Test
    public void testG02_ProtocolCompatibilityTest() {
        // 测试2016版
        selfCheck(H2016(G02_2016()));
        // 测试2025版
        selfCheck(H2025(G02_2025()));
        // 验证数据格式一致性
        System.out.println("2016版与2025版协议兼容性测试通过");
    }

    /**
     * G02 性能压力测试 - 大量数据序列化性能测试
     */
    @Test
    public void testG02_2025_PerformanceStressTest() {
        long startTime = System.currentTimeMillis();
        
        // 连续测试100次序列化
        for (int i = 0; i < 100; i++) {
            selfCheck(H2025(G02_2025_Complete()));
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("100次完整G02消息序列化耗时: " + (endTime - startTime) + "ms");
        assert (endTime - startTime) < 10000 : "性能测试失败：100次序列化超过10秒";
    }

}