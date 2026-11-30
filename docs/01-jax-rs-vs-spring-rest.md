# Задание 1. JAX-RS и Spring REST: сравнение и выбор

## Сравнение

| Критерий | JAX-RS (Jakarta RESTful Web Services) | Spring REST (Spring Web MVC) |
|---|---|---|
| Стандарт | Спецификация Jakarta EE (бывш. JSR 311/339/370). Сама по себе — только API, нужна реализация | Не стандарт, а часть фреймворка Spring; одна «каноническая» реализация от VMware/Broadcom |
| Реализации | Jersey (эталонная), RESTEasy (JBoss/WildFly), Apache CXF | Spring Web MVC (`spring-webmvc`), альтернативно Spring WebFlux |
| Аннотации | `@Path`, `@GET/@POST/@PUT/@DELETE`, `@PathParam`, `@QueryParam`, `@Consumes`, `@Produces`, `@Context` | `@RestController`, `@RequestMapping`, `@GetMapping/@PostMapping/...`, `@PathVariable`, `@RequestParam`, `@RequestBody`, `consumes`/`produces` |
| Внедрение зависимостей | CDI (`@Inject`) или HK2 (Jersey); зависит от контейнера | Собственный IoC-контейнер Spring (`@Autowired`, конструкторы), общий для всего приложения |
| Согласование содержимого | `@Produces`/`@Consumes` + `MessageBodyReader/Writer`; провайдеры JSON/XML подключаются отдельно (JSON-B, JAXB, Jackson) | `Accept`/`Content-Type` + `HttpMessageConverter`; Jackson для JSON и XML подключается автоматически при наличии в classpath |
| Обработка ошибок | `ExceptionMapper<E>`, `WebApplicationException` | `@ExceptionHandler`, `@RestControllerAdvice`, `ResponseStatusException`, `ProblemDetail` |
| Валидация | Bean Validation, интеграция зависит от реализации | Bean Validation (`@Valid`), единая настройка через Spring Boot |
| Тестирование | Jersey Test Framework, RESTEasy test, Arquillian; запуск встроенного контейнера | MockMvc, `@SpringBootTest`, `@WebMvcTest`; без запуска сервера, транзакционный откат тестов |
| Экосистема | Привязана к Jakarta EE/MicroProfile; интеграция с БД и транзакциями определяется контейнером | Spring Data, Spring Security, Actuator, огромное сообщество и документация |
| Деплой | WAR на сервер приложений (WildFly, Payara, Open Liberty, Tomcat) или встроенный Grizzly/Jetty | Исполняемый JAR со встроенным Tomcat (`mvn spring-boot:run`), возможен и WAR |

## Выбор: Spring REST

Для лабораторной работы выбран **Spring REST**. Аргументы:

1. **Преемственность.** Приложение «Библиотека» из ЛР2 уже написано на Spring Boot (Spring Data JPA, Hibernate, PostgreSQL). Сущности, репозитории и сервисы переносятся без изменений, а REST-слой добавляется как ещё один контроллер поверх тех же сервисов.
2. **Единый стек.** DI, транзакции (`@Transactional`), Bean Validation и обработка исключений настраиваются в одном месте. С JAX-RS пришлось бы дополнительно связывать CDI/HK2 со Spring-контекстом или переходить на Jakarta EE-сервер.
3. **JSON и XML «из коробки».** `HttpMessageConverter` на основе Jackson выбирает формат по заголовкам `Accept` и `Content-Type`; для XML достаточно добавить `jackson-dataformat-xml`. Это ровно то, что нужно для задания (JSON по умолчанию, XML по запросу, XSL-преобразование в браузере).
4. **Простое тестирование.** MockMvc позволяет проверять коды ответов, заголовки и тела в JSON и XML без поднятия HTTP-сервера, в той же транзакции, которая откатывается после теста.
5. **Простой запуск.** Встроенный Tomcat и `mvn spring-boot:run` — не нужен внешний сервер приложений, и статические ресурсы (XSL, CSS) отдаются тем же приложением.
