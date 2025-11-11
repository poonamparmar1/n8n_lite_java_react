package com.example.workflow.service;

import com.example.workflow.model.KnowledgeChunk;
import com.example.workflow.repository.KnowledgeChunkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeBaseService {
    
    @Autowired
    private KnowledgeChunkRepository chunkRepository;
    
    @Autowired
    private TextChunker textChunker;
    
    @Transactional
    public void storeText(String text, String source) {
        List<String> chunks = textChunker.chunkText(text);
        
        for (int i = 0; i < chunks.size(); i++) {
            KnowledgeChunk chunk = new KnowledgeChunk();
            chunk.setContent(chunks.get(i));
            chunk.setSource(source);
            chunk.setChunkIndex(i);
            chunkRepository.save(chunk);
        }
    }
    
    public List<KnowledgeChunk> searchChunks(String query) {
        return chunkRepository.searchByKeyword(query);
    }
    
    public List<KnowledgeChunk> getAllChunks() {
        return chunkRepository.findAll();
    }
}
