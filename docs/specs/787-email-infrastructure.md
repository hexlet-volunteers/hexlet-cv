# #787 — Email-инфраструктура

**Задача:** [#787](https://github.com/hexlet-volunteers/hexlet-cv/issues/787) — сервис и письма для сброса пароля, подтверждения email, уведомлений
**Статус:** этап 1 из 3 — инфраструктура и приветственное письмо

## 1. Этапы

| Этап | Что входит | Статус |
|---|---|---|
| 1 | Транспорт, шаблоны, асинхронная отправка после коммита, приветственное письмо после регистрации | этот PR |
| 2 | Оповещение о входе с нового устройства: таблица известных устройств, проверка при логине | далее |
| 3 | Сброс пароля, подтверждение email, уведомление о смене пароля | вместе с контрактом Auth API [#1114](https://github.com/hexlet-volunteers/hexlet-cv/issues/1114) |

Эндпоинты сброса пароля и подтверждения email по Design First описываются в TypeSpec задачи #1114
(задача #786 закрыта как superseded именно поэтому), поэтому этап 3 строится поверх её контракта,
а не пишется вручную.

**Обновление (2026-12):** апстрим уже реализовал сброс пароля по ссылке из письма (#793, PR #1319) —
`service/mail/PasswordResetMailer`, plain-text письмо с теми же настройками SMTP. Этот PR унифицирует
конфигурацию (`APP_MAIL_FROM`, `APP_PUBLIC_URL`); перевод сброса пароля на общую инфраструктуру
писем — отдельный вопрос к мейнтейнерам.

## 2. Как устроено

```
RegistrationService (@Transactional)
  └─ publishEvent(UserRegisteredEvent)
        │  после коммита, в пуле applicationTaskExecutor
        ▼
EmailEventListener (@Async @TransactionalEventListener)
  └─ EmailService.sendWelcome(userId)
        ├─ проверка флагов доставки пользователя
        ├─ EmailTemplateRenderer — FreeMarker → HTML
        └─ EmailSender — SmtpEmailSender | LoggingEmailSender
```

Пакеты: `io.hexlet.cv.mail` — отправка, `io.hexlet.cv.event` — доменные события;
`config/MailConfig` выбирает транспорт, `config/EmailProperties` — свойства `app.mail.*`.

### 2.1 Решения

- **Событие, а не прямой вызов.** Сервис регистрации не знает о письмах. Слушатель с
  `@TransactionalEventListener` срабатывает только после коммита: откаченная регистрация письма
  не порождает. Без транзакции такой слушатель молча не вызывается — поэтому
  `RegistrationService.registration` помечен `@Transactional`.
- **Асинхронно.** Медленный или недоступный SMTP не задерживает ответ пользователю. Используется
  пул Spring Boot по умолчанию (`spring.task.execution.*`). `@Async` стоит на отдельном бине-слушателе:
  вызов `@Async`-метода изнутри того же класса идёт мимо прокси и выполняется синхронно.
- **Ошибка доставки не пробрасывается.** `EmailService` ловит `MailException` и пишет в лог тип
  письма, замаскированный адрес (`PiiMasker`) и класс исключения. Текст исключения не логируется:
  в нём бывает адрес получателя. Повторных попыток нет.
- **Флаги доставки.** Письмо не отправляется, если у пользователя `email_disabled_delivery` или
  `bounced_email` (колонки от прежней версии продукта).
- **FreeMarker со своей конфигурацией.** `EmailTemplateRenderer` создаёт `Configuration` сам:
  автоконфигурация Spring Boot настроена на MVC-представления и не включает автоэкранирование
  для `.ftlh`. Здесь оно включено — имя пользователя не может стать разметкой. MVC-представления
  FreeMarker отключены (`spring.freemarker.enabled: false`). Thymeleaf не взят: его автоконфигурация
  смотрит в `templates/`, где лежит Inertia-шаблон `app.html`.
- **Тема письма — в `EmailType`.** Интерфейс сайта только на русском, бандл сообщений не нужен.
- **Шаблоны** — `templates/email/`: `layout.ftlh` (рамка письма и кнопка, табличная вёрстка,
  инлайновые стили, цвета из `palette.ts`) и по файлу на тип письма.

## 3. Конфигурация

| Свойство | Переменная | По умолчанию | Назначение |
|---|---|---|---|
| `spring.mail.host` | `SPRING_MAIL_HOST` | — | SMTP-сервер. Не задан → `LoggingEmailSender` |
| `spring.mail.port` | `SPRING_MAIL_PORT` | 25 | Порт |
| `spring.mail.username` / `password` | `SPRING_MAIL_USERNAME` / `SPRING_MAIL_PASSWORD` | — | Учётные данные |
| `app.mail.from` | `APP_MAIL_FROM` | `noreply@hexlet.io` | Адрес отправителя (общий со сбросом пароля) |
| `app.mail.from-name` | — | «Хекслет Карьера» | Имя отправителя |
| `app.public-url` | `APP_PUBLIC_URL` | `http://localhost:5173` | База для ссылок в письмах; общее с редиректами и сбросом пароля |

`spring.mail.host` намеренно не объявлен в `application.yml` даже с пустым значением: Spring Boot
создаёт `JavaMailSender`, как только свойство присутствует, и пустой хост дал бы сломанный
SMTP-клиент вместо заглушки. В `.env.example` переменная по той же причине закомментирована:
она должна отсутствовать, а не быть пустой. В профиле `prod` включены SMTP AUTH и STARTTLS.

`LoggingEmailSender` пишет адресата и тему на INFO, тело — только на DEBUG: в письмах этапа 3
будут одноразовые ссылки.

## 4. Как добавить письмо

1. Константа в `EmailType`: имя шаблона и тема.
2. Шаблон `templates/email/<имя>.ftlh` поверх `layout.ftlh`.
3. Метод в `EmailService`, собирающий модель (ссылки — от `app.public-url`).
4. Доменное событие в `io.hexlet.cv.event` и обработчик в `EmailEventListener`; событие
   публикуется внутри транзакции.

## 5. Тесты

- `EmailTemplateRendererTest` — рендер шаблонов, экранирование, письмо без имени, наличие шаблона у каждого типа.
- `EmailServiceTest` — флаги доставки, отсутствующий пользователь, ошибка транспорта не пробрасывается.
- `WelcomeEmailTest` — регистрация доставляет письмо в GreenMail, неудачная регистрация писем не шлёт.
- `MailConfigTest` — без `spring.mail.host` используется `LoggingEmailSender`.

В `WelcomeEmailTest` заданы `mail.smtp.localhost` и `mail.host`: иначе jakarta.mail для EHLO и
Message-ID определяет имя машины обратным DNS-запросом, который в некоторых сетях идёт десятки секунд.
