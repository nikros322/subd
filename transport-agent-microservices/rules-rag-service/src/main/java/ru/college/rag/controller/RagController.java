package ru.college.rag.controller;

import org.springframework.web.bind.annotation.*;
import ru.college.rag.service.Float32VectorStore;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
public class RagController {

    private final Float32VectorStore vectorStore;

    public RagController(Float32VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @GetMapping("/search")
    public List<Float32VectorStore.SearchResult> searchRules(@RequestParam String q) {
        return vectorStore.search(q, 2);
    }
}
