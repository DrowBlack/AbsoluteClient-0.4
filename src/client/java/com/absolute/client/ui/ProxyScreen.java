package com.absolute.client.ui;

import com.absolute.client.module.ModuleManager;
import com.absolute.client.module.impl.misc.ProxyChanger;
import com.absolute.client.util.network.ProxyConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.net.Proxy;

public class ProxyScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget ipField;
    private TextFieldWidget portField;
    private ButtonWidget toggleButton;

    public ProxyScreen(Screen parent) {
        super(Text.of("Proxy Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        ProxyChanger module = ModuleManager.INSTANCE.getModule(ProxyChanger.class);

        this.ipField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY - 40, 200, 20, Text.of("IP"));
        this.ipField.setMaxLength(255);
        this.ipField.setText(ProxyChanger.currentProxy != null ? ProxyChanger.currentProxy.ip : (module != null ? module.proxyIp.getValue() : "127.0.0.1"));
        this.addDrawableChild(this.ipField);

        this.portField = new TextFieldWidget(this.textRenderer, centerX - 100, centerY - 10, 200, 20, Text.of("Port"));
        this.portField.setMaxLength(5);
        this.portField.setText(ProxyChanger.currentProxy != null ? String.valueOf(ProxyChanger.currentProxy.port) : (module != null ? String.valueOf(module.proxyPort.getValue().intValue()) : "1080"));
        this.addDrawableChild(this.portField);

        this.toggleButton = ButtonWidget.builder(Text.of("Status: " + (ProxyChanger.isProxyEnabled ? "§aON" : "§cOFF")), button -> {
            ProxyChanger.isProxyEnabled = !ProxyChanger.isProxyEnabled;
            saveProxy(module);
            updateButtonText();
        }).dimensions(centerX - 100, centerY + 20, 200, 20).build();
        this.addDrawableChild(this.toggleButton);

        this.addDrawableChild(ButtonWidget.builder(Text.of("Save & Close"), button -> {
            boolean wasEnabled = ProxyChanger.isProxyEnabled;
            saveProxy(module);
            ProxyChanger.isProxyEnabled = wasEnabled;
            this.client.setScreen(this.parent);
        }).dimensions(centerX - 100, centerY + 45, 200, 20).build());
    }

    private void updateButtonText() {
        if (this.toggleButton != null) {
            this.toggleButton.setMessage(Text.of("Status: " + (ProxyChanger.isProxyEnabled ? "§aON" : "§cOFF")));
        }
    }

    private void saveProxy(ProxyChanger module) {
        String ip = this.ipField.getText();
        String portStr = this.portField.getText();
        try {
            int port = Integer.parseInt(portStr);
            ProxyChanger.currentProxy = new ProxyConfig(ip, port, Proxy.Type.SOCKS);
            if (module != null) {
                module.proxyIp.setValue(ip);
                module.proxyPort.setValue((double) port);
                if (ProxyChanger.isProxyEnabled && !module.isEnabled()) {
                    module.toggle();
                } else if (!ProxyChanger.isProxyEnabled && module.isEnabled()) {
                    module.toggle(); 
                }
            }
        } catch (NumberFormatException ignored) {}
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFF);
        
        context.drawTextWithShadow(this.textRenderer, Text.of("Proxy IP:"), this.width / 2 - 100, this.height / 2 - 53, 0xA0A0A0);
        context.drawTextWithShadow(this.textRenderer, Text.of("Proxy Port:"), this.width / 2 - 100, this.height / 2 - 23, 0xA0A0A0);
        
        super.render(context, mouseX, mouseY, delta);
    }
}
