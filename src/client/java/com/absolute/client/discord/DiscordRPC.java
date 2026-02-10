package com.absolute.client.discord;

import com.google.gson.JsonObject;
import java.io.*;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class DiscordRPC {
    // IMPORTANT: Replace with your Discord Application ID from https://discord.com/developers/applications
    private static final String APPLICATION_ID = "1234567890123456789";
    
    private static RandomAccessFile pipe;
    private static boolean connected = false;
    private static long startTime;
    
    public static void init() {
        try {
            String pipePath = getPipePath();
            if (pipePath == null) {
                System.err.println("Discord RPC: Could not find pipe path");
                return;
            }
            
            // Try to connect to Discord IPC
            File pipeFile = new File(pipePath);
            if (!pipeFile.exists()) {
                System.err.println("Discord RPC: Discord is not running");
                return;
            }
            
            pipe = new RandomAccessFile(pipeFile, "rw");
            
            // Handshake
            JsonObject handshake = new JsonObject();
            handshake.addProperty("v", 1);
            handshake.addProperty("client_id", APPLICATION_ID);
            
            sendFrame(0, handshake.toString());
            
            // Read response
            readFrame();
            
            connected = true;
            startTime = System.currentTimeMillis();
            System.out.println("Discord RPC: Connected successfully");
            
        } catch (Exception e) {
            System.err.println("Discord RPC: Failed to connect - " + e.getMessage());
            connected = false;
        }
    }
    
    public static void updatePresence(String details, String state, String largeImage, String largeText) {
        if (!connected || pipe == null) return;
        
        try {
            JsonObject activity = new JsonObject();
            
            if (details != null) activity.addProperty("details", details);
            if (state != null) activity.addProperty("state", state);
            
            JsonObject timestamps = new JsonObject();
            timestamps.addProperty("start", startTime / 1000);
            activity.add("timestamps", timestamps);
            
            JsonObject assets = new JsonObject();
            if (largeImage != null) assets.addProperty("large_image", largeImage);
            if (largeText != null) assets.addProperty("large_text", largeText);
            activity.add("assets", assets);
            
            JsonObject args = new JsonObject();
            args.addProperty("pid", ProcessHandle.current().pid());
            args.add("activity", activity);
            
            JsonObject frame = new JsonObject();
            frame.addProperty("cmd", "SET_ACTIVITY");
            frame.add("args", args);
            frame.addProperty("nonce", UUID.randomUUID().toString());
            
            sendFrame(1, frame.toString());
            
        } catch (Exception e) {
            System.err.println("Discord RPC: Failed to update presence - " + e.getMessage());
            connected = false;
        }
    }
    
    public static void shutdown() {
        try {
            if (pipe != null) {
                pipe.close();
            }
            connected = false;
            System.out.println("Discord RPC: Disconnected");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void sendFrame(int opcode, String data) throws IOException {
        byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.allocate(8 + dataBytes.length);
        buffer.order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(opcode);
        buffer.putInt(dataBytes.length);
        buffer.put(dataBytes);
        
        pipe.write(buffer.array());
    }
    
    private static String readFrame() throws IOException {
        byte[] header = new byte[8];
        pipe.readFully(header);
        
        ByteBuffer headerBuffer = ByteBuffer.wrap(header);
        headerBuffer.order(ByteOrder.LITTLE_ENDIAN);
        
        int opcode = headerBuffer.getInt();
        int length = headerBuffer.getInt();
        
        byte[] data = new byte[length];
        pipe.readFully(data);
        
        return new String(data, StandardCharsets.UTF_8);
    }
    
    private static String getPipePath() {
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("win")) {
            // Windows: Try all possible pipe numbers
            for (int i = 0; i < 10; i++) {
                String path = "\\\\.\\pipe\\discord-ipc-" + i;
                File file = new File(path);
                if (file.exists()) {
                    return path;
                }
            }
        } else {
            // Unix/Linux/Mac
            String[] envPaths = {
                System.getenv("XDG_RUNTIME_DIR"),
                System.getenv("TMPDIR"),
                System.getenv("TMP"),
                System.getenv("TEMP"),
                "/tmp"
            };
            
            for (String envPath : envPaths) {
                if (envPath != null) {
                    for (int i = 0; i < 10; i++) {
                        String path = envPath + "/discord-ipc-" + i;
                        File file = new File(path);
                        if (file.exists()) {
                            return path;
                        }
                    }
                }
            }
        }
        
        return null;
    }
    
    public static boolean isConnected() {
        return connected;
    }
}
