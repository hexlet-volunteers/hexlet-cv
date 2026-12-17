package io.hexlet.cv.mail;

/**
 * Готовое к отправке письмо.
 *
 * @param to адрес получателя
 * @param subject тема
 * @param html тело письма в HTML
 */
public record EmailMessage(String to, String subject, String html) {
}
