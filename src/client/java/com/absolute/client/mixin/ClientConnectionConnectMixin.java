package com.absolute.client.mixin;

import com.absolute.client.module.impl.misc.ProxyChanger;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.proxy.Socks5ProxyHandler;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.net.InetSocketAddress;

@Mixin(targets = "net.minecraft.network.ClientConnection$1")
public class ClientConnectionConnectMixin {

    @Inject(method = "initChannel(Lio/netty/channel/Channel;)V", at = @At("TAIL"))
    private void injectProxyHandler(Channel channel, CallbackInfo ci) {
        // Proxy aktif mi kontrol et
        if (ProxyChanger.isProxyEnabled && ProxyChanger.currentProxy != null) {
            try {
                String proxyIp = ProxyChanger.currentProxy.ip;
                int proxyPort = ProxyChanger.currentProxy.port;
                
                // Netty pipeline'ın en başına SOCKS5 proxy handler ekle
                ChannelPipeline pipeline = channel.pipeline();
                InetSocketAddress proxyAddress = new InetSocketAddress(proxyIp, proxyPort);
                pipeline.addFirst("socks5-proxy", new Socks5ProxyHandler(proxyAddress));
                
                System.out.println("[AbsoluteClient] Proxy handler eklendi: " + proxyIp + ":" + proxyPort);
            } catch (Exception e) {
                System.err.println("[AbsoluteClient] Proxy ayarlanırken hata: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}
