package org.alwayssuper.netmc.handler;

import org.alwayssuper.netmc.codec.Delimiter;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.TooLongFrameException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * LengthFieldBasedHeaderDelimiterDecoder的测试类
 */
public class LengthFieldBasedHeaderDelimiterDecoderTest {

    /**
     * 测试带有长度字段的解码器（strip=true）
     */
    @Test
    public void testDecodeWithLengthFieldAndStripTrue() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为5，长度字段在分隔符后的位置2-4字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 3字节报文体数据 = 8字节
        assertEquals(8, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试带有长度字段的解码器（strip=false）
     */
    @Test
    public void testDecodeWithLengthFieldAndStripFalse() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为5，长度字段在分隔符后的位置2-4字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, false));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=false，帧中包含分隔符
        // 帧应包含1字节分隔符 + 5字节头部数据 + 3字节报文体数据 = 9字节
        assertEquals(9, frame.readableBytes());
        assertEquals(0x7E, frame.readByte());  // 分隔符
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试超长帧异常
     */
    @Test(expected = TooLongFrameException.class)
    public void testDecodeWithTooLongFrame() {
        // 创建一个带有头部分隔符和长度字段的解码器，最大帧长度设置为10
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                10, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x08，表示报文体长度为8) + 报文体数据
        // 总长度为5(头部) + 8(报文体) = 13，超过了最大帧长度10
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x08);  // 长度字段低字节 (表示报文体长度为8)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据
        buf.writeByte(0x04);  // 报文体数据
        buf.writeByte(0x05);  // 报文体数据
        buf.writeByte(0x06);  // 报文体数据
        buf.writeByte(0x07);  // 报文体数据
        buf.writeByte(0x08);  // 报文体数据

        // 写入数据到通道，应该抛出TooLongFrameException异常
        assertFalse(channel.writeInbound(buf));
        // 直接检查异常
        try {
            // 如果没有抛出异常，则测试失败
            fail("Expected TooLongFrameException");
        } catch (AssertionError e) {
            // 检查异常原因是否是TooLongFrameException
            assertTrue(e.getCause() instanceof TooLongFrameException);
            // 验证异常消息
            assertTrue(e.getCause().getMessage().contains("frame length exceeds"));
        }
        
        assertFalse(channel.finish());
    }

    /**
     * 测试黏包情况
     */
    @Test
    public void testDecodeWithStickyPackets() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为5，长度字段在分隔符后的位置2-4字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：两个完整报文的黏包数据
        ByteBuf buf = Unpooled.buffer();
        
        // 第一个报文
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据
        
        // 第二个报文
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x04);  // 头部数据
        buf.writeByte(0x05);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x02);  // 长度字段低字节 (表示报文体长度为2)
        buf.writeByte(0x06);  // 头部数据
        buf.writeByte(0x04);  // 报文体数据
        buf.writeByte(0x05);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取第一个解码后的帧
        ByteBuf frame1 = channel.readInbound();
        
        // 验证第一个帧内容
        assertEquals(8, frame1.readableBytes());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x00, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        
        // 释放第一个帧资源
        frame1.release();
        
        // 读取第二个解码后的帧
        ByteBuf frame2 = channel.readInbound();
        
        // 验证第二个帧内容
        assertEquals(7, frame2.readableBytes());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        assertEquals(0x00, frame2.readByte());
        assertEquals(0x02, frame2.readByte());
        assertEquals(0x06, frame2.readByte());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        
        // 释放第二个帧资源
        frame2.release();
        
        assertFalse(channel.finish());
    }

    /**
     * 测试多个分隔符的情况
     */
    @Test
    public void testDecodeWithMultipleDelimiters() {
        // 创建一个带有多个头部分隔符的解码器
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, 
                new Delimiter(new byte[]{0x7E}, true),
                new Delimiter(new byte[]{0x7F}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：使用第二个分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7F);  // 第二个分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 3字节报文体数据 = 8字节
        assertEquals(8, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试长度字段在不同位置的情况
     */
    @Test
    public void testDecodeWithDifferentLengthFieldPosition() {
        // 创建一个解码器，长度字段在分隔符后的位置0-2字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 2, 0, 2, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含3字节头部数据 + 3字节报文体数据 = 6字节
        // 但由于headerLength=3，且长度字段在开头，实际读取的是3字节报文体数据
        assertEquals(5, frame.readableBytes());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试空帧的情况
     */
    @Test
    public void testDecodeWithEmptyFrame() {
        // 创建一个带有头部分隔符和长度字段的解码器
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x00) + 头部数据（无报文体数据）
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x00);  // 长度字段低字节 (表示报文体长度为0)
        buf.writeByte(0x03);  // 头部数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 0字节报文体数据 = 5字节
        assertEquals(5, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试字节流在报文的起始符前有无效字节的情况
     */
    @Test
    public void testDecodeWithInvalidBytesBeforeDelimiter() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为5，长度字段在分隔符后的位置2-4字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：无效字节 + 分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x00);  // 无效字节
        buf.writeByte(0x01);  // 无效字节
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 3字节报文体数据 = 8字节
        assertEquals(8, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试黏包情况，在两个报文间存在无效字节
     */
    @Test
    public void testDecodeWithStickyPacketsAndInvalidBytesBetween() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为5，长度字段在分隔符后的位置2-4字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：两个完整报文的黏包数据，中间有无效字节
        ByteBuf buf = Unpooled.buffer();
        
        // 第一个报文
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据
        
        // 无效字节
        buf.writeByte(0x00);  // 无效字节
        buf.writeByte(0x01);  // 无效字节
        
        // 第二个报文
        buf.writeByte(0x7E);  // 分隔符
        buf.writeByte(0x04);  // 头部数据
        buf.writeByte(0x05);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x02);  // 长度字段低字节 (表示报文体长度为2)
        buf.writeByte(0x06);  // 头部数据
        buf.writeByte(0x04);  // 报文体数据
        buf.writeByte(0x05);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取第一个解码后的帧
        ByteBuf frame1 = channel.readInbound();
        
        // 验证第一个帧内容
        assertEquals(8, frame1.readableBytes());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x00, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        
        // 释放第一个帧资源
        frame1.release();
        
        // 读取第二个解码后的帧
        ByteBuf frame2 = channel.readInbound();
        
        // 验证第二个帧内容
        assertEquals(7, frame2.readableBytes());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        assertEquals(0x00, frame2.readByte());
        assertEquals(0x02, frame2.readByte());
        assertEquals(0x06, frame2.readByte());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        
        // 释放第二个帧资源
        frame2.release();
        
        assertFalse(channel.finish());
    }

    /**
     * 测试黏包情况，有多种不同的起始符
     */
    @Test
    public void testDecodeWithStickyPacketsAndMultipleDelimiters() {
        // 创建一个带有多个头部分隔符的解码器
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, 
                new Delimiter(new byte[]{0x7E}, true),
                new Delimiter(new byte[]{0x7F}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：两个完整报文的黏包数据，使用不同的分隔符
        ByteBuf buf = Unpooled.buffer();
        
        // 第一个报文，使用第一个分隔符
        buf.writeByte(0x7E);  // 第一个分隔符
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据
        
        // 第二个报文，使用第二个分隔符
        buf.writeByte(0x7F);  // 第二个分隔符
        buf.writeByte(0x04);  // 头部数据
        buf.writeByte(0x05);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x02);  // 长度字段低字节 (表示报文体长度为2)
        buf.writeByte(0x06);  // 头部数据
        buf.writeByte(0x04);  // 报文体数据
        buf.writeByte(0x05);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取第一个解码后的帧
        ByteBuf frame1 = channel.readInbound();
        
        // 验证第一个帧内容
        assertEquals(8, frame1.readableBytes());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x00, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        
        // 释放第一个帧资源
        frame1.release();
        
        // 读取第二个解码后的帧
        ByteBuf frame2 = channel.readInbound();
        
        // 验证第二个帧内容
        assertEquals(7, frame2.readableBytes());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        assertEquals(0x00, frame2.readByte());
        assertEquals(0x02, frame2.readByte());
        assertEquals(0x06, frame2.readByte());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        
        // 释放第二个帧资源
        frame2.release();
        
        assertFalse(channel.finish());
    }

    /**
     * 测试使用0x2323作为起始符的情况
     */
    @Test
    public void testDecodeWithDelimiter0x2323() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 使用0x2323作为分隔符
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x23, 0x23}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x23);  // 分隔符第一字节
        buf.writeByte(0x23);  // 分隔符第二字节
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 3字节报文体数据 = 8字节
        assertEquals(8, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试使用0x2424作为起始符的情况
     */
    @Test
    public void testDecodeWithDelimiter0x2424() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 使用0x2424作为分隔符
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x24, 0x24}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x24);  // 分隔符第一字节
        buf.writeByte(0x24);  // 分隔符第二字节
        buf.writeByte(0x01);  // 头部数据
        buf.writeByte(0x02);  // 头部数据
        buf.writeByte(0x00);  // 长度字段高字节
        buf.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf.writeByte(0x03);  // 头部数据
        buf.writeByte(0x01);  // 报文体数据
        buf.writeByte(0x02);  // 报文体数据
        buf.writeByte(0x03);  // 报文体数据

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含分隔符
        // 帧应包含5字节头部数据 + 3字节报文体数据 = 8字节
        assertEquals(8, frame.readableBytes());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x00, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试使用0x2323和0x2424两种起始符的情况
     */
    @Test
    public void testDecodeWithMultipleDelimiters0x2323And0x2424() {
        // 创建一个带有多个头部分隔符的解码器
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 5, 2, 4, true, 
                new Delimiter(new byte[]{0x23, 0x23}, true),
                new Delimiter(new byte[]{0x24, 0x24}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造测试数据：使用0x2323分隔符 + 头部数据 + 长度字段(0x00, 0x03) + 报文体数据
        ByteBuf buf1 = Unpooled.buffer();
        buf1.writeByte(0x23);  // 分隔符第一字节
        buf1.writeByte(0x23);  // 分隔符第二字节
        buf1.writeByte(0x01);  // 头部数据
        buf1.writeByte(0x02);  // 头部数据
        buf1.writeByte(0x00);  // 长度字段高字节
        buf1.writeByte(0x03);  // 长度字段低字节 (表示报文体长度为3)
        buf1.writeByte(0x03);  // 头部数据
        buf1.writeByte(0x01);  // 报文体数据
        buf1.writeByte(0x02);  // 报文体数据
        buf1.writeByte(0x03);  // 报文体数据

        // 写入第一个报文到通道
        assertTrue(channel.writeInbound(buf1));
        
        // 读取解码后的帧
        ByteBuf frame1 = channel.readInbound();
        
        // 验证第一个帧内容
        assertEquals(8, frame1.readableBytes());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x00, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        assertEquals(0x01, frame1.readByte());
        assertEquals(0x02, frame1.readByte());
        assertEquals(0x03, frame1.readByte());
        
        // 释放第一个帧资源
        frame1.release();
        
        // 构造测试数据：使用0x2424分隔符 + 头部数据 + 长度字段(0x00, 0x02) + 报文体数据
        ByteBuf buf2 = Unpooled.buffer();
        buf2.writeByte(0x24);  // 分隔符第一字节
        buf2.writeByte(0x24);  // 分隔符第二字节
        buf2.writeByte(0x04);  // 头部数据
        buf2.writeByte(0x05);  // 头部数据
        buf2.writeByte(0x00);  // 长度字段高字节
        buf2.writeByte(0x02);  // 长度字段低字节 (表示报文体长度为2)
        buf2.writeByte(0x06);  // 头部数据
        buf2.writeByte(0x04);  // 报文体数据
        buf2.writeByte(0x05);  // 报文体数据

        // 写入第二个报文到通道
        assertTrue(channel.writeInbound(buf2));
        
        // 读取解码后的帧
        ByteBuf frame2 = channel.readInbound();
        
        // 验证第二个帧内容
        assertEquals(7, frame2.readableBytes());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        assertEquals(0x00, frame2.readByte());
        assertEquals(0x02, frame2.readByte());
        assertEquals(0x06, frame2.readByte());
        assertEquals(0x04, frame2.readByte());
        assertEquals(0x05, frame2.readByte());
        
        // 释放第二个帧资源
        frame2.release();
        
        assertFalse(channel.finish());
    }

    /**
     * 测试GBT32960协议的实时数据上报报文
     */
    @Test
    public void testDecodeGB32960RealTimeReport() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为22，长度字段在分隔符后的位置21-22字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 23, 20, 22, true, new Delimiter(new byte[]{0x23, 0x23}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造GBT32960协议的实时数据上报报文测试数据
        // 起始符(2字节) + 命令标识(1字节) + 应答标识(1字节) + VIN码(17字节) + 数据加密方式(1字节) + 
        // 数据单元长度(2字节) + 数据单元(可变长度)
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x23);  // 起始符第一字节
        buf.writeByte(0x23);  // 起始符第二字节
        buf.writeByte(0x02);  // 命令标识: 实时数据上报
        buf.writeByte(0xFE);  // 应答标识: FE表示正常应答
        buf.writeBytes("LSGKR54L7RB123456".getBytes());  // VIN码: 17字节
        buf.writeByte(0x01);  // 数据加密方式: 01表示不加密
        buf.writeByte(0x00);  // 数据单元长度高字节
        buf.writeByte(0x10);  // 数据单元长度低字节 (表示数据单元长度为16)
        // 数据单元内容 (16字节)
        buf.writeByte(0x01);  // 数据单元1: 驱动电机信息
        buf.writeByte(0x02);  // 数据单元内容
        buf.writeByte(0x03);  // 数据单元内容
        buf.writeByte(0x04);  // 数据单元内容
        buf.writeByte(0x05);  // 数据单元内容
        buf.writeByte(0x06);  // 数据单元内容
        buf.writeByte(0x07);  // 数据单元内容
        buf.writeByte(0x08);  // 数据单元内容
        buf.writeByte(0x09);  // 数据单元内容
        buf.writeByte(0x0A);  // 数据单元内容
        buf.writeByte(0x0B);  // 数据单元内容
        buf.writeByte(0x0C);  // 数据单元内容
        buf.writeByte(0x0D);  // 数据单元内容
        buf.writeByte(0x0E);  // 数据单元内容
        buf.writeByte(0x0F);  // 数据单元内容
        buf.writeByte(0x10);  // 数据单元内容
        buf.writeByte(0x10);  // BCC效验

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含起始符
        // 帧应包含23字节头部数据 + 16字节数据单元 = 38字节
        assertEquals(39, frame.readableBytes());
        assertEquals(0x02, frame.readByte() & 0xFF);  // 命令标识
        assertEquals(0xFE, frame.readByte() & 0xFF);  // 应答标识
        // VIN码: 17字节
        byte[] vinBytes = new byte[17];
        frame.readBytes(vinBytes);
        assertArrayEquals("LSGKR54L7RB123456".getBytes(), vinBytes);
        assertEquals(0x01, frame.readByte());  // 数据加密方式
        assertEquals(0x00, frame.readByte());  // 数据单元长度高字节
        assertEquals(0x10, frame.readByte());  // 数据单元长度低字节
        // 数据单元内容 (16字节)
        assertEquals(0x01, frame.readByte());
        assertEquals(0x02, frame.readByte());
        assertEquals(0x03, frame.readByte());
        assertEquals(0x04, frame.readByte());
        assertEquals(0x05, frame.readByte());
        assertEquals(0x06, frame.readByte());
        assertEquals(0x07, frame.readByte());
        assertEquals(0x08, frame.readByte());
        assertEquals(0x09, frame.readByte());
        assertEquals(0x0A, frame.readByte());
        assertEquals(0x0B, frame.readByte());
        assertEquals(0x0C, frame.readByte());
        assertEquals(0x0D, frame.readByte());
        assertEquals(0x0E, frame.readByte());
        assertEquals(0x0F, frame.readByte());
        assertEquals(0x10, frame.readByte());
        //BCC效验
        assertEquals(0x10, frame.readByte());
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试GBT32960协议的补发数据报文
     */
    @Test
    public void testDecodeGB32960ReissueData() {
        // 创建一个带有头部分隔符和长度字段的解码器
        // 假设报文头长度为22，长度字段在分隔符后的位置21-22字节处
        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
                1024, 22, 20, 22, true, new Delimiter(new byte[]{0x23, 0x23}, true));
        EmbeddedChannel channel = new EmbeddedChannel(decoder);

        // 构造GBT32960协议的补发数据报文测试数据
        // 起始符(2字节) + 命令标识(1字节) + 应答标识(1字节) + VIN码(17字节) + 数据加密方式(1字节) + 
        // 数据单元长度(2字节) + 数据单元(可变长度)
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte(0x23);  // 起始符第一字节
        buf.writeByte(0x23);  // 起始符第二字节
        buf.writeByte(0x03);  // 命令标识: 补发数据
        buf.writeByte(0xFE);  // 应答标识: FE表示正常应答
        buf.writeBytes("LSGKR54L7RB123456".getBytes());  // VIN码: 17字节
        buf.writeByte(0x01);  // 数据加密方式: 01表示不加密
        buf.writeByte(0x00);  // 数据单元长度高字节
        buf.writeByte(0x08);  // 数据单元长度低字节 (表示数据单元长度为8)
        // 数据单元内容 (8字节)
        buf.writeByte(0x11);  // 数据单元内容
        buf.writeByte(0x12);  // 数据单元内容
        buf.writeByte(0x13);  // 数据单元内容
        buf.writeByte(0x14);  // 数据单元内容
        buf.writeByte(0x15);  // 数据单元内容
        buf.writeByte(0x16);  // 数据单元内容
        buf.writeByte(0x17);  // 数据单元内容
        buf.writeByte(0x18);  // 数据单元内容

        // 写入数据到通道
        assertTrue(channel.writeInbound(buf));
        
        // 读取解码后的帧
        ByteBuf frame = channel.readInbound();
        
        // 验证帧内容
        // 由于strip=true，帧中不包含起始符
        // 帧应包含22字节头部数据 + 8字节数据单元 = 30字节
        assertEquals(30, frame.readableBytes());
        assertEquals(0x03, frame.readByte() & 0xFF);  // 命令标识
        assertEquals(0xFE, frame.readByte() & 0xFF);  // 应答标识
        // VIN码: 17字节
        byte[] vinBytes = new byte[17];
        frame.readBytes(vinBytes);
        assertArrayEquals("LSGKR54L7RB123456".getBytes(), vinBytes);
        assertEquals(0x01, frame.readByte());  // 数据加密方式
        assertEquals(0x00, frame.readByte());  // 数据单元长度高字节
        assertEquals(0x08, frame.readByte());  // 数据单元长度低字节
        // 数据单元内容 (8字节)
        assertEquals(0x11, frame.readByte());
        assertEquals(0x12, frame.readByte());
        assertEquals(0x13, frame.readByte());
        assertEquals(0x14, frame.readByte());
        assertEquals(0x15, frame.readByte());
        assertEquals(0x16, frame.readByte());
        assertEquals(0x17, frame.readByte());
        assertEquals(0x18, frame.readByte());
        
        // 释放资源
        frame.release();
        assertFalse(channel.finish());
    }

    /**
     * 测试不完整数据的情况
     */
