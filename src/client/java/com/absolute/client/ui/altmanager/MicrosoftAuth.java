package com.absolute.client.ui.altmanager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class MicrosoftAuth {
    private static final String CLIENT_ID = "00000000402b5328";
    private static final String REDIRECT_URI = "https://login.live.com/oauth20_desktop.srf";
    private static final String SCOPE = "XboxLive.signin offline_access";
    
    public static class AuthResult {
        public String username;
        public UUID uuid;
        public String accessToken;
        public boolean success;
        public String error;
        
        public AuthResult(boolean success, String error) {
            this.success = success;
            this.error = error;
        }
    }
    
    public static String getAuthUrl() {
        return "https://login.live.com/oauth20_authorize.srf" +
               "?client_id=" + CLIENT_ID +
               "&response_type=code" +
               "&redirect_uri=" + REDIRECT_URI +
               "&scope=" + SCOPE.replace(" ", "%20");
    }
    
    public static AuthResult authenticate(String authCode) {
        try {
            // Step 1: Get Microsoft access token
            String msAccessToken = getMicrosoftToken(authCode);
            if (msAccessToken == null) {
                return new AuthResult(false, "Failed to get Microsoft token");
            }
            
            // Step 2: Authenticate with Xbox Live
            String xblToken = authenticateXboxLive(msAccessToken);
            if (xblToken == null) {
                return new AuthResult(false, "Failed to authenticate with Xbox Live");
            }
            
            // Step 3: Get XSTS token
            XSTSResponse xstsResponse = getXSTSToken(xblToken);
            if (xstsResponse == null) {
                return new AuthResult(false, "Failed to get XSTS token");
            }
            
            // Step 4: Authenticate with Minecraft
            String mcAccessToken = authenticateMinecraft(xstsResponse.token, xstsResponse.uhs);
            if (mcAccessToken == null) {
                return new AuthResult(false, "Failed to authenticate with Minecraft");
            }
            
            // Step 5: Get profile
            return getMinecraftProfile(mcAccessToken);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new AuthResult(false, "Authentication error: " + e.getMessage());
        }
    }
    
    private static String getMicrosoftToken(String authCode) throws Exception {
        URL url = new URL("https://login.live.com/oauth20_token.srf");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);
        
        String data = "client_id=" + CLIENT_ID +
                     "&code=" + authCode +
                     "&grant_type=authorization_code" +
                     "&redirect_uri=" + REDIRECT_URI;
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(data.getBytes(StandardCharsets.UTF_8));
        }
        
        if (conn.getResponseCode() != 200) return null;
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();
        return json.get("access_token").getAsString();
    }
    
    private static String authenticateXboxLive(String msAccessToken) throws Exception {
        URL url = new URL("https://user.auth.xboxlive.com/user/authenticate");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        String json = "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\"," +
                     "\"RpsTicket\":\"d=" + msAccessToken + "\"},\"RelyingParty\":\"http://auth.xboxlive.com\"," +
                     "\"TokenType\":\"JWT\"}";
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        
        if (conn.getResponseCode() != 200) return null;
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JsonObject jsonObj = JsonParser.parseString(response.toString()).getAsJsonObject();
        return jsonObj.get("Token").getAsString();
    }
    
    private static class XSTSResponse {
        String token;
        String uhs;
    }
    
    private static XSTSResponse getXSTSToken(String xblToken) throws Exception {
        URL url = new URL("https://xsts.auth.xboxlive.com/xsts/authorize");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        String json = "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"" + xblToken + "\"]}," +
                     "\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}";
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        
        if (conn.getResponseCode() != 200) return null;
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JsonObject jsonObj = JsonParser.parseString(response.toString()).getAsJsonObject();
        XSTSResponse result = new XSTSResponse();
        result.token = jsonObj.get("Token").getAsString();
        result.uhs = jsonObj.getAsJsonObject("DisplayClaims")
                           .getAsJsonArray("xui").get(0).getAsJsonObject()
                           .get("uhs").getAsString();
        return result;
    }
    
    private static String authenticateMinecraft(String xstsToken, String uhs) throws Exception {
        URL url = new URL("https://api.minecraftservices.com/authentication/login_with_xbox");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        
        String json = "{\"identityToken\":\"XBL3.0 x=" + uhs + ";" + xstsToken + "\"}";
        
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        
        if (conn.getResponseCode() != 200) return null;
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JsonObject jsonObj = JsonParser.parseString(response.toString()).getAsJsonObject();
        return jsonObj.get("access_token").getAsString();
    }
    
    private static AuthResult getMinecraftProfile(String mcAccessToken) throws Exception {
        URL url = new URL("https://api.minecraftservices.com/minecraft/profile");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Authorization", "Bearer " + mcAccessToken);
        
        if (conn.getResponseCode() != 200) {
            return new AuthResult(false, "Failed to get Minecraft profile");
        }
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        
        JsonObject jsonObj = JsonParser.parseString(response.toString()).getAsJsonObject();
        
        AuthResult result = new AuthResult(true, null);
        result.username = jsonObj.get("name").getAsString();
        result.uuid = UUID.fromString(jsonObj.get("id").getAsString()
            .replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
        result.accessToken = mcAccessToken;
        
        return result;
    }
}
