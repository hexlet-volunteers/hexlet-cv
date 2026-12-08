package io.hexlet.cv.config;

import io.hexlet.cv.mail.EmailSender;
import io.hexlet.cv.mail.LoggingEmailSender;
import io.hexlet.cv.mail.SmtpEmailSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

@Slf4j
@Configuration
public class MailConfig {

    /**
     * JavaMailSender Spring Boot создаёт, только когда задан spring.mail.host. Без него
     * приложение должно стартовать: в dev и тестах SMTP нет, на проде его могут ещё не завести.
     *
     * @param mailSender SMTP-клиент, если он сконфигурирован
     * @param properties параметры писем
     * @return SMTP-транспорт либо заглушка, пишущая в лог
     */
    @Bean
    public EmailSender emailSender(ObjectProvider<JavaMailSender> mailSender, EmailProperties properties) {
        var smtp = mailSender.getIfAvailable();
        if (smtp == null) {
            log.warn("spring.mail.host не задан: письма не отправляются, а пишутся в лог");
            return new LoggingEmailSender();
        }
        return new SmtpEmailSender(smtp, properties);
    }
}
