package mediaportal;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PodcastApiTest {
    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final EntityManager entityManager;

    @Autowired
    PodcastApiTest(MockMvc mvc, ObjectMapper mapper, EntityManager entityManager) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Test
    void podcastCrud() throws Exception {
        String podcast = """
                {"title":"Java","episodes":[
                    {"episodeNumber":2,"title":"JPA","audioUrl":"https://example.org/2.mp3","durationSeconds":200},
                    {"episodeNumber":1,"title":"Spring","audioUrl":"https://example.org/1.mp3","durationSeconds":100}
                ]}
                """;
        var result = mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content(podcast))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andReturn();
        var created = mapper.readTree(result.getResponse().getContentAsString());
        long id = created.get("id").asLong();
        String path = "/api/podcasts/" + id;
        entityManager.flush();
        entityManager.clear();

        var saved = mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes[0].episodeNumber").value(1))
                .andExpect(jsonPath("$.episodes[1].episodeNumber").value(2))
                .andReturn();
        long episodeId = mapper.readTree(saved.getResponse().getContentAsString()).at("/episodes/1/id").asLong();

        mvc.perform(get("/api/podcasts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());

        String updated = """
                {"title":"Backend","episodes":[
                    {"episodeNumber":2,"title":"Hibernate","audioUrl":"https://example.org/2.mp3","durationSeconds":250},
                    {"episodeNumber":3,"title":"SQL","audioUrl":"https://example.org/3.mp3","durationSeconds":300}
                ]}
                """;
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.episodes[?(@.episodeNumber == 3)].id").isNotEmpty());
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Backend"))
                .andExpect(jsonPath("$.episodes.length()").value(2))
                .andExpect(jsonPath("$.episodes[0].id").value(episodeId))
                .andExpect(jsonPath("$.episodes[0].title").value("Hibernate"))
                .andExpect(jsonPath("$.episodes[1].episodeNumber").value(3));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();
        mvc.perform(get(path)).andExpect(status().isNotFound());
    }

    @Test
    void invalidEpisode() throws Exception {
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Java","episodes":[{"episodeNumber":0,"title":"","audioUrl":"bad","durationSeconds":-1}]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['episodes[0].audioUrl']").exists());
    }

    @Test
    void duplicateEpisodeNumbers() throws Exception {
        mvc.perform(post("/api/podcasts").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"Java","episodes":[
                    {"episodeNumber":1,"title":"A","audioUrl":"https://example.org/a","durationSeconds":60},
                    {"episodeNumber":1,"title":"B","audioUrl":"https://example.org/b","durationSeconds":90}
                ]}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.episodeNumbersUnique").exists());
    }
}
