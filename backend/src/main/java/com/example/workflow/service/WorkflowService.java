package com.example.workflow.service;

import com.example.workflow.dto.NodeDTO;
import com.example.workflow.dto.WorkflowDTO;
import com.example.workflow.model.Node;
import com.example.workflow.model.NodeType;
import com.example.workflow.model.Workflow;
import com.example.workflow.repository.WorkflowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkflowService {
    
    @Autowired
    private WorkflowRepository workflowRepository;
    
    public List<WorkflowDTO> getAllWorkflows() {
        return workflowRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    public WorkflowDTO getWorkflowById(Long id) {
        return workflowRepository.findById(id)
            .map(this::convertToDTO)
            .orElse(null);
    }
    
    @Transactional
    public WorkflowDTO createWorkflow(WorkflowDTO dto) {
        Workflow workflow = new Workflow();
        workflow.setName(dto.getName());
        workflow.setDescription(dto.getDescription());
        
        if (dto.getNodes() != null) {
            for (NodeDTO nodeDTO : dto.getNodes()) {
                Node node = new Node();
                node.setType(NodeType.valueOf(nodeDTO.getType()));
                node.setLabel(nodeDTO.getLabel());
                node.setPosition(nodeDTO.getPosition());
                node.setConfig(nodeDTO.getConfig());
                node.setWorkflow(workflow);
                workflow.getNodes().add(node);
            }
        }
        
        Workflow saved = workflowRepository.save(workflow);
        return convertToDTO(saved);
    }
    
    @Transactional
    public WorkflowDTO updateWorkflow(Long id, WorkflowDTO dto) {
        Workflow workflow = workflowRepository.findById(id).orElse(null);
        if (workflow == null) return null;
        
        workflow.setName(dto.getName());
        workflow.setDescription(dto.getDescription());
        workflow.getNodes().clear();
        
        if (dto.getNodes() != null) {
            for (NodeDTO nodeDTO : dto.getNodes()) {
                Node node = new Node();
                node.setType(NodeType.valueOf(nodeDTO.getType()));
                node.setLabel(nodeDTO.getLabel());
                node.setPosition(nodeDTO.getPosition());
                node.setConfig(nodeDTO.getConfig());
                node.setWorkflow(workflow);
                workflow.getNodes().add(node);
            }
        }
        
        Workflow saved = workflowRepository.save(workflow);
        return convertToDTO(saved);
    }
    
    public void deleteWorkflow(Long id) {
        workflowRepository.deleteById(id);
    }
    
    private WorkflowDTO convertToDTO(Workflow workflow) {
        WorkflowDTO dto = new WorkflowDTO();
        dto.setId(workflow.getId());
        dto.setName(workflow.getName());
        dto.setDescription(workflow.getDescription());
        
        List<NodeDTO> nodeDTOs = workflow.getNodes().stream()
            .map(this::convertNodeToDTO)
            .collect(Collectors.toList());
        dto.setNodes(nodeDTOs);
        
        return dto;
    }
    
    private NodeDTO convertNodeToDTO(Node node) {
        NodeDTO dto = new NodeDTO();
        dto.setId(node.getId());
        dto.setType(node.getType().name());
        dto.setLabel(node.getLabel());
        dto.setPosition(node.getPosition());
        dto.setConfig(node.getConfig());
        return dto;
    }
}
