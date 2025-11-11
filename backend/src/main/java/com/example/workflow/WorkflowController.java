package com.example.workflow;

import com.example.workflow.dto.ExecutionRequest;
import com.example.workflow.dto.ExecutionResponse;
import com.example.workflow.dto.WorkflowDTO;
import com.example.workflow.model.KnowledgeChunk;
import com.example.workflow.service.ExecutionEngine;
import com.example.workflow.service.KnowledgeBaseService;
import com.example.workflow.service.WorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class WorkflowController {

    @Autowired
    private WorkflowService workflowService;
    
    @Autowired
    private ExecutionEngine executionEngine;
    
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @GetMapping("/ping")
    public String ping() {
        return "Backend is running";
    }
    
    @GetMapping("/workflows")
    public List<WorkflowDTO> getAllWorkflows() {
        return workflowService.getAllWorkflows();
    }
    
    @GetMapping("/workflows/{id}")
    public WorkflowDTO getWorkflow(@PathVariable Long id) {
        return workflowService.getWorkflowById(id);
    }
    
    @PostMapping("/workflows")
    public WorkflowDTO createWorkflow(@RequestBody WorkflowDTO workflow) {
        return workflowService.createWorkflow(workflow);
    }
    
    @PutMapping("/workflows/{id}")
    public WorkflowDTO updateWorkflow(@PathVariable Long id, @RequestBody WorkflowDTO workflow) {
        return workflowService.updateWorkflow(id, workflow);
    }
    
    @DeleteMapping("/workflows/{id}")
    public void deleteWorkflow(@PathVariable Long id) {
        workflowService.deleteWorkflow(id);
    }
    
    @PostMapping("/execute")
    public ExecutionResponse executeWorkflow(@RequestBody ExecutionRequest request) {
        return executionEngine.executeWorkflow(
            request.getWorkflowId(), 
            request.getInput(), 
            request.getSessionId()
        );
    }
    
    @GetMapping("/knowledge")
    public List<KnowledgeChunk> getKnowledgeBase() {
        return knowledgeBaseService.getAllChunks();
    }
}
