package com.example.userprofiling.profiling.lps.components;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.HashMap;
import java.util.Map;

public class ResultInfo {
    
    @JsonProperty("success")
    private boolean success;
    
    @JsonProperty("result")
    private Object result;
    
    @JsonProperty("errorMessage")
    private String errorMessage;
    
    @JsonProperty("errorType")
    private String errorType;
    
    @JsonProperty("productPrice")
    private Double productPrice;
    
    @JsonProperty("productId")
    private Long productId;
    
    @JsonProperty("resultMetadata")
    private Map<String, Object> resultMetadata;
    
    // Default constructor
    public ResultInfo() {
        this.success = true;
        this.resultMetadata = new HashMap<>();
    }
    
    // Constructor with builder
    private ResultInfo(ResultInfoBuilder builder) {
        this.success = builder.success;
        this.result = builder.result;
        this.errorMessage = builder.errorMessage;
        this.errorType = builder.errorType;
        this.productPrice = builder.productPrice;
        this.productId = builder.productId;
        this.resultMetadata = builder.resultMetadata != null ? builder.resultMetadata : new HashMap<>();
    }
    
    // Getters
    public boolean isSuccess() {
        return success;
    }
    
    public Object getResult() {
        return result;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public String getErrorType() {
        return errorType;
    }
    
    public Double getProductPrice() {
        return productPrice;
    }
    
    public Long getProductId() {
        return productId;
    }
    
    public Map<String, Object> getResultMetadata() {
        return resultMetadata;
    }
    
    // Setters
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public void setResult(Object result) {
        this.result = result;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public void setErrorType(String errorType) {
        this.errorType = errorType;
    }
    
    public void setProductPrice(Double productPrice) {
        this.productPrice = productPrice;
    }
    
    public void setProductId(Long productId) {
        this.productId = productId;
    }
    
    public void setResultMetadata(Map<String, Object> resultMetadata) {
        this.resultMetadata = resultMetadata;
    }
    
    public static ResultInfoBuilder builder() {
        return new ResultInfoBuilder();
    }
    
    public static class ResultInfoBuilder {
        private boolean success = true;
        private Object result;
        private String errorMessage;
        private String errorType;
        private Double productPrice;
        private Long productId;
        private Map<String, Object> resultMetadata;
        
        public ResultInfoBuilder success(boolean success) {
            this.success = success;
            return this;
        }
        
        public ResultInfoBuilder result(Object result) {
            this.result = result;
            return this;
        }
        
        public ResultInfoBuilder errorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
            return this;
        }
        
        public ResultInfoBuilder errorType(String errorType) {
            this.errorType = errorType;
            return this;
        }
        
        public ResultInfoBuilder productPrice(Double productPrice) {
            this.productPrice = productPrice;
            return this;
        }
        
        public ResultInfoBuilder productId(Long productId) {
            this.productId = productId;
            return this;
        }
        
        public ResultInfoBuilder resultMetadata(Map<String, Object> resultMetadata) {
            this.resultMetadata = resultMetadata;
            return this;
        }
        
        public ResultInfoBuilder addMetadata(String key, Object value) {
            if (this.resultMetadata == null) {
                this.resultMetadata = new HashMap<>();
            }
            this.resultMetadata.put(key, value);
            return this;
        }
        
        public ResultInfo build() {
            return new ResultInfo(this);
        }
    }
}

