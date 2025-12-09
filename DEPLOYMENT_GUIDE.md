# Руководство по развертыванию Venom Shop с SSL/HTTPS

## ⚠️ Важное замечание

**Проблема:** Указанные в ТЗ бесплатные хостинги (InfinityFree, Beget, 2domains, Hostiman, Hostland, 1Gb.ru) - это **PHP-хостинги**, которые **не поддерживают Java приложения**.

**Решение:** Используем современные платформы, которые:
- Поддерживают Java/Spring Boot
- Предоставляют бесплатный SSL сертификат
- Имеют бесплатный тарифный план

## Рекомендуемые платформы

### 1. **Railway** (рекомендуется) ⭐
- ✅ Бесплатный тариф: $5 кредитов в месяц
- ✅ Автоматический SSL от Let's Encrypt
- ✅ Поддержка PostgreSQL
- ✅ Простой деплой через GitHub
- 🌐 https://railway.app

### 2. **Render**
- ✅ Бесплатный тариф (с ограничениями)
- ✅ Автоматический SSL
- ✅ Поддержка PostgreSQL
- 🌐 https://render.com

### 3. **Fly.io**
- ✅ Бесплатный тариф
- ✅ Автоматический SSL
- 🌐 https://fly.io

---

## Вариант 1: Деплой на Railway (РЕКОМЕНДУЕТСЯ)

### Шаг 1: Подготовка проекта

