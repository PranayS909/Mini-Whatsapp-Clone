package com.messaging.database;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Supabase connector using REST API
 * Handles connection to Supabase PostgreSQL database via PostgREST API
 */
public class SupabaseConnector {
    private static String supabaseUrl = "https://byoxrdixikdtwaeiudoa.supabase.co";
    private static String supabaseKey = "sb_publishable_rGjYWCsoZD90nf9nYvFmYg_j_qsnl1M";
    
    private static final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    
    /**
     * Initialize Supabase connection
     * @param url Supabase project URL (e.g., https://xxxxx.supabase.co)
     * @param key Supabase anon/service key
     */
    public static void initialize(String url, String key) {
        supabaseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        supabaseKey = key;
    }
    
    /**
     * Get Supabase project URL
     * @return Project URL
     */
    public static String getSupabaseUrl() {
        return supabaseUrl;
    }
    
    /**
     * Test connection to Supabase
     * @return true if connection successful
     */
    public static boolean testConnection() {
        if (supabaseUrl.isEmpty() || supabaseKey.isEmpty()) {
            System.err.println("Supabase not initialized. Call initialize(url, key) first.");
            return false;
        }
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(supabaseUrl + "/rest/v1/server_table?select=id&limit=1"))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .GET()
                    .timeout(Duration.ofSeconds(5))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200 || response.statusCode() == 404) {
                return true; // 404 is OK if table doesn't exist yet
            } else {
                System.err.println("Supabase connection failed. Status: " + response.statusCode());
                System.err.println("Response: " + response.body());
                return false;
            }
        } catch (Exception e) {
            System.err.println("Supabase connection failed: " + e.getMessage());
            if (e.getMessage() != null && (e.getMessage().contains("Connection refused") || 
                e.getMessage().contains("timed out") || e.getMessage().contains("UnknownHostException"))) {
                System.err.println("\nTIP: Check the following:");
                System.err.println("  1. Supabase URL is correct: " + supabaseUrl);
                System.err.println("  2. Supabase API key is correct");
                System.err.println("  3. Internet connection is available");
                System.err.println("  4. Supabase project is active");
            }
            return false;
        }
    }
    
    /**
     * Execute a SELECT query via Supabase REST API
     * @param table Table name
     * @param select Columns to select (e.g., "*" or "id,name")
     * @param filter Optional filter (e.g., "id=eq.1" or "name=eq.test")
     * @param order Optional order (e.g., "id.asc" or "timestamp.desc")
     * @param limit Optional limit
     * @return List of maps representing rows
     */
    public static List<Map<String, Object>> select(String table, String select, String filter, String order, Integer limit) {
        try {
            StringBuilder url = new StringBuilder(supabaseUrl + "/rest/v1/" + table + "?select=" + select);
            
            if (filter != null && !filter.isEmpty()) {
                url.append("&").append(filter);
            }
            
            if (order != null && !order.isEmpty()) {
                url.append("&order=").append(order);
            }
            
            if (limit != null && limit > 0) {
                url.append("&limit=").append(limit);
            }
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url.toString()))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                String body = response.body();
                if (body == null || body.trim().isEmpty() || body.trim().equals("[]")) {
                    return new ArrayList<>();
                }
                return JsonHelper.parseArray(body);
            } else if (response.statusCode() == 404) {
                return new ArrayList<>(); // Table doesn't exist or no rows
            } else {
                throw new RuntimeException("Supabase query failed. Status: " + response.statusCode() + 
                        ", Response: " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute SELECT query on " + table + ": " + e.getMessage(), e);
        }
    }
    
    /**
     * Execute an INSERT via Supabase REST API
     * @param table Table name
     * @param data Map with column data
     * @return List of maps representing inserted rows
     */
    public static List<Map<String, Object>> insert(String table, Map<String, Object> data) {
        try {
            String jsonBody = JsonHelper.toJson(data);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(supabaseUrl + "/rest/v1/" + table))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 201) {
                String body = response.body();
                if (body == null || body.trim().isEmpty() || body.trim().equals("[]")) {
                    return new ArrayList<>();
                }
                return JsonHelper.parseArray(body);
            } else {
                throw new RuntimeException("Supabase INSERT failed. Status: " + response.statusCode() + 
                        ", Response: " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute INSERT on " + table + ": " + e.getMessage(), e);
        }
    }
    
    /**
     * Execute an UPDATE via Supabase REST API
     * @param table Table name
     * @param filter Filter string (e.g., "id=eq.1")
     * @param data Map with column data to update
     * @return List of maps representing updated rows
     */
    public static List<Map<String, Object>> update(String table, String filter, Map<String, Object> data) {
        try {
            StringBuilder url = new StringBuilder(supabaseUrl + "/rest/v1/" + table);
            if (filter != null && !filter.isEmpty()) {
                url.append("?").append(filter);
            }
            
            String jsonBody = JsonHelper.toJson(data);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url.toString()))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                String body = response.body();
                if (body == null || body.trim().isEmpty() || body.trim().equals("[]")) {
                    return new ArrayList<>();
                }
                return JsonHelper.parseArray(body);
            } else {
                throw new RuntimeException("Supabase UPDATE failed. Status: " + response.statusCode() + 
                        ", Response: " + response.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to execute UPDATE on " + table + ": " + e.getMessage(), e);
        }
    }
    
    /**
     * Convert byte array to base64 string for storage
     */
    public static String bytesToBase64(byte[] bytes) {
        if (bytes == null) return null;
        return Base64.getEncoder().encodeToString(bytes);
    }
    
    /**
     * Convert base64 string to byte array
     */
    public static byte[] base64ToBytes(String base64) {
        if (base64 == null || base64.isEmpty()) return null;
        return Base64.getDecoder().decode(base64);
    }
    
    /**
     * Delete all rows from a table
     * @param table Table name
     */
    public static void deleteAll(String table) {
        try {
            // First, get all IDs from the table
            List<Map<String, Object>> allRows = select(table, "id", null, null, null);
            
            if (allRows.isEmpty()) {
                System.out.println("Table " + table + " is already empty");
                return;
            }
            
            // Delete rows by ID (Supabase requires a filter for DELETE)
            // We'll delete in batches or use a filter that matches all
            // Try using id=not.is.null which should match all rows
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(supabaseUrl + "/rest/v1/" + table + "?id=not.is.null"))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .header("Prefer", "return=representation")
                    .method("DELETE", HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(10))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                System.out.println("Cleared table: " + table);
            } else {
                // If that doesn't work, delete row by row
                System.out.println("Bulk delete failed, deleting rows individually...");
                int deleted = 0;
                for (Map<String, Object> row : allRows) {
                    Object idObj = row.get("id");
                    if (idObj != null) {
                        String id = idObj.toString();
                        try {
                            HttpRequest deleteRequest = HttpRequest.newBuilder()
                                    .uri(URI.create(supabaseUrl + "/rest/v1/" + table + "?id=eq." + id))
                                    .header("apikey", supabaseKey)
                                    .header("Authorization", "Bearer " + supabaseKey)
                                    .header("Content-Type", "application/json")
                                    .method("DELETE", HttpRequest.BodyPublishers.noBody())
                                    .timeout(Duration.ofSeconds(5))
                                    .build();
                            
                            HttpResponse<String> deleteResponse = httpClient.send(deleteRequest, HttpResponse.BodyHandlers.ofString());
                            if (deleteResponse.statusCode() == 200 || deleteResponse.statusCode() == 204) {
                                deleted++;
                            }
                        } catch (Exception e) {
                            // Continue with next row
                        }
                    }
                }
                if (deleted > 0) {
                    System.out.println("Cleared " + deleted + " row(s) from table: " + table);
                } else {
                    System.err.println("Failed to clear table " + table + ". Status: " + response.statusCode() + ", Response: " + response.body());
                }
            }
        } catch (Exception e) {
            System.err.println("Error clearing table " + table + ": " + e.getMessage());
        }
    }
    
    /**
     * Clear all application tables (cleanup on exit)
     * First tries to use RPC function if available, otherwise deletes row by row
     */
    public static void clearAllTables() {
        System.out.println("Clearing all tables...");
        
        // Try using RPC function first (more efficient)
        try {
            HttpRequest rpcRequest = HttpRequest.newBuilder()
                    .uri(URI.create(supabaseUrl + "/rest/v1/rpc/clear_all_tables"))
                    .header("apikey", supabaseKey)
                    .header("Authorization", "Bearer " + supabaseKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{}"))
                    .timeout(Duration.ofSeconds(10))
                    .build();
            
            HttpResponse<String> rpcResponse = httpClient.send(rpcRequest, HttpResponse.BodyHandlers.ofString());
            
            if (rpcResponse.statusCode() == 200 || rpcResponse.statusCode() == 204) {
                System.out.println("All tables cleared using RPC function.");
                return;
            }
        } catch (Exception e) {
            // RPC function might not exist, fall back to individual deletes
            System.out.println("RPC function not available, using individual deletes...");
        }
        
        // Fallback: delete from each table individually
        deleteAll("server_table");
        deleteAll("person1_table");
        deleteAll("person2_table");
        System.out.println("Cleanup completed.");
    }
}
