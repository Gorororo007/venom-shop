# 🚀 Быстрый старт: Деплой Venom Shop с SSL/HTTPS

## 📌 Краткая информация

**Задание:** Развернуть Spring Boot приложение на хостинге с SSL/HTTPS

**Проблема:** Указанные в ТЗ хостинги (InfinityFree, Beget и др.) - это PHP-хостинги, они НЕ поддерживают Java.

**Решение:** Используйте **Railway.app** (бесплатно, автоматический SSL)

---

## ⚡ Быстрая инструкция (30 минут)

### 1. Загрузите код на GitHub
```bash
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/ВАШ-USERNAME/venom-shop.git
git push -u origin main
```

### 2. Зарегистрируйтесь на Railway
- Перейдите на https://railway.app
- Войдите через GitHub

### 3. Создайте проект
- "New Project" → "Deploy from GitHub repo"
- Выберите ваш репозиторий

### 4. Добавьте PostgreSQL
- "+ New" → "Database" → "PostgreSQL"

### 5. Настройте переменные окружения
В настройках Java сервиса добавьте:
```
SPRING_DATASOURCE_URL=${{Postgres.DATABASE_URL}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_PROFILES_ACTIVE=prod

(Или скопируйте значения вручную из PostgreSQL → Variables)
```

### 6. Инициализируйте БД
- Откройте PostgreSQL → "Data" → "Query"
- Выполните SQL из `database/schema.sql`

### 7. Получите домен
- Settings → Networking → "Generate Domain"
- **SSL установится автоматически!** ✅

---

## 📚 Подробные инструкции

- **`ИНСТРУКЦИЯ.md`** - пошаговая инструкция на русском
- **`DEPLOYMENT_GUIDE.md`** - подробное руководство (Railway, Render, Fly.io)
- **`REPORT_TEMPLATE.md`** - шаблон отчета

---

## 📸 Для отчета нужно:

1. Скриншот панели Railway
2. Скриншот переменных окружения
3. Скриншот настроек домена/SSL
4. Скриншот работающего сайта с HTTPS (🔒)
5. Скриншот SSL сертификата

---

## ✅ Результат

После выполнения у вас будет:
- ✅ Работающий сайт в интернете
- ✅ HTTPS с автоматическим SSL (Let's Encrypt)
- ✅ Полностью функциональное приложение
- ✅ Готовый отчет

**Время выполнения:** ~30-40 минут

---

## 🆘 Помощь

Если что-то не работает:
1. Проверьте логи в Railway
2. Убедитесь, что все переменные установлены
3. Проверьте, что БД инициализирована
4. Подождите 5-10 минут после изменений

**Удачи!** 🎉

