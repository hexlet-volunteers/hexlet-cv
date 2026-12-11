package io.hexlet.cv.mail;

/**
 * Транспорт писем. Реализацию выбирает MailConfig: SMTP, если задан spring.mail.host,
 * иначе запись в лог.
 */
public interface EmailSender {

    /**
     * Отправляет письмо.
     *
     * @param message письмо
     * @throws org.springframework.mail.MailException если транспорт не смог его доставить
     */
    void send(EmailMessage message);
}
