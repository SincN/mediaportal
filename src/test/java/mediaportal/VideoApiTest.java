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
class VideoApiTest {

    private final MockMvc mvc;
    private final ObjectMapper mapper;
    private final EntityManager entityManager;

    @Autowired
    VideoApiTest(MockMvc mvc, ObjectMapper mapper, EntityManager entityManager) {
        this.mvc = mvc;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Test
    void videoCrud() throws Exception {
        String video = """
                {"title":"Java","url":"https://example.org/java.mp4","durationSeconds":120}
                """;
        String response = mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content(video))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(response).get("id").asLong();
        String path = "/api/videos/" + id;
        mvc.perform(get("/api/videos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").isNotEmpty());

        String updatedVideo = """
                {"title":"Spring","url":"https://example.org/spring.mp4","durationSeconds":300}
                """;
        mvc.perform(put(path).contentType(MediaType.APPLICATION_JSON).content(updatedVideo))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Spring"))
                .andExpect(jsonPath("$.url").value("https://example.org/spring.mp4"))
                .andExpect(jsonPath("$.durationSeconds").value(300));

        mvc.perform(delete(path)).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        mvc.perform(get(path))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void invalidVideo() throws Exception {
        mvc.perform(post("/api/videos").contentType(MediaType.APPLICATION_JSON).content("""
                {"title":"  ","url":"bad-url","durationSeconds":-1}
                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.url").exists())
                .andExpect(jsonPath("$.errors.durationSeconds").exists());
    }
}
