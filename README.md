# 🏠 Розумний дім — Облік електроприладів

## Опис

Десктопний застосунок для обліку, аналізу та керування домашніми електроприладами у квартирі. Дозволяє додавати, редагувати, видаляти прилади, підключати/відключати їх, переглядати аналітику споживання, сортувати та шукати за параметрами. Дані зберігаються у SQLite, інтерфейс — JavaFX.

---

## Основні можливості
- ➕ Додавання, редагування, видалення електроприладів
- 🔌 Вкл/Вимк приладу (контроль ліміту автомату)
- 📊 Аналітика споживання (статистика, топ-3)
- ⬆️ Сортування за потужністю
- 🔍 Пошук за діапазоном потужності
- ⚙️ Налаштування квартири (кімнати, ліміт)
- Логування усіх дій (Log4j2)

---

## Швидкий старт

### 1. Вимоги
- Java 21 (JDK 25.0.2)
- Maven 3.9+
- Windows 10+ (або macOS/Linux — ручний запуск)

### 2. Збірка
```sh
mvn clean compile
```

### 3. Запуск
- **Windows:**
  - PowerShell: `./run.ps1`
  - CMD: `run.bat`
- **macOS/Linux:**
  - `mvn javafx:run`
  - або вручну (див. нижче)

### 4. Ручний запуск (JavaFX)
```sh
java --module-path <шлях_до_JavaFX_JARs> --add-modules javafx.controls,javafx.fxml -cp target/classes ua.lpnu.homeappliances.App
```

---

## Структура проекту
```
home_appliances/
├── pom.xml
├── src/
│   ├── main/java/ua/lpnu/homeappliances/...
│   ├── main/resources/
│   └── test/java/ua/lpnu/homeappliances/...
├── logs/
├── home_appliances.db
├── run.ps1, run.bat
└── README.md
```

---

## Архітектура
- **Модулі:** JPMS (module-info.java)
- **UI:** JavaFX 21.0.2
- **БД:** SQLite (JDBC)
- **Логування:** Log4j2 + SLF4J
- **Тести:** JUnit 5, Mockito
- **Покриття:** JaCoCo (≥90%)

---

## Тестування
- `mvn verify` — запуск тестів з покриттям
- Звіт: `target/site/jacoco/index.html`

---

## База даних
- SQLite, файл `home_appliances.db`
- Таблиці: `appliance`, `apartment_settings`
- Дані зберігаються між сеансами

---

## Логування
- Всі дії: `logs/home-appliances.log`
- Критичні: `logs/home-appliances-critical.log`
- Помилки `ERROR` / `FATAL` тепер надсилаються на email, якщо налаштований SMTP

### Налаштування email-повідомлень
Запуск з SMTP-параметрами:
```sh
mvn -Dmail.smtp.host=smtp.gmail.com \
    -Dmail.smtp.port=587 \
    -Dmail.smtp.user=your@email.com \
    -Dmail.smtp.password=yourpassword \
    -Dmail.to=admin@email.com \
    javafx:run
```
Якщо `mail.smtp.password` не заданий, надсилання email пропускається.