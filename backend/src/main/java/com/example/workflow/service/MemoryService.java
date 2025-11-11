package com.example.workflow.service;

import com.example.workflow.model.ConversationMemory;
import com.example.workflow.repository.ConversationMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MemoryService {
    
    @Autowired
    private ConversationMemoryRepository memoryRepository;
    
    private static final int MAX_HISTORY = 5;
    
    public void saveConversation(String sessionId, String userMessage, String assistantMessage) {
        ConversationMemory memory = new ConversationMemory();
        memory.setSessionId(sessionId);
        memory.setUserMessage(userMessage);
        memory.setAssistantMessage(assistantMessage);
        memoryRepository.save(memory);
    }
    
    public List<ConversationMemory> getRecentHistory(String sessionId) {
        List<ConversationMemory> all = memoryRepository.findBySessionIdOrderByCreatedAtDesc(sessionId);
        return all.stream().limit(MAX_HISTORY).collect(Collectors.toList());
    }
    
    public String formatHistoryAsContext(String sessionId) {
        List<ConversationMemory> history = getRecentHistory(sessionId);
        StringBuilder context = new StringBuilder();
        
        for (int i = history.size() - 1; i >= 0; i--) {
            ConversationMemory mem = history.get(i);
            context.append("User: ").append(mem.getUserMessage()).append("\n");
            context.append("Assistant: ").append(mem.getAssistantMessage()).append("\n\n");
        }
        
        return context.toString();
    }
}
