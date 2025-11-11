package com.example.workflow.dto;

public class ExecutionRequest {
    private Long workflowId;
    private String input;
    private String sessionId;
    
    // Getters and Setters
    public Long getWorkflowId() { return workflowId; }
    public void setWorkflowId(Long workflowId) { this.workflowId = workflowId; }
    
    public String getInput() { return input; }
    public void setInput(String input) { this.input = input; }
    
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
}
