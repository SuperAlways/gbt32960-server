package org.alwayssuper.netmc.handler;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import org.alwayssuper.netmc.codec.Delimiter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class HeaderDelimiterBasedFrameDecoderTest {

    @Test
    public void testDecodeWithHeaderDelimiter() {
        // 创建一个带有头部分隔符的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, true);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个带有头部分隔符的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 头部分隔符
        msg.writeByte(0x01);
        msg.writeByte(0x02);
        msg.writeByte(0x03);

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();

        // 验证帧内容
        assertEquals(3, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());

        // 关闭通道
        channel.finish();
    }

    @Test
    public void testDecodeWithStickyPackets() {
        // 创建一个带有头部分隔符的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, true);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个带有粘包的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 第一个头部分隔符
        msg.writeByte(0x01);
        msg.writeByte(0x02);
        msg.writeByte(0x7E); // 第二个头部分隔符（粘包）
        msg.writeByte(0x03);
        msg.writeByte(0x04);

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取第一个解码后的帧
        ByteBuf frame1 = channel.readInbound();

        // 验证第一个帧内容
        assertEquals(2, frame1.readableBytes());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());

        // 读取第二个解码后的帧
        ByteBuf frame2 = channel.readInbound();

        // 验证第二个帧内容
        assertEquals(2, frame2.readableBytes());
        assertEquals(0x03, frame2.readByte());
        assertEquals(0x04, frame2.readByte());

        // 关闭通道
        channel.finish();
    }

    @Test
    public void testDecodeWithHeaderDelimiterStripFalse() {
        // 创建一个带有头部分隔符且strip设置为false的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, false);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个带有头部分隔符的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 头部分隔符
        msg.writeByte(0x01);
        msg.writeByte(0x02);
        msg.writeByte(0x03);

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();

        // 验证帧内容包含分隔符
        assertEquals(4, frame.readableBytes());
        assertEquals(0x7E, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());

        // 关闭通道
        channel.finish();
    }

    @Test
    public void testDecodeWithStickyPacketsAndStripFalse() {
        // 创建一个带有头部分隔符且strip设置为false的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, false);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个带有粘包且strip设置为false的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 第一个头部分隔符
        msg.writeByte(0x01);
        msg.writeByte(0x02);
        msg.writeByte(0x7E); // 第二个头部分隔符（粘包）
        msg.writeByte(0x03);
        msg.writeByte(0x04);

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取第一个解码后的帧
        ByteBuf frame1 = channel.readInbound();

        // 验证第一个帧内容包含分隔符
        assertEquals(3, frame1.readableBytes());
        assertEquals(0x7E, frame1.readByte());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());

        // 读取第二个解码后的帧
        ByteBuf frame2 = channel.readInbound();

        // 验证第二个帧内容包含分隔符
        assertEquals(3, frame2.readableBytes());
        assertEquals(0x7E, frame2.readByte());
        assertEquals(0x03, frame2.readByte());
        assertEquals(0x04, frame2.readByte());

        // 关闭通道
        channel.finish();
    }

    @Test
    public void testDecodeWithOnlyDelimiterAndStripTrue() {
        // 创建一个带有头部分隔符的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, true);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个只有分隔符的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 仅头部分隔符

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();

        // 验证帧内容为空（空帧应被忽略）
        assertEquals(null, frame);

        // 关闭通道
        channel.finish();
    }

    @Test
    public void testDecodeWithOnlyDelimiterAndStripFalse() {
        // 创建一个带有头部分隔符且strip设置为false的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, false);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(1024, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个只有分隔符的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x7E); // 仅头部分隔符

        // 将消息写入通道
        channel.writeInbound(msg);

        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();

        // 验证帧内容仅包含分隔符
        assertEquals(1, frame.readableBytes());
        assertEquals(0x7E, frame.readByte());

        // 关闭通道
        channel.finish();
    }

    @Test(expected = io.netty.handler.codec.TooLongFrameException.class)
    public void testDecodeWithTooLongFrame() {
        // 创建一个具有较小最大帧长度的解码器
        Delimiter delimiter = new Delimiter(new byte[]{0x7E}, true);
        HeaderDelimiterBasedFrameDecoder decoder = new HeaderDelimiterBasedFrameDecoder(2, delimiter);

        // 创建一个嵌入式通道并添加解码器
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 创建一个在分隔符之前超过最大帧长度的测试消息
        ByteBuf msg = Unpooled.buffer();
        msg.writeByte(0x01); // 分隔符前的一些数据
        msg.writeByte(0x02);
        msg.writeByte(0x03); // 这使得分隔符前的数据超过maxFrameLength
        msg.writeByte(0x7E); // 头部分隔符
        msg.writeByte(0x04);
        msg.writeByte(0x05);

        // 将消息写入通道 - 这应该抛出TooLongFrameException
        channel.writeInbound(msg);

        // 关闭通道
        channel.finish();
    }
}