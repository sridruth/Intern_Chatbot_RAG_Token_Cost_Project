package com.example.policybot;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai")
public class AiProperties {
    private String model = "gpt-4o-mini";
    private String apiKey = "";
    private String baseUrl = "https://api.openai.com/v1";
    private int maxInputTokens = 4000;
    private int maxOutputTokens = 500;
    private int maxContextChunks = 5;
    private int maxHistoryTokens = 1200;
    private double inputCostPer1kTokens;
    private double outputCostPer1kTokens;
    private long maxDailyTokensPerUser = 10000;
    private double maxDailyCostPerUser = 0.10;

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public int getMaxInputTokens() { return maxInputTokens; }
    public void setMaxInputTokens(int maxInputTokens) { this.maxInputTokens = maxInputTokens; }
    public int getMaxOutputTokens() { return maxOutputTokens; }
    public void setMaxOutputTokens(int maxOutputTokens) { this.maxOutputTokens = maxOutputTokens; }
    public int getMaxContextChunks() { return maxContextChunks; }
    public void setMaxContextChunks(int maxContextChunks) { this.maxContextChunks = maxContextChunks; }
    public int getMaxHistoryTokens() { return maxHistoryTokens; }
    public void setMaxHistoryTokens(int maxHistoryTokens) { this.maxHistoryTokens = maxHistoryTokens; }
    public double getInputCostPer1kTokens() { return inputCostPer1kTokens; }
    public void setInputCostPer1kTokens(double value) { this.inputCostPer1kTokens = value; }
    public double getOutputCostPer1kTokens() { return outputCostPer1kTokens; }
    public void setOutputCostPer1kTokens(double value) { this.outputCostPer1kTokens = value; }
    public long getMaxDailyTokensPerUser() { return maxDailyTokensPerUser; }
    public void setMaxDailyTokensPerUser(long value) { this.maxDailyTokensPerUser = value; }
    public double getMaxDailyCostPerUser() { return maxDailyCostPerUser; }
    public void setMaxDailyCostPerUser(double value) { this.maxDailyCostPerUser = value; }
    public boolean hasApiKey() { return apiKey != null && !apiKey.isBlank(); }
}
