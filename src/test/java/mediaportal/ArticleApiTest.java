package mediaportal;

import jakarta.persistence.EntityManager;
import mediaportal.service.PopularityService.PopularItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ArticleApiTest {

    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final EntityManager entityManager;
    private final StringRedisTemplate redis;

    @Autowired
    ArticleApiTest(MockMvc mvc, ObjectMapper mapper, EntityManager entityManager, StringRedisTemplate redis) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.entityManager = entityManager;
        this.redis = redis;
    }

    @Test
    void articleCrud() throws Exception {
        String article = """
                {"title":"Java","content":"Hello","author":"Alex","publicationDate":"2026-01-15"}
                """;
        String response = mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content(article))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(response).get("id").asLong();
        String path = "/api/articles/" + id;
        mvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());

        String cacheKey = "articles::" + id;
        mvc.perform(get(path)).andExpect(status().isOk());
        await().atMost(2, SECONDS).until(() -> redis.hasKey(cacheKey));

        mvc.perform(get(path)).andExpect(status().isOk());
        String popular = mvc.perform(get("/api/popular"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        PopularItem[] top = mapper.readValue(popular, PopularItem[].class);
        assertThat(top).contains(new PopularItem("article", id, 2));

        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(article.replace("Java", "Spring")))
                .andExpect(status().isOk());
        await().atMost(2, SECONDS).until(() -> !redis.hasKey(cacheKey));
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring"));
        await().atMost(2, SECONDS).until(() -> redis.hasKey(cacheKey));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        await().atMost(2, SECONDS).until(() -> !redis.hasKey(cacheKey));
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidArticle() throws Exception {
        mvc.perform(post("/api/articles").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"  "}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.content").exists())
                .andExpect(jsonPath("$.errors.author").exists())
                .andExpect(jsonPath("$.errors.publicationDate").exists());
    }
}
