package com.example.workflow.service;

import com.example.workflow.dto.ExecutionResponse;
import com.example.workflow.model.KnowledgeChunk;
import com.example.workflow.model.Node;
import com.example.workflow.model.NodeType;
import com.example.workflow.model.Workflow;
import com.example.workflow.repository.WorkflowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExecutionEngine {
    
    @Autowired
    private WorkflowRepository workflowRepository;
    
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;
    
    @Autowired
    private MemoryService memoryService;
    
    public ExecutionResponse executeWorkflow(Long workflowId, String input, String sessionId) {
        ExecutionResponse response = new ExecutionResponse();
        
        try {
            Workflow workflow = workflowRepository.findById(workflowId).orElse(null);
            if (workflow == null) {
                response.setSuccess(false);
                response.setError("Workflow not found");
                return response;
            }
            
            List<Node> sortedNodes = workflow.getNodes().stream()
                .sorted(Comparator.comparing(Node::getPosition))
                .collect(Collectors.toList());
            
            String currentData = input;
            
            for (Node node : sortedNodes) {
                response.getLogs().add("Executing " + node.getType() + " node: " + node.getLabel());
                currentData = executeNode(node, currentData, sessionId, response);
            }
            
            response.setSuccess(true);
            response.setOutput(currentData);
            
        } catch (Exception e) {
            response.setSuccess(false);
            response.setError(e.getMessage());
            response.getLogs().add("Error: " + e.getMessage());
        }
        
        return response;
    }
    
    private String executeNode(Node node, String input, String sessionId, ExecutionResponse response) {
        switch (node.getType()) {
            case INPUT:
                return executeInputNode(input, response);
            case STORE:
                return executeStoreNode(input, response);
            case RAG:
                return executeRAGNode(input, response);
            case MEMORY:
                return executeMemoryNode(input, sessionId, response);
            case OUTPUT:
                return executeOutputNode(input, response);
            default:
                return input;
        }
    }
    
    private String executeInputNode(String input, ExecutionResponse response) {
        response.getLogs().add("Input received: " + input.substring(0, Math.min(50, input.length())) + "...");
        return input;
    }
    
    private String executeStoreNode(String input, ExecutionResponse response) {
        knowledgeBaseService.storeText(input, "user_upload");
        response.getLogs().add("Text chunked and stored in knowledge base");
        return "Text stored successfully";
    }
    
    private String executeRAGNode(String input, ExecutionResponse response) {
        List<KnowledgeChunk> chunks = knowledgeBaseService.searchChunks(input);
        response.getLogs().add("Retrieved " + chunks.size() + " relevant chunks");
        
        if (chunks.isEmpty()) {
            return "No relevant information found in knowledge base.";
        }
        
        String context = chunks.stream()
            .limit(3)
            .map(KnowledgeChunk::getContent)
            .collect(Collectors.joining("\n\n"));
        
        String answer = generateAnswer(input, context);
        response.getLogs().add("Generated answer based on retrieved context");
        
        return answer;
    }
    
    private String executeMemoryNode(String input, String sessionId, ExecutionResponse response) {
        String history = memoryService.formatHistoryAsContext(sessionId);
        response.getLogs().add("Loaded conversation history");
        
        memoryService.saveConversation(sessionId, "Query", input);
        response.getLogs().add("Saved to conversation memory");
        
        return input;
    }
    
    private String executeOutputNode(String input, ExecutionResponse response) {
        response.getLogs().add("Formatting output");
        return input;
    }
    
    private String generateAnswer(String query, String context) {
        return "Based on the available information:\n\n" +
               "Context: " + context.substring(0, Math.min(200, context.length())) + "...\n\n" +
               "Answer: " + context.substring(0, Math.min(300, context.length())) + "...";
    }
}
