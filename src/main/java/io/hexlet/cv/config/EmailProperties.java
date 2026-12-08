package io.hexlet.cv.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Параметры писем, которые не относятся к SMTP: отправитель и его имя.
 * База для ссылок в письмах — общее свойство app.public-url, его читает EmailService.
 * Подключение к SMTP настраивается стандартными свойствами spring.mail.*.
 */
@Component
@ConfigurationProperties(prefix = "app.mail")
@Getter
@Setter
public class EmailProperties {

    /** Адрес отправителя в заголовке From. */
    private String from = "noreply@localhost";

    /** Имя отправителя, которое почтовый клиент покажет рядом с адресом. */
    private String fromName = "Хекслет Карьера";
}
