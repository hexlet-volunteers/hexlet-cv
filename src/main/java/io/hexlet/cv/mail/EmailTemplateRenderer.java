package io.hexlet.cv.mail;

import freemarker.template.Configuration;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Рендерит письма из FreeMarker-шаблонов в resources/templates/email.
 * Конфигурация FreeMarker своя, а не из автоконфигурации Spring Boot: та настроена
 * на MVC-представления и по умолчанию не включает автоэкранирование для .ftlh.
 * Здесь оно включено, поэтому пользовательские данные вроде имени не превратятся в разметку.
 */
@Component
public class EmailTemplateRenderer {

    private static final String TEMPLATES_PATH = "/templates/email";

    private final Configuration configuration;

    public EmailTemplateRenderer() {
        configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setClassForTemplateLoading(EmailTemplateRenderer.class, TEMPLATES_PATH);
        configuration.setDefaultEncoding(StandardCharsets.UTF_8.name());
        configuration.setLocale(Locale.of("ru"));
        configuration.setRecognizeStandardFileExtensions(true);
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
        configuration.setWrapUncheckedExceptions(true);
    }

    /**
     * Рендерит тело письма.
     *
     * @param type вид письма, определяет шаблон
     * @param model данные для шаблона
     * @return HTML письма
     * @throws IllegalStateException если шаблон не найден или не рендерится — это ошибка в коде
     */
    public String render(EmailType type, Map<String, ?> model) {
        try {
            var template = configuration.getTemplate(type.getTemplate());
            var out = new StringWriter();
            template.process(model, out);
            return out.toString();
        } catch (IOException | TemplateException e) {
            throw new IllegalStateException("Не удалось отрендерить шаблон письма " + type.getTemplate(), e);
        }
    }
}
