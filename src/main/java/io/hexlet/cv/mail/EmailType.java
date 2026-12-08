package io.hexlet.cv.mail;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Виды писем: каждому соответствует шаблон в resources/templates/email и тема.
 * Интерфейс сайта только на русском, поэтому тема хранится здесь, а не в бандле сообщений.
 */
@Getter
@RequiredArgsConstructor
public enum EmailType {
    WELCOME("welcome.ftlh", "Добро пожаловать в Хекслет Карьеру");

    private final String template;
    private final String subject;
}