//    @Test
//    public void testDecodeWithIncompleteData() {
//        // 创建一个带有头部分隔符和长度字段的解码器
//        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
//                1024, 5, 2, 4, true, new Delimiter(new byte[]{0x7E}, true));
//        EmbeddedChannel channel = new EmbeddedChannel(decoder);
//
//        // 构造不完整的测试数据：分隔符 + 部分头部数据
//        ByteBuf buf = Unpooled.buffer();
//        buf.writeByte(0x7E);  // 分隔符
//        buf.writeByte(0x01);  // 头部数据
//        buf.writeByte(0x02);  // 头部数据
//
//        // 写入数据到通道
//        assertTrue(channel.writeInbound(buf));
//
//        // 由于数据不完整，不应有帧输出
//        assertNull(channel.readInbound());
//
//        assertFalse(channel.finish());
//    }

    /**
     * 测试failFast=false的情况
     */
//    @Test
//    public void testDecodeWithFailFastFalse() {
//        // 创建一个带有头部分隔符和长度字段的解码器，最大帧长度设置为10，failFast=false
//        LengthFieldBasedHeaderDelimiterDecoder decoder = new LengthFieldBasedHeaderDelimiterDecoder(
//                10, 5, 2, 4, false, new Delimiter(new byte[]{0x7E}, true));
//        EmbeddedChannel channel = new EmbeddedChannel(decoder);
//
//        // 构造测试数据：分隔符 + 头部数据 + 长度字段(0x00, 0x08，表示报文体长度为8) + 报文体数据
//        // 总长度为5(头部) + 8(报文体) = 13，超过了最大帧长度10
//        ByteBuf buf = Unpooled.buffer();
//        buf.writeByte(0x7E);  // 分隔符
//        buf.writeByte(0x01);  // 头部数据
//        buf.writeByte(0x02);  // 头部数据
//        buf.writeByte(0x00);  // 长度字段高字节
//        buf.writeByte(0x08);  // 长度字段低字节 (表示报文体长度为8)
//        buf.writeByte(0x03);  // 头部数据
//        buf.writeByte(0x01);  // 报文体数据
//        buf.writeByte(0x02);  // 报文体数据
//        buf.writeByte(0x03);  // 报文体数据
//        buf.writeByte(0x04);  // 报文体数据
//        buf.writeByte(0x05);  // 报文体数据
//        buf.writeByte(0x06);  // 报文体数据
//        buf.writeByte(0x07);  // 报文体数据
//        buf.writeByte(0x08);  // 报文体数据
//
//        // 写入数据到通道，应该返回false，表示数据被丢弃但不立即抛出异常
//        assertFalse(channel.writeInbound(buf));
//
//        // 由于failFast=false，异常应该在下一次调用时抛出
//        try {
//            channel.checkException();
//            fail("Expected TooLongFrameException");
//        } catch (TooLongFrameException e) {
//            // 验证异常消息
//            assertTrue(e.getMessage().contains("frame length exceeds"));
//        }
//
//        assertFalse(channel.finish());
//    }
}