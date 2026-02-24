package com.absolute.client.command.impl;

import com.absolute.client.command.Command;
import com.absolute.client.module.impl.misc.ProxyChanger;
import com.absolute.client.util.network.ProxyConfig;
import java.net.Proxy;

public class ProxyCommand extends Command {

    public ProxyCommand() {
        super("proxy", "Hızlıca SOCKS5 proxy değiştirir. (Kullanım: proxy <ip> <port> veya proxy off)");
    }

    @Override
    public void execute(String[] args) {
        // Eğer hiçbir argüman girilmediyse kullanım şeklini göster
        if (args.length == 0) {
            print("Kullanım: proxy <ip> <port> veya proxy off");
            return;
        }

        // proxy off
        if (args.length == 1 && args[0].equalsIgnoreCase("off")) {
            ProxyChanger.isProxyEnabled = false;
            ProxyChanger.currentProxy = null;
            
            // Java'nın SOCKS ayarlarını temizle
            System.clearProperty("socksProxyHost");
            System.clearProperty("socksProxyPort");
            
            print("Proxy kapatıldı! Normal bağlantıya (Kendi IP'niz) geçildi.");
            return;
        }

        // proxy <ip> <port>
        if (args.length == 2) {
            String ip = args[0];
            try {
                int port = Integer.parseInt(args[1]);
                
                // Proxy bilgilerini modüle kaydet ve aktif et
                ProxyChanger.currentProxy = new ProxyConfig(ip, port, Proxy.Type.SOCKS);
                ProxyChanger.isProxyEnabled = true;
                
                // Java'nın arka plandaki tüm ağ trafiğini bu proxy'ye yönlendir
                System.setProperty("socksProxyHost", ip);
                System.setProperty("socksProxyPort", String.valueOf(port));
                
                print("Proxy aktif edildi: " + ip + ":" + port);
                print("Çok Oyunculu ekranından sunucuya bağlanabilirsiniz.");
            } catch (NumberFormatException e) {
                print("Hata: Geçersiz port numarası girdiniz! (Sadece sayı olmalıdır)");
            }
        } else {
            print("Kullanım: proxy <ip> <port> veya proxy off");
        }
    }
}