1. Убедитесь, что у вас есть аккаунт на GitHub
2. Создайте репозиторий и загрузите код:
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/ваш-username/venom-shop.git
   git push -u origin main
   ```

### Шаг 2: Регистрация на Railway

1. Перейдите на https://railway.app
2. Нажмите "Login" и войдите через GitHub
3. Примите условия использования

### Шаг 3: Создание проекта

1. Нажмите "New Project"
2. Выберите "Deploy from GitHub repo"
3. Выберите ваш репозиторий `venom-shop`
4. Railway автоматически определит Java проект

### Шаг 4: Настройка базы данных PostgreSQL

1. В проекте Railway нажмите "+ New"
2. Выберите "Database" → "PostgreSQL"
3. Railway создаст БД автоматически
4. Скопируйте переменные окружения:
   - `DATABASE_URL` (или отдельные `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`)

### Шаг 5: Настройка переменных окружения

В настройках вашего сервиса (Java приложение) добавьте:

```
SPRING_DATASOURCE_URL=${DATABASE_URL}
SPRING_DATASOURCE_USERNAME=${PGUSER}
SPRING_DATASOURCE_PASSWORD=${PGPASSWORD}
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=false
SERVER_PORT=${PORT}
```

**Важно:** Railway автоматически устанавливает переменную `PORT`, используйте её.

### Шаг 6: Инициализация базы данных

1. После деплоя подключитесь к PostgreSQL через Railway Dashboard
2. Выполните SQL скрипт из `database/schema.sql`
3. Или используйте встроенный SQL редактор Railway

### Шаг 7: Настройка домена и SSL

1. В настройках сервиса найдите раздел "Settings"
2. Перейдите в "Networking"
3. Нажмите "Generate Domain" - Railway создаст домен вида `ваш-проект.up.railway.app`
4. **SSL сертификат устанавливается автоматически!** ✅
5. Railway использует Let's Encrypt для бесплатного SSL

### Шаг 8: Проверка работы

1. Откройте ваш домен в браузере
2. Проверьте, что в адресной строке есть 🔒 (HTTPS)
3. Убедитесь, что сайт работает

---

## Вариант 2: Деплой на Render

### Шаг 1: Регистрация

1. Перейдите на https://render.com
2. Зарегистрируйтесь через GitHub

### Шаг 2: Создание PostgreSQL

1. Dashboard → "New +" → "PostgreSQL"
2. Настройте:
   - Name: `venom-shop-db`
   - Database: `venom_shop`
   - User: `venom_user`
   - Password: (сгенерируйте)
3. Скопируйте "Internal Database URL"

### Шаг 3: Создание Web Service

1. Dashboard → "New +" → "Web Service"
2. Подключите GitHub репозиторий
3. Настройки:
   - **Name:** `venom-shop`
   - **Environment:** `Java`
   - **Build Command:** `mvn clean package -DskipTests`
   - **Start Command:** `java -jar target/*.jar`
   - **Plan:** Free

### Шаг 4: Переменные окружения

Добавьте в Environment Variables:

```
SPRING_DATASOURCE_URL=<ваш Internal Database URL>
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=false
```

### Шаг 5: Настройка SSL

1. В настройках сервиса найдите "Custom Domain"
2. Render автоматически предоставляет домен вида `venom-shop.onrender.com`
3. **SSL включается автоматически** ✅
4. Для кастомного домена: добавьте домен → Render автоматически настроит SSL

---

## Вариант 3: Деплой на Fly.io

### Шаг 1: Установка Fly CLI

```bash
# Windows (PowerShell)
iwr https://fly.io/install.ps1 -useb | iex

# Или через Chocolatey
choco install flyctl
```

### Шаг 2: Регистрация

```bash
fly auth signup
```

### Шаг 3: Создание приложения

```bash
fly launch
```

Следуйте инструкциям, Fly.io создаст `fly.toml`

### Шаг 4: Настройка PostgreSQL

```bash
fly postgres create --name venom-shop-db
fly postgres attach venom-shop-db
```

### Шаг 5: Деплой

```bash
fly deploy
```

### Шаг 6: SSL

Fly.io автоматически предоставляет SSL для доменов вида `ваш-проект.fly.dev`

---

## Локальная проверка перед деплоем

### Запуск через Docker Compose

```bash
docker-compose up --build
```

Приложение будет доступно на http://localhost:8080

### Проверка сборки JAR

```bash
mvn clean package -DskipTests
java -jar target/Practos81-1.0-SNAPSHOT.jar
```

---

## Настройка приложения для продакшена

Создайте файл `src/main/resources/application-prod.properties`:

```properties
# Продакшн конфигурация
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

server.port=${PORT:8080}

spring.thymeleaf.cache=true

logging.level.org.springframework.web=WARN
logging.level.org.hibernate.SQL=WARN
```

И обновите `application.properties`:

```properties
# Добавьте в конец файла
spring.profiles.active=${SPRING_PROFILES_ACTIVE:default}
```

---

## Проверка SSL сертификата

После деплоя проверьте:

1. **В браузере:**
   - Откройте сайт
   - Нажмите на 🔒 в адресной строке
   - Проверьте "Certificate" → должен быть Let's Encrypt

2. **Через SSL Labs:**
   - Перейдите на https://www.ssllabs.com/ssltest/
   - Введите ваш домен
   - Проверьте рейтинг (должен быть A или выше)

3. **Через командную строку:**
   ```bash
   openssl s_client -connect ваш-домен.com:443 -servername ваш-домен.com
   ```

---

## Решение проблем

### Проблема: Приложение не запускается

**Решение:**
- Проверьте логи в панели хостинга
- Убедитесь, что переменные окружения установлены правильно
- Проверьте, что порт использует переменную `${PORT}`

### Проблема: База данных не подключается

**Решение:**
- Проверьте Internal Database URL (для Render)
- Убедитесь, что используете правильные credentials
- Проверьте, что БД создана и доступна

### Проблема: SSL не работает

**Решение:**
- Подождите 5-10 минут после создания домена (SSL устанавливается автоматически)
- Проверьте, что домен правильно настроен
- Убедитесь, что используете HTTPS в URL

---

## Что включить в отчет

1. **Скриншоты:**
   - Панель управления хостингом
   - Настройки переменных окружения
   - Настройки SSL/домена
   - Открытый сайт в браузере с HTTPS
   - Проверка SSL сертификата (🔒 в браузере)

2. **Описание шагов:**
   - Какой хостинг выбрали и почему
   - Пошаговое описание деплоя
   - Настройка SSL
   - Проверка работоспособности

3. **Ссылки:**
   - URL вашего сайта
   - Скриншот SSL сертификата

---

## Дополнительные ресурсы

- Railway Docs: https://docs.railway.app
- Render Docs: https://render.com/docs
- Fly.io Docs: https://fly.io/docs
- Let's Encrypt: https://letsencrypt.org

