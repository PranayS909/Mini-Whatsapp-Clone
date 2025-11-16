package com.messaging.message;

import com.messaging.crypto.CaesarCipher;
import com.messaging.database.SupabaseConnector;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for storing and retrieving encrypted messages using Caesar cipher
 * Uses Supabase for data storage
 */
public class MessageController {
    
    /**
     * Send an encrypted message
     * @param senderName Sender's name
     * @param receiverName Receiver's name
     * @param senderTable Table name for sender (e.g., "person1_table")
     * @param receiverTable Table name for receiver (e.g., "person2_table")
     * @param message Plain text message
     */
    public static void sendMessage(String senderName, String receiverName, String senderTable, String receiverTable, String message) {
        try {
            // Encrypt message using Caesar cipher with fixed shift
            String encryptedMessage = CaesarCipher.encrypt(message, CaesarCipher.SHIFT);
            
            // Store in sender's table
            Map<String, Object> senderData = new HashMap<>();
            senderData.put("sender_id", senderName);
            senderData.put("receiver_id", receiverName);
            senderData.put("encrypted_message", encryptedMessage);
            SupabaseConnector.insert(senderTable, senderData);
            
            // Also store in receiver's table for message history
            Map<String, Object> receiverData = new HashMap<>();
            receiverData.put("sender_id", senderName);
            receiverData.put("receiver_id", receiverName);
            receiverData.put("encrypted_message", encryptedMessage);
            SupabaseConnector.insert(receiverTable, receiverData);
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to send message", e);
        }
    }
    
    /**
     * Get all messages for a user (decrypted)
     * @param tableName Table name (e.g., "person1_table" or "person2_table")
     * @param currentUserName Current user's name (for display)
     * @return List of Message objects
     */
    public static List<Message> getMessages(String tableName, String currentUserName) {
        List<Message> messages = new ArrayList<>();
        
        try {
            // Retrieve all messages
            List<Map<String, Object>> rows = SupabaseConnector.select(
                tableName,
                "sender_id,receiver_id,encrypted_message,timestamp",
                "encrypted_message=not.is.null",
                "timestamp.asc",
                null
            );
            
            for (Map<String, Object> row : rows) {
                String senderId = (String) row.get("sender_id");
                String receiverId = (String) row.get("receiver_id");
                Object encryptedObj = row.get("encrypted_message");
                Timestamp timestamp = null;
                
                // Parse timestamp
                Object tsObj = row.get("timestamp");
                if (tsObj != null) {
                    if (tsObj instanceof String) {
                        try {
                            timestamp = Timestamp.valueOf((String) tsObj);
                        } catch (Exception e) {
                            timestamp = new Timestamp(System.currentTimeMillis());
                        }
                    } else if (tsObj instanceof Number) {
                        timestamp = new Timestamp(((Number) tsObj).longValue());
                    }
                }
                
                if (encryptedObj != null) {
                    String encryptedMessage = encryptedObj.toString();
                    String decryptedMessage = CaesarCipher.decrypt(encryptedMessage, CaesarCipher.SHIFT);
                    
                    // Use current time if timestamp is null
                    if (timestamp == null) {
                        timestamp = new Timestamp(System.currentTimeMillis());
                    }
                    
                    messages.add(new Message(senderId, receiverId, decryptedMessage, timestamp));
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to get messages from " + tableName, e);
        }
        
        return messages;
    }
    
    /**
     * Message data class
     */
    public static class Message {
        private String senderId;
        private String receiverId;
        private String content;
        private Timestamp timestamp;
        
        public Message(String senderId, String receiverId, String content, Timestamp timestamp) {
            this.senderId = senderId;
            this.receiverId = receiverId;
            this.content = content;
            this.timestamp = timestamp;
        }
        
        public String getSenderId() { return senderId; }
        public String getReceiverId() { return receiverId; }
        public String getContent() { return content; }
        public Timestamp getTimestamp() { return timestamp; }
        
        @Override
        public String toString() {
            return String.format("[%s] %s -> %s: %s", 
                timestamp.toString().substring(11, 19), 
                senderId, receiverId, content);
        }
    }
}
