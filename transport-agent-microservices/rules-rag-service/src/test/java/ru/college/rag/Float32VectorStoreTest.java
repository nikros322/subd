package ru.college.rag;

import org.junit.jupiter.api.Test;
import ru.college.rag.service.Float32VectorStore;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Float32VectorStoreTest {

    @Test
    void shouldFindTransferRuleUsingFloat32Embedding() {
        Float32VectorStore store = new Float32VectorStore();
        List<Float32VectorStore.SearchResult> results = store.search("сломался автобус можно ли пересесть по билету", 1);

        assertFalse(results.isEmpty());
        assertEquals("RULE-4.2", results.get(0).ruleId());
        assertTrue(results.get(0).similarityScore() > 0.2f);
    }
}
