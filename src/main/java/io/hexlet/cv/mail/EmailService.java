package io.hexlet.cv.mail;

import io.hexlet.cv.audit.PiiMasker;
import io.hexlet.cv.model.User;
import io.hexlet.cv.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

/**
 * Собирает и отправляет письма пользователям.
 * Ошибка доставки не пробрасывается: письмо отправляется после основного действия
 * и не должно его ломать. В лог попадает только замаскированный адрес.
 */
@Slf4j
@Service
public class EmailService {

    private final UserRepository userRepository;
    private final EmailTemplateRenderer renderer;
    private final EmailSender sender;
    private final String publicUrl;

    public EmailService(UserRepository userRepository, EmailTemplateRenderer renderer, EmailSender sender,
                        @Value("${app.public-url:http://localhost:5173}") String publicUrl) {
        this.userRepository = userRepository;
        this.renderer = renderer;
        this.sender = sender;
        this.publicUrl = publicUrl.replaceAll("/+$", "");
    }

    /**
     * Отправляет приветственное письмо после регистрации.
     *
     * @param userId идентификатор зарегистрированного пользователя
     */
    public void sendWelcome(Long userId) {
        userRepository.findById(userId)
                .filter(this::isDeliverable)
                .ifPresent(user -> {
                    var model = baseModel(user);
                    model.put("appUrl", publicUrl);
                    send(user, EmailType.WELCOME, model);
                });
    }

    private boolean isDeliverable(User user) {
        // Флаги остались от прежней версии продукта: доставка отключена или адрес отбивает письма
        var deliverable = !Boolean.TRUE.equals(user.getEmailDisabledDelivery())
                && !Boolean.TRUE.equals(user.getBouncedEmail());
        if (!deliverable) {
            log.info("Доставка писем на {} отключена, письмо не отправлено", PiiMasker.maskEmail(user.getEmail()));
        }
        return deliverable;
    }

    private Map<String, Object> baseModel(User user) {
        var model = new HashMap<String, Object>();
        // FreeMarker не принимает null в модели, отсутствие имени шаблон обрабатывает сам
        if (user.getFirstName() != null) {
            model.put("name", user.getFirstName());
        }
        return model;
    }

    private void send(User user, EmailType type, Map<String, Object> model) {
        var html = renderer.render(type, model);
        try {
            sender.send(new EmailMessage(user.getEmail(), type.getSubject(), html));
        } catch (MailException e) {
            // Текст исключения может содержать адрес получателя, поэтому в лог идёт только его тип
            log.error("Не удалось отправить письмо {} на {}: {}",
                    type, PiiMasker.maskEmail(user.getEmail()), e.getClass().getName());
        }
    }
}
