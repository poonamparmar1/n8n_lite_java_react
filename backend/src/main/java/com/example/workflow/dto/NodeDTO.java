package com.example.workflow.dto;

public class NodeDTO {
    private Long id;
    private String type;
    private String label;
    private Integer position;
    private String config;
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    
    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }
    
    public String getConfig() { return config; }
    public void setConfig(String config) { this.config = config; }
}
