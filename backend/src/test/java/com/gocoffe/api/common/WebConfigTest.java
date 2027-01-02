package com.gocoffe.api.common;

import com.gocoffe.api.coffees.controller.CoffeeController;
import com.gocoffe.api.coffees.service.CoffeeService;
import com.gocoffe.api.security.CurrentUserDetailsConfiguration;
import com.gocoffe.api.security.LoginAttemptService;
import com.gocoffe.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CoffeeController.class)
@Import({SecurityConfig.class, LoginAttemptService.class, CurrentUserDetailsConfiguration.class})
class WebConfigTest {

    @TempDir
    private static Path tempDir;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoffeeService coffeeService;

    @DynamicPropertySource
    static void photosDirectory(DynamicPropertyRegistry registry) {
        // A pasta ainda não existe quando a API inicia, como na primeira execução.
        registry.add("gocoffe.photos.directory", () -> tempDir.resolve("photos").toString());
    }

    @Test
    void shouldServePhotoWithCache() throws Exception {
        byte[] photo = {1, 2, 3};
        Path directory = Files.createDirectories(tempDir.resolve("photos"));
        Files.write(directory.resolve("latte.jpg"), photo);

        mockMvc.perform(get("/api/photos/latte.jpg"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg"))
                .andExpect(content().bytes(photo))
                .andExpect(header().string("Cache-Control", "max-age=31536000"));
    }

    @Test
    void shouldReturn404WhenPhotoDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/photos/missing.jpg"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldNotServeFilesOutsidePhotosDirectory() throws Exception {
        Files.writeString(tempDir.resolve("secret.txt"), "segredo");

        // O Spring Security recusa endereços com ".." antes de chegar à pasta.
        mockMvc.perform(get("/api/photos/../secret.txt"))
                .andExpect(status().isBadRequest());
    }
}
