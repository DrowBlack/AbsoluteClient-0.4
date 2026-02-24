package com.absolute.client.util.network;

import java.net.InetSocketAddress;
import java.net.Proxy;

public class ProxyConfig {
    public String ip;
    public int port;
    public Proxy.Type type;

    public ProxyConfig(String ip, int port, Proxy.Type type) {
        this.ip = ip;
        this.port = port;
        this.type = type;
    }

    public Proxy toJavaProxy() {
        return new Proxy(type, new InetSocketAddress(ip, port));
    }
}