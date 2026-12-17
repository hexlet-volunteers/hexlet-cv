package io.hexlet.cv.mail;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.hexlet.cv.model.User;
import io.hexlet.cv.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;

class EmailServiceTest {

    private static final long USER_ID = 1L;

    private UserRepository userRepository;
    private EmailSender sender;
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        sender = mock(EmailSender.class);
        emailService = new EmailService(userRepository, new EmailTemplateRenderer(), sender, "https://career.test");
    }

    @Test
    void disabledDeliveryIsRespected() {
        givenUser(User.builder().email("muted@career.test").emailDisabledDelivery(true).build());

        emailService.sendWelcome(USER_ID);

        verify(sender, never()).send(any());
    }

    @Test
    void bouncedEmailIsSkipped() {
        givenUser(User.builder().email("bounced@career.test").bouncedEmail(true).build());

        emailService.sendWelcome(USER_ID);

        verify(sender, never()).send(any());
    }

    @Test
    void missingUserIsSkipped() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        emailService.sendWelcome(USER_ID);

        verify(sender, never()).send(any());
    }

    @Test
    void transportFailureDoesNotPropagate() {
        givenUser(User.builder().email("anna@career.test").build());
        doThrow(new MailSendException("connection refused")).when(sender).send(any());

        assertThatCode(() -> emailService.sendWelcome(USER_ID)).doesNotThrowAnyException();
    }

    private void givenUser(User user) {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
    }
}
