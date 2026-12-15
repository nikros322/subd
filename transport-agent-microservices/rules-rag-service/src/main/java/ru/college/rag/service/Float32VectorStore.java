package ru.college.rag.service;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Векторное хранилище регламента на базе 32-мерных эмбеддингов типа float[] (Float32).
 */
@Service
public class Float32VectorStore {

    public static final int VECTOR_DIM = 32;

    public record RuleChunk(String ruleId, String title, String content, float[] embedding) {}
    public record SearchResult(String ruleId, String title, String content, float similarityScore) {}

    private final List<RuleChunk> documents;

    public Float32VectorStore() {
        this.documents = List.of(
                createChunk("RULE-4.2", "Пересадка при поломке или задержке автобуса",
                        "Если автобус сошёл с линии из-за технической неисправности или задерживается более чем на 20 минут, пассажир имеет право продолжить поездку на следующем автобусе того же маршрута без повторной оплаты билета."),
                createChunk("RULE-2.1", "Провоз багажа и ручной клади",
                        "Бесплатно разрешается провозить ручную кладь, сумма измерений которой (длина + ширина + высота) не превышает 120 см. Крупный багаж оплачивается отдельным багажным билетом."),
                createChunk("RULE-3.5", "Провоз домашних животных",
                        "Мелкие домашние животные перевозятся бесплатно в специальных переносках. Собаки крупных пород допускаются только в наморднике и на коротком поводке на задней площадке."),
                createChunk("RULE-5.1", "Возврат средств за несостоявшийся рейс",
                        "При отмене рейса по вине перевозчика возврат полной стоимости проезда оформляется в течение 3 рабочих дней через кассу или личный кабинет по номеру билета.")
        );
    }

    private RuleChunk createChunk(String id, String title, String content) {
        return new RuleChunk(id, title, content, embedFloat32(title + " " + content));
    }

    /**
     * Детерминированный генератор 32-мерного вектора float[] (Float32) по триграммам текста.
     * В продакшене заменяется вызовом embedding-модели, возвращающей float[32] / float[768].
     */
    public float[] embedFloat32(String text) {
        float[] vector = new float[VECTOR_DIM];
        String normalized = text.toLowerCase(Locale.ROOT).replaceAll("[^а-яa-z0-9 ]", " ");
        String[] words = normalized.split("\\s+");

        for (String word : words) {
            if (word.length() < 3) continue;
            // Берем стем (первые 4-5 символов) для устойчивости к окончаниям
            String stem = word.length() > 5 ? word.substring(0, 5) : word;
            byte[] bytes = stem.getBytes(StandardCharsets.UTF_8);
            int hash = 0;
            for (byte b : bytes) {
                hash = 31 * hash + b;
            }
            int idx = Math.abs(hash) % VECTOR_DIM;
            vector[idx] += 1.0f;
        }

        // L2-нормализация вектора float32
        float norm = 0.0f;
        for (float v : vector) {
            norm += v * v;
        }
        norm = (float) Math.sqrt(norm);
        if (norm > 0.0f) {
            for (int i = 0; i < VECTOR_DIM; i++) {
                vector[i] /= norm;
            }
        }
        return vector;
    }

    public float cosineSimilarity(float[] a, float[] b) {
        float dot = 0.0f;
        for (int i = 0; i < VECTOR_DIM; i++) {
            dot += a[i] * b[i];
        }
        return dot;
    }

    public List<SearchResult> search(String query, int topK) {
        float[] queryVec = embedFloat32(query);
        return documents.stream()
                .map(doc -> new SearchResult(
                        doc.ruleId(),
                        doc.title(),
                        doc.content(),
                        cosineSimilarity(queryVec, doc.embedding())
                ))
                .sorted(Comparator.comparingDouble(SearchResult::similarityScore).reversed())
                .limit(topK)
                .toList();
    }
}
