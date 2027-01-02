package tn.esprit.tip;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.tip.service.TipEventProducer;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false"
})
@AutoConfigureMockMvc
class TipControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TipEventProducer eventProducer;

    @Test
    void createsATipAndSendsAnEvent() throws Exception {
        mvc.perform(post("/api/tips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Save water\",\"content\":\"Close the tap\",\"category\":\"WATER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Save water"));
        verify(eventProducer).publishTipCreated(anyString());
    }

    @Test
    void rejectsAnEmptyTitle() throws Exception {
        mvc.perform(post("/api/tips")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"content\":\"x\",\"category\":\"WATER\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returns404ForAMissingTip() throws Exception {
        mvc.perform(get("/api/tips/9999"))
                .andExpect(status().isNotFound());
    }
}
