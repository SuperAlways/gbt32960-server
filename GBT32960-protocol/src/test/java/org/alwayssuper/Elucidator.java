package org.alwayssuper;

import org.alwayssuper.protocol.GBT32960Beans;
import org.alwayssuper.protostar.util.Explain;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import org.alwayssuper.protocol.basics.GBTMessage;
import org.alwayssuper.protocol.codec.GBTMessageAdapter;

/**
 * GBT32960协议解码分析工具
 * 仿照JT808协议的Elucidator实现
 * 用于分析和测试GBT32960协议的编码解码功能
 * @author alwaysSuper
 * https://gitee.com/alwayssuper/gbt32960-server
 */
public class Elucidator extends GBT32960Beans {

    public static final GBTMessageAdapter coder = new GBTMessageAdapter("org.alwayssuper.protocol");

    public static void main(String[] args) {
        // 测试2025版本实时上报数据
        String hex = "232302FE4C41395A414C343334483043484430303701013913010C00003901010401000000001F6C0CF8271062010075000000020101012B4E204E20270D1627100801010CF8271000640001640CFA0CFC0CFC0CFC0CFA0CFB0CFC0CFD0CFB0CFC0CFB0CFB0CFB0CFC0CFB0CFB0CFC0CFC0CFC0CFD0CFD0CFD0CFD0CFC0CFD0CFA0CFB0CFC0CFB0CFB0CFD0CFD0CFD0CFD0CFD0CFD0CFD0CFD0CFD0CFE0CFE0CFE0CFE0CFF0CFE0CFF0CFF0CFE0CFE0CFD0CFC0CFB0CFC0CFC0CFE0CFD0CFE0CFE0CFD0CFE0CFF0D000CFF0CFE0CFF0CFF0CFE0CFF0CFF0CFF0CFE0CFF0D000D000CFF0CFB0CFC0CFB0CFB0CFC0CFC0CFD0CFD0CFD0CFD0CFD0CFD0CFD0CFD0CFE0CFD0CFD0CFD0CFD0CFB0CFD0CFE0CFE0CFE0D0009010100142C2C2B2B2A2A2C2C2D2C2C2C2D2B2B2B2B2B2B2C06013E0D0001010CFA01092D01052A050006EBD27F026183CA0700000000000000000044";
        GBTMessage msg = G02_2025_VehicleStartupScenario();

        System.out.println("====================================================================================");
        System.out.println("GBT32960协议编码解码分析");
        System.out.println("====================================================================================\n");

        // 编码测试
        encode(msg);
        
        // 解码测试
        msg = decode(hex);
        
        // 再次编码验证一致性
        if (msg != null) {
            encode(msg);
        }
    }

    /**
     * 编码GBT消息
     * @param message GBT消息对象
     * @return 十六进制字符串
     */
    private static String encode(GBTMessage message) {
        System.out.println("==================== 编码分析 ====================\n");
        Explain explain = new Explain();
        ByteBuf buf = null;
        String hex = null;
        
        try {
            buf = coder.encode(message, explain);
            hex = ByteBufUtil.hexDump(buf).toUpperCase();
            
            System.out.println("消息对象: " + message);
            System.out.println("编码结果: " + hex);
            System.out.println("字节长度: " + buf.readableBytes());
            explain.println();
            
        } catch (Exception e) {
            System.err.println("编码失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (buf != null) {
                buf.release();
            }
        }
        
        return hex;
    }

    /**
     * 解码GBT消息
     * @param hex 十六进制字符串
     * @return GBT消息对象
     */
    private static GBTMessage decode(String hex) {
        System.out.println("==================== 解码分析 ====================\n");
        Explain explain = new Explain();
        GBTMessage message = null;
        
        try {
            ByteBuf buf = Unpooled.wrappedBuffer(ByteBufUtil.decodeHexDump(hex));
            message = coder.decode(buf, explain);
            
            System.out.println("输入报文: " + hex);
            System.out.println("字节长度: " + (hex.length() / 2));
            System.out.println("解码结果: " + message);
            explain.println();
            
        } catch (Exception e) {
            System.err.println("解码失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return message;
    }


}