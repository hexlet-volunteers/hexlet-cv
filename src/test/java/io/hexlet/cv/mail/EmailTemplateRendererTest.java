package io.hexlet.cv.mail;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;

class EmailTemplateRendererTest {

    private final EmailTemplateRenderer renderer = new EmailTemplateRenderer();

    @Test
    void welcomeContainsNameAndLink() {
        var html = renderer.render(EmailType.WELCOME, Map.of("name", "Анна", "appUrl", "https://career.example"));

        assertThat(html)
                .contains("Анна, добро пожаловать!")
                .contains("href=\"https://career.example\"");
    }

    @Test
    void welcomeWithoutName() {
        var html = renderer.render(EmailType.WELCOME, Map.of("appUrl", "https://career.example"));

        assertThat(html).contains("Добро пожаловать!");
    }

    @Test
    void userDataIsEscaped() {
        var html = renderer.render(EmailType.WELCOME,
                Map.of("name", "<script>alert(1)</script>", "appUrl", "https://career.example"));

        assertThat(html)
                .doesNotContain("<script>")
                .contains("&lt;script&gt;");
    }

    @Test
    void everyTypeHasTemplate() {
        for (var type : EmailType.values()) {
            assertThat(renderer.render(type, Map.of("appUrl", "https://career.example"))).isNotBlank();
        }
    }
}
