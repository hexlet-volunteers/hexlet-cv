package io.hexlet.cv.mail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import io.hexlet.cv.dto.user.auth.RegistrationRequestDTO;
import io.hexlet.cv.handler.exception.UserAlreadyExistsException;
import io.hexlet.cv.model.User;
import io.hexlet.cv.model.enums.RoleType;
import io.hexlet.cv.repository.UserRepository;
import io.hexlet.cv.service.RegistrationService;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
    "spring.mail.host=127.0.0.1",
    "spring.mail.port=3025",
    // Без явного имени хоста jakarta.mail для EHLO и Message-ID ищет его обратным DNS-запросом,
    // а в некоторых сетях он занимает десятки секунд и не укладывается в ожидание теста
    "spring.mail.properties.mail.smtp.localhost=localhost",
    "spring.mail.properties.mail.host=localhost",
    "app.mail.from=noreply@career.test",
    "app.public-url=https://career.test"
})
@ActiveProfiles("test")
class WelcomeEmailTest {

    private static final long WAIT_MILLIS = 5000;
    // Сколько ждать, чтобы убедиться, что письмо не пришло: асинхронная отправка успела бы за это время
    private static final long ABSENCE_WAIT_MILLIS = 1000;

    @RegisterExtension
    static final GreenMailExtension GREEN_MAIL = new GreenMailExtension(ServerSetupTest.SMTP);

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void registrationSendsWelcomeEmail() throws Exception {
        registrationService.registration(registrationRequest("anna@career.test"));

        assertThat(GREEN_MAIL.waitForIncomingEmail(WAIT_MILLIS, 1)).isTrue();
        var message = GREEN_MAIL.getReceivedMessages()[0];
        assertThat(message.getAllRecipients()).extracting(Object::toString).containsExactly("anna@career.test");
        assertThat(message.getSubject()).isEqualTo(EmailType.WELCOME.getSubject());
        assertThat(((InternetAddress) message.getFrom()[0]).getAddress()).isEqualTo("noreply@career.test");
        assertThat((String) message.getContent())
                .contains("Анна")
                .contains("https://career.test");
    }

    @Test
    void failedRegistrationSendsNothing() {
        userRepository.save(user("taken@career.test"));

        assertThatThrownBy(() -> registrationService.registration(registrationRequest("taken@career.test")))
                .isInstanceOf(UserAlreadyExistsException.class);

        assertThat(GREEN_MAIL.waitForIncomingEmail(ABSENCE_WAIT_MILLIS, 1)).isFalse();
    }

    private static RegistrationRequestDTO registrationRequest(String email) {
        var dto = new RegistrationRequestDTO();
        dto.setEmail(email);
        dto.setPassword("Str0ng-Passw0rd!");
        dto.setFirstName("Анна");
        dto.setLastName("Иванова");
        return dto;
    }

    private static User user(String email) {
        return User.builder()
                .email(email)
                .firstName("Анна")
                .encryptedPassword("hash")
                .role(RoleType.CANDIDATE)
                .build();
    }
}
