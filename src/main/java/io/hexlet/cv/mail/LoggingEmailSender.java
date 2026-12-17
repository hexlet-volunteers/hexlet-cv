package io.hexlet.cv.mail;

import io.hexlet.cv.audit.PiiMasker;
import lombok.extern.slf4j.Slf4j;

/**
 * Заглушка для окружений без SMTP: письмо не уходит, а пишется в лог.
 * Тело — только на уровне DEBUG: в письмах бывают одноразовые ссылки, и на INFO,
 * который включён в проде, им делать нечего.
 */
@Slf4j
public class LoggingEmailSender implements EmailSender {

    @Override
    public void send(EmailMessage message) {
        log.info("SMTP не настроен, письмо не отправлено: to={}, subject={}",
                PiiMasker.maskEmail(message.to()), message.subject());
        log.debug("Тело письма:\n{}", message.html());
    }
}
