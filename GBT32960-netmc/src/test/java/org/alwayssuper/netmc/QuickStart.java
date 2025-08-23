package org.alwayssuper.netmc;

import org.alwayssuper.netmc.codec.MyMessageDecoder;
import org.alwayssuper.netmc.codec.MyMessageEncoder;
import org.alwayssuper.netmc.endpoint.MyHandlerInterceptor;
import org.alwayssuper.netmc.core.DefaultHandlerMapping;
import org.alwayssuper.netmc.handler.DispatcherHandler;
import org.alwayssuper.netmc.session.SessionManager;

import java.nio.charset.StandardCharsets;

/**
 * @author yezhihao
 * https://gitee.com/yezhihao/jt808-server
 */
public class QuickStart {

    public static final int port = 7611;

    public static void main(String[] args) {
        DispatcherHandler.STOPWATCH = true;

        Server udpServer = new NettyConfig.Builder()
                .setPort(port)
//                .setThreadGroup(0, 1)
                .setDelimiters(new byte[][]{"|".getBytes(StandardCharsets.UTF_8)})
                .setDecoder(new MyMessageDecoder())
                .setEncoder(new MyMessageEncoder())
                .setHandlerMapping(new DefaultHandlerMapping("io.github.yezhihao.netmc.endpoint"))
                .setHandlerInterceptor(new MyHandlerInterceptor())
                .setSessionManager(new SessionManager())
                .setEnableUDP(true)
                .build();
        udpServer.start();

        Server tcpServer = new NettyConfig.Builder()
                .setPort(port)
                .setMaxFrameLength(2048)
                .setDelimiters(new byte[][]{"|".getBytes(StandardCharsets.UTF_8)})
                .setDecoder(new MyMessageDecoder())
                .setEncoder(new MyMessageEncoder())
                .setHandlerMapping(new DefaultHandlerMapping("io.github.yezhihao.netmc.endpoint"))
                .setHandlerInterceptor(new MyHandlerInterceptor())
                .setSessionManager(new SessionManager())
                .build();
        tcpServer.start();
    }
}