package io.hexlet.cv.mail;

import io.hexlet.cv.event.UserRegisteredEvent;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Переводит доменные события в письма.
 * Слушатели срабатывают только после коммита: откаченная регистрация не должна порождать письмо.
 * Отправка асинхронная, чтобы медленный SMTP не задерживал ответ пользователю. Слушатель
 * вынесен в отдельный бин, иначе вызов @Async-метода изнутри класса прошёл бы мимо прокси.
 */
@Component
@AllArgsConstructor
public class EmailEventListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        emailService.sendWelcome(event.userId());
    }
}
