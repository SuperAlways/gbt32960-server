package org.alwayssuper.protocol;

import org.junit.jupiter.api.Test;

import static org.alwayssuper.protocol.BeanTest.*;
import static org.alwayssuper.protocol.GBT32960Beans.*;

/**
 * GBT32960协议单元测试类
 * 参考JT808BeansTest设计，提供全面的协议消息测试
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



    // =============== 边界值和异常情况测试 ===============
    


}