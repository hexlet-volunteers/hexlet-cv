package io.hexlet.cv.event;

/**
 * Пользователь зарегистрировался. Публикуется внутри транзакции регистрации.
 *
 * @param userId идентификатор нового пользователя
 */
public record UserRegisteredEvent(Long userId) {
}
