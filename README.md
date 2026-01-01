# 🚀 Система Мониторинга Сервисов

**Полнофункциональное Spring Boot приложение для мониторинга доступности веб-сервисов**

![Status](https://img.shields.io/badge/статус-работает-зеленый)
![Version](https://img.shields.io/badge/версия-1.0.0-blue)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.5-brightgreen)

## 📋 Содержание
- [📌 Обзор](#-обзор)
- [✨ Особенности](#-особенности)
- [🏗️ Архитектура](#️-архитектура)
- [🚀 Быстрый старт](#-быстрый-старт)
- [🔧 Конфигурация](#-конфигурация)
- [🌐 Веб-интерфейс](#-веб-интерфейс)
- [🔗 API Endpoints](#-api-endpoints)
- [🔐 Аутентификация](#-аутентификация)
- [🗄️ База данных](#️-база-данных)
- [📊 Мониторинг](#-мониторинг)
- [🧪 Тестирование](#-тестирование)
- [🐛 Устранение проблем](#-устранение-проблем)
- [📁 Структура проекта](#-структура-проекта)
- [🎯 Дальнейшее развитие](#-дальнейшее-развитие)

## 📌 Обзор

Система мониторинга сервисов — это Spring Boot приложение для автоматического отслеживания доступности веб-сервисов в реальном времени. Приложение предоставляет REST API для управления сервисами и веб-интерфейс для визуализации данных.

## ✨ Особенности

✅ **Мониторинг в реальном времени** — автоматическая проверка сервисов каждые 60 секунд  
✅ **Веб-интерфейс** — удобный дашборд на Thymeleaf  
✅ **REST API** — полный набор endpoints для управления  
✅ **Безопасность** — ролевая модель (ADMIN/USER) с Basic Auth  
✅ **База данных** — H2 in-memory для разработки, PostgreSQL для продакшена  
✅ **Расписание задач** — Quartz Scheduler для периодических проверок  
✅ **Здоровье приложения** — Spring Boot Actuator  
✅ **Детальная статистика** — история проверок и доступности  

## 🏗️ Архитектура

```
┌─────────────────────────────────────────────────────┐
│                   Веб-браузер                        │
└──────────────────────────┬──────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────┐
│                Spring Boot Application              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐ │
│  │  Controller │  │   Service   │  │ Repository  │ │
│  └─────────────┘  └─────────────┘  └─────────────┘ │
│           │               │               │         │
└───────────┼───────────────┼───────────────┼─────────┘
            │               │               │
┌───────────▼───────────────▼───────────────▼─────────┐
│                  База данных H2/PostgreSQL          │
└─────────────────────────────────────────────────────┘
```

## 🚀 Быстрый старт

### Требования
- **Java 17** или выше
- **Gradle 7.6** или выше
- **PostgreSQL** (опционально, для продакшена)

### Установка и запуск

Готовые тестовые скрипты:
# 1. Комплексный тест (Bash)
./test_monitoring.sh

# 2. Быстрая проверка
./quick_test.sh

# 3. API тесты (Python)
python3 test_api.py

# 4. Проверка через браузер
./test_browser_access.sh

# 5. Конфигурация тестов
cat test_config.yaml

```bash
# 1. Клонирование проекта (если нужно)
git clone <repository-url>
cd monitoring-app

# 2. Очистка и сборка
./gradlew clean build

# 3. Запуск приложения
./gradlew bootRun

# Или запуск через JAR
java -jar build/libs/monitoring-app-0.0.1-SNAPSHOT.jar
```

### Проверка запуска

```bash
# Проверка здоровья приложения
curl http://localhost:8080/actuator/health

# Проверка веб-интерфейса
# Откройте в браузере: http://localhost:8080/
```

## 🔧 Конфигурация

### Основной конфигурационный файл (`application.properties`)

```properties
# ============ СЕРВЕР ============
server.port=8080

# ============ THYMELEAF ============
spring.thymeleaf.cache=false
spring.thymeleaf.prefix=classpath:/templates/
spring.thymeleaf.suffix=.html

# ============ БАЗА ДАННЫХ H2 (по умолчанию) ============
spring.datasource.url=jdbc:h2:mem:monitoringdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# ============ JPA/HIBERNATE ============
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create
spring.jpa.show-sql=false

# ============ H2 CONSOLE ============
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# ============ БЕЗОПАСНОСТЬ ============
spring.security.user.name=admin
spring.security.user.password=admin123
spring.security.user.roles=ADMIN

# ============ ACTUATOR ============
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=always

# ============ МОНИТОРИНГ ============
monitoring.interval=60000
```

### Конфигурация для PostgreSQL

```properties
# В файле application-postgresql.properties
spring.datasource.url=jdbc:postgresql://localhost:5432/monitoring_db
spring.datasource.username=postgres
spring.datasource.password=1234
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Запуск с PostgreSQL профилем:
```bash
./gradlew bootRun --args='--spring.profiles.active=postgresql'
```

## 🌐 Веб-интерфейс

Приложение включает готовый веб-интерфейс на Thymeleaf:

### Доступные страницы:

| Страница | URL | Описание |
|----------|-----|----------|
| Главная | http://localhost:8080/ | Домашняя страница с общей информацией |
| Дашборд | http://localhost:8080/dashboard | Панель управления с статистикой |
| H2 Console | http://localhost:8080/h2-console | Консоль базы данных H2 |
| API Docs | http://localhost:8080/api/services | Список сервисов (требует аутентификации) |

### Особенности веб-интерфейса:
- Адаптивный дизайн (Bootstrap 5)
- Отображение статусов сервисов в реальном времени
- Статистика доступности
- Навигационная панель
- Поддержка темной/светлой темы

## 🔗 API Endpoints

### Управление сервисами (только ADMIN)
```http
GET    /api/services          # Получить список всех сервисов
GET    /api/services/{id}     # Получить информацию о сервисе
POST   /api/services          # Создать новый сервис
        Body: {
          "name": "string",
          "serviceUrl": "string",
          "healthEndpoint": "string"
        }
PUT    /api/services/{id}     # Обновить сервис
DELETE /api/services/{id}     # Удалить сервис
```

### Статистика мониторинга (ADMIN и USER)
```http
GET    /api/stats/{id}                          # Статистика за 24 часа
GET    /api/stats/{id}?from=...&to=...          # Статистика за период
        Параметры: from, to (формат: yyyy-MM-dd'T'HH:mm:ss)
POST   /api/stats/{id}/range                    # Статистика через JSON body
GET    /api/stats/{id}/quick                    # Только процент доступности
```

### Тестовые endpoints
```http
GET    /api/test/public        # Доступен всем (без аутентификации)
GET    /api/test/user          # Только USER и ADMIN
GET    /api/test/admin         # Только ADMIN
```

### Мониторинг приложения
```http
GET    /actuator/health       # Состояние приложения
GET    /actuator/info         # Информация о приложении
```

## 🔐 Аутентификация

### Пользователи по умолчанию

| Логин | Пароль | Роли | Доступ |
|-------|--------|------|--------|
| admin | admin123 | ROLE_ADMIN, ROLE_USER | Полный доступ |
| user | user123 | ROLE_USER | Только просмотр |
| monitor | monitor123 | ROLE_USER | Только просмотр |

### Разграничение прав
- **ROLE_ADMIN**: 
  - Управление сервисами (CRUD операции)
  - Просмотр статистики
  - Доступ ко всем endpoints
  
- **ROLE_USER**:
  - Только просмотр статистики
  - Только GET запросы к `/api/stats/**`
  - Доступ к тестовым endpoints `/api/test/public` и `/api/test/user`

### Использование API с аутентификацией
```bash
# Basic Auth через curl
curl -u admin:admin123 http://localhost:8080/api/services

# Заголовок Authorization
curl -H "Authorization: Basic YWRtaW46YWRtaW4xMjM=" \
     http://localhost:8080/api/services
```

## 🗄️ База данных

### Схема базы данных
```sql
-- Основные таблицы
monitored_services    # Сервисы для мониторинга
service_statuses      # Результаты проверок
users                 # Пользователи системы
roles                 # Роли пользователей
user_roles            # Связи пользователей и ролей
```

### Инициализация данных
При запуске приложения автоматически создаются:
- 3 тестовых пользователя
- 3 тестовых сервиса для мониторинга
- Роли ADMIN и USER

### Доступ к H2 Console
1. Перейдите: http://localhost:8080/h2-console
2. Параметры подключения:
   - **JDBC URL:** `jdbc:h2:mem:monitoringdb`
   - **User Name:** `sa`
   - **Password:** (оставьте пустым)

## 📊 Мониторинг

### Автоматические проверки
- Периодичность: каждые 60 секунд
- Автоматическое определение статусов (UP/DOWN/UNKNOWN)
- Логирование результатов проверок
- Сохранение истории в базу данных

### Статусы сервисов
- **UP** (200-299 HTTP код) — сервис доступен
- **DOWN** (ошибка сети или HTTP) — сервис недоступен  
- **UNKNOWN** — неожиданный ответ или ошибка парсинга

### Quartz Scheduler
- Настроен для периодического выполнения проверок
- Конфигурируемый интервал проверок
- Устойчивость к ошибкам
- Логирование выполнения задач

## 🧪 Тестирование

### Тестовые сценарии

```bash
# 1. Проверка работы приложения
curl http://localhost:8080/actuator/health

# 2. Проверка публичного API
curl http://localhost:8080/api/test/public

# 3. Создание тестового сервиса
curl -u admin:admin123 -X POST http://localhost:8080/api/services \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Google",
    "serviceUrl": "https://www.google.com",
    "healthEndpoint": "/"
  }'

# 4. Получение списка сервисов
curl -u admin:admin123 http://localhost:8080/api/services

# 5. Получение статистики
curl -u admin:admin123 "/api/stats/1?from=2024-01-01T00:00:00&to=2024-01-01T23:59:59"

# 6. Проверка авторизации пользователя
curl -u user:user123 http://localhost:8080/api/test/user
```

### Интеграционное тестирование
```bash
# Запуск тестов
./gradlew test

# Специфичные тесты
./gradlew test --tests "*ServiceControllerTest"
```

## 🐛 Устранение проблем

### Распространенные проблемы и решения

#### 1. Приложение не запускается
```bash
# Проверка занятости порта
netstat -tulpn | grep :8080

# Освобождение порта
pkill -f "java.*monitoring"

# Запуск на другом порту
./gradlew bootRun --args='--server.port=8081'
```

#### 2. Ошибки базы данных
```bash
# Очистка кэша Gradle
./gradlew clean

# Удаление старых файлов базы данных
rm -rf .gradle build
```

#### 3. Ошибки аутентификации
- Проверьте логин/пароль: `admin:admin123`
- Убедитесь, что заголовок Authorization корректный
- Проверьте роль пользователя для доступа к endpoint

#### 4. H2 Console не открывается
- Убедитесь что `spring.h2.console.enabled=true`
- Проверьте URL: http://localhost:8080/h2-console
- Проверьте параметры подключения в логах приложения

### Логирование
Логи приложения доступны:
- В консоли при запуске через `./gradlew bootRun`
- В файле логов (если настроено)
- Через Spring Boot Actuator

## 📁 Структура проекта

```
monitoring-app/
├── src/main/java/com/monitoring/
│   ├── MonitoringApplication.java         # Главный класс приложения
│   ├── config/                            # Конфигурационные классы
│   │   ├── DataInitializer.java          # Инициализация БД
│   │   ├── QuartzConfig.java             # Конфигурация планировщика
│   │   └── SecurityConfig.java           # Конфигурация безопасности
│   ├── controller/                        # Контроллеры
│   │   ├── WebController.java            # Веб-интерфейс
│   │   ├── ServiceController.java        # REST API сервисов
│   │   ├── StatsController.java          # API статистики
│   │   └── TestController.java           # Тестовые endpoints
│   ├── model/                            # Модели данных (JPA)
│   │   ├── MonitoredService.java         # Сервис для мониторинга
│   │   ├── ServiceStatus.java            # Результат проверки
│   │   ├── User.java                     # Пользователь
│   │   └── Role.java                     # Роль
│   ├── repository/                       # Репозитории (Spring Data JPA)
│   ├── service/                          # Сервисный слой
│   │   ├── MonitoringService.java        # Логика мониторинга
│   │   ├── StatsService.java             # Расчет статистики
│   │   └── UserService.java              # Работа с пользователями
│   └── dto/                              # Data Transfer Objects
├── src/main/resources/
│   ├── templates/                        # HTML шаблоны Thymeleaf
│   │   ├── index.html                    # Главная страница
│   │   └── dashboard.html                # Дашборд
│   ├── application.properties            # Конфигурация по умолчанию
│   ├── application-postgresql.properties # Конфигурация PostgreSQL
│   └── quartz.properties                 # Конфигурация Quartz
├── src/test/                             # Тесты
├── build.gradle                          # Конфигурация сборки
├── gradlew                               # Gradle wrapper
└── README.md                             # Этот файл
```

## 🎯 Дальнейшее развитие

### Планируемые улучшения

#### Фронтенд
1. **React/Vue.js SPA** - современный интерфейс
2. **Графики в реальном времени** - Chart.js или D3.js
3. **Уведомления** - toast-уведомления о статусах
4. **Темная тема** - переключение тем оформления

#### Бэкенд
1. **Уведомления** - email, Telegram, Slack
2. **Группы сервисов** - организация по категориям
3. **Экспорт данных** - CSV, JSON, PDF отчеты
4. **Метрики** - Prometheus/Grafana интеграция
5. **WebSocket** - обновления в реальном времени

#### Инфраструктура
1. **Docker** - контейнеризация приложения
2. **Kubernetes** - оркестрация контейнеров
3. **CI/CD** - автоматизация развертывания
4. **Мониторинг** - ELK стек для логов

#### Безопасность
1. **JWT токены** - вместо Basic Auth
2. **OAuth2** - интеграция с провайдерами
3. **Двухфакторная аутентификация**
4. **Аудит действий** - журнал операций

### Как внести вклад
1. Форкните репозиторий
2. Создайте feature ветку
3. Внесите изменения с тестами
4. Отправьте Pull Request

---

## 📞 Поддержка

### Полезные команды
```bash
# Проверка версий
java -version
./gradlew --version

# Очистка и пересборка
./gradlew clean build

# Запуск с профилем
./gradlew bootRun --args='--spring.profiles.active=postgresql'

# Просмотр зависимостей
./gradlew dependencies
```

### Контакты для нового разработчика
```
Проект: Система мониторинга сервисов
Текущее состояние: ✅ Работает и готов к разработке
Доступ: http://localhost:8080/
БД: H2 in-memory (http://localhost:8080/h2-console)
API: Полностью документирован
Следующий шаг: Улучшение веб-интерфейса
```

---

**🎉 Приложение готово к использованию и дальнейшей разработке! Все основные функции работают, код стабилен, архитектура расширяема.** 🚀