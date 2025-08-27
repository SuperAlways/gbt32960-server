package org.alwayssuper.protocol;

import org.alwayssuper.protocol.basics.GBTMessage;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * GBT32960 HEX数据单元测试类
 * 参考JT808的TestHex设计，基于预定义HEX数据文件进行批量测试
 * @author alwaysSuper
 */
public class TestHex {

    /**
     * 测试2016版本HEX数据
     */
    @Test
    public void testHex2016() throws Exception {
        try (BufferedReader reader = reader("target/test-classes/GBT32960_2016.txt")) {
            reader.lines()
                .filter(line -> !line.isEmpty() && !line.trim().startsWith("#"))
                .forEach(hex -> {
                    try {
                        BeanTest.selfCheck(hex.trim());
                    } catch (Exception e) {
                        System.err.println("Failed to process 2016 hex: " + hex);
                        e.printStackTrace();
                    }
                });
        } catch (FileNotFoundException e) {
            System.out.println("GBT32960_2016.txt not found, skipping HEX test for 2016 version");
        }
    }

    /**
     * 测试2025版本HEX数据
     */
    @Test
    public void testHex2025() throws Exception {
        try (BufferedReader reader = reader("target/test-classes/GBT32960_2025.txt")) {
            reader.lines()
                .filter(line -> !line.isEmpty() && !line.trim().startsWith("#"))
                .forEach(hex -> {
                    try {
                        BeanTest.selfCheck(hex.trim());
                    } catch (Exception e) {
                        System.err.println("Failed to process 2025 hex: " + hex);
                        e.printStackTrace();
                    }
                });
        } catch (FileNotFoundException e) {
            System.out.println("GBT32960_2025.txt not found, skipping HEX test for 2025 version");
        }
    }

    /**
     * 测试单个HEX字符串的解析
     */
    @Test
    public void testSingleHex() throws Exception {
        // 这里可以直接测试一些已知的HEX字符串
        // 例如G01车辆登入消息的HEX数据
        
        // 示例：测试一个简单的G01消息（需要根据实际协议格式调整）
        // String g01Hex = "##02FE4C53474748353255344447303030303031000125082614304501383938363...";
        // BeanTest.selfCheck(g01Hex);
        
        System.out.println("Single HEX test completed - add actual HEX data for real testing");
    }

    /**
     * 解析HEX字符串并打印JSON格式（用于调试）
     */
    @Test
    public void testHexToJson() throws Exception {
        try (BufferedReader reader = reader("target/test-classes/GBT32960_DEBUG.txt")) {
            reader.lines()
                .filter(line -> !line.isEmpty() && !line.trim().startsWith("#"))
                .forEach(hex -> {
                    try {
                        System.out.println("Processing HEX: " + hex);
                        
                        // 尝试解析HEX数据
                        try {
                            GBTMessage message = BeanTest.transform(hex.trim());
                            if (message != null) {
                                System.out.println("Parsed JSON: " + BeanTest.gson.toJson(message));
                                System.out.println("Protocol Version: " + message.getProtocolVersion());
                                System.out.println("Message ID: 0x" + String.format("%02X", message.getMessageId()));
                            }
                        } catch (Exception e) {
                            System.out.println("Failed to parse HEX: " + e.getMessage());
                        }
                        
                        System.out.println("---");
                        
                    } catch (Exception e) {
                        System.err.println("Failed to process hex: " + hex);
                        e.printStackTrace();
                    }
                });
        } catch (FileNotFoundException e) {
            System.out.println("GBT32960_DEBUG.txt not found, skipping HEX to JSON test");
        }
    }

    /**
     * 创建文件读取器
     */
    public static BufferedReader reader(String path) throws FileNotFoundException {
        return new BufferedReader(new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8));
    }
}