package org.alwayssuper.protocol;

import org.junit.jupiter.api.Test;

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

    

}