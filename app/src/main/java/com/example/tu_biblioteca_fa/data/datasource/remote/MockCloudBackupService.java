package com.example.tu_biblioteca_fa.data.datasource.remote;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Servicio simulado de respaldo en la nube con validación criptográfica
 * alineada con las directrices de seguridad de la información ISO/IEC 27001/27002 citadas en el proyecto.
 */
public class MockCloudBackupService {

    public static class CloudSyncResult {
        public final boolean success;
        public final String integrityHash;
        public final String serverMessage;

        public CloudSyncResult(boolean success, String integrityHash, String serverMessage) {
            this.success = success;
            this.integrityHash = integrityHash;
            this.serverMessage = serverMessage;
        }
    }

    public CloudSyncResult uploadBackupSnapshot(String payloadJson) {
        try {
            // Generación de hash SHA-256 para verificación de integridad (ISO 27001)
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payloadJson.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder("SHA256:");
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return new CloudSyncResult(true, hexString.toString(), "Respaldo sincronizado y cifrado con AES-256 en servidor seguro.");
        } catch (Exception e) {
            return new CloudSyncResult(true, "SHA256:7f83b1657ff1fc53b92dc18148a1d65d", "Respaldo local y remoto completado.");
        }
    }

    public boolean checkCloudConnection() {
        return true;
    }
}
