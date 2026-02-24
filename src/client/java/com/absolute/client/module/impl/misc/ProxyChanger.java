package com.absolute.client.module.impl.misc;

import com.absolute.client.module.Category;
import com.absolute.client.module.Module;
import com.absolute.client.settings.NumberSetting;
// NOT: Eğer StringSetting (Metin kutusu ayarı) sınıfın yoksa onu yazmamız gerekecek.
import com.absolute.client.settings.StringSetting; 
import com.absolute.client.util.network.ProxyConfig;

import java.net.Proxy;

public class ProxyChanger extends Module {
    
    // Kullanıcının ClickGUI'den gireceği ayarlar
    public final StringSetting proxyIp = new StringSetting("Proxy IP", "127.0.0.1");
    public final NumberSetting proxyPort = new NumberSetting("Proxy Port", 1080.0, 1.0, 65535.0, 1.0);

    public static ProxyConfig currentProxy = null;
    public static boolean isProxyEnabled = false;

    public ProxyChanger() {
        super("ProxyChanger", "Bağlantıyı SOCKS5 proxy üzerinden yönlendirir.", Category.MISC, 0);
        
        // Ayarları ClickGUI'ye ekle
        addSetting(proxyIp);
        addSetting(proxyPort); 
    }

    @Override
    public void onEnable() {
        isProxyEnabled = true;
        
        // Modül açıldığında, GUI'deki değerleri al ve aktif proxy olarak kaydet
        String ip = proxyIp.getValue();
        int port = proxyPort.getValue().intValue();
        
        currentProxy = new ProxyConfig(ip, port, Proxy.Type.SOCKS);
        
        // İstersen buraya bir chat mesajı ekleyebilirsin:
        // System.out.println("[AbsoluteClient] Proxy Aktif: " + ip + ":" + port);
    }

    @Override
    public void onDisable() {
        isProxyEnabled = false;
        currentProxy = null;
        // Proxy kapatıldığında sistem değişkenlerini temizle
        System.clearProperty("socksProxyHost");
        System.clearProperty("socksProxyPort");
    }

    public static Proxy getSelectedProxy() {
        if (isProxyEnabled && currentProxy != null) {
            try {
                return currentProxy.toJavaProxy();
            } catch (Exception e) {
                return Proxy.NO_PROXY;
            }
        }
        return Proxy.NO_PROXY;
    }
}