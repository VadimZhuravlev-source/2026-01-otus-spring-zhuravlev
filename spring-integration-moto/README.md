# Сборка китайского эндуро на Spring Integration

Домашнее задание по Spring Integration: заводской процесс сборки китайского
эндуро-мотоцикла, описанный на Java DSL.

## Доменная область

Завод получает от дилера заказ с комплектом деталей (рама, двигатель, вилка,
амортизатор, колёса, тормоза, электрика, пластик, выхлоп, цепь), проверяет
комплектность и качество, собирает мотоцикл на одной из линий, проводит
заводские испытания и упаковывает его в транспортный ящик.

| Сущность | Назначение |
|---|---|
| `AssemblyOrder` | заказ: модель, цвет и комплект деталей |
| `Part` | комплектующая: тип, производитель, сорт, цена в CNY |
| `PreparedKit` | подготовленный комплект: VIN, номер рамы, окрашенная рама |
| `LineKit` | комплект, закреплённый за сборочной линией |
| `InstallationTask` / `InstalledPart` | монтажная операция и её результат |
| `Motorcycle` | собранный мотоцикл до испытаний |
| `TestReport` | протокол заводских испытаний |
| `CratedMotorcycle` | мотоцикл в транспортном ящике |
| `AssemblyResult` | итоговый ответ gateway |

Модели и линии:

* **Эндуро 250** → линия A, 250 см³;
* **Эндуро 300** → линия B, 300 см³;
* **Эндуро 450** → линия C, 450 см³.

Комплектующие — от китайских производителей: Zongshen, Lifan, Jincheng,
Qianjiang, Yuanchuang, Kayo, Qingqi и др. Цены комплекта указаны в юанях.

## Схема процесса

```
MotorcycleAssemblyGateway.assemble(AssemblyOrder)
        │
        ▼
assemblyOrdersChannel ──wireTap──▶ assemblyAuditChannel (PublishSubscribe: аудит + статистика)
        │
        ▼
   filter (комплектность + входной контроль) ──discard──▶ reworkChannel ──▶ AssemblyResult(REJECTED)
        │
        ▼
   gateway ──▶ subflow «подготовка»: VIN/рама → покраска → раскладка по участкам
        │
        ▼
   router по модели ──▶ subflow «сборочная линия»:
        │                 ENDURO_250 → Линия A, 250 см³
        │                 ENDURO_300 → Линия B, 300 см³
        │                 ENDURO_450 → Линия C, 450 см³
        ▼
   enrichHeaders (orderId + контекст заказа в заголовках)
        │
        ▼
   split: комплект ──▶ список монтажных операций
        │
        ▼
   install: установка каждой детали (участок + трудозатраты)
        │
        ▼
   aggregate: установленные узлы ──▶ Motorcycle
        │
        ▼
   gateway ──▶ subflow «испытания»: обкатка → тормоза/свет → протокол
        │
        ▼
   упаковка в ящик ──▶ repository ──▶ AssemblyResult(READY_FOR_SHIPMENT) ──▶ ответ gateway
```

## Использованные элементы Spring Integration

* **MessagingGateway** — `MotorcycleAssemblyGateway`;
* **IntegrationFlow (Java DSL)** — `MotoAssemblyConfig#motorcycleAssemblyFlow`;
* **subflow** — подготовка (`gateway(subFlow)`), линии сборки (`router.subFlowMapping`)
  и испытания (`gateway(subFlow)`);
* **wireTap** — копия заказа в аудит;
* **PublishSubscribeChannel** — два независимых подписчика аудита
  (`AuditService` и `AssemblyStatistics`);
* **filter + discardChannel** — входной контроль комплекта;
* **router** — выбор сборочной линии по модели;
* **splitter** — разбиение комплекта на монтажные операции;
* **aggregator** — сборка установленных узлов в мотоцикл
  (корреляция по `orderId` из заголовка);
* **header enricher** — перенос контекста заказа через split/aggregate;
* **service activator** — бизнес-операции и обработчики каналов;
* **errorChannel** — централизованный обработчик ошибок.

Проблемный заказ возвращается из discard-канала как `AssemblyResult` со статусом
`REJECTED`, поэтому gateway сразу получает причину отказа и не ждёт таймаута.

## Запуск

Требования: JDK 17+, Maven 3.6.3+.

```bash
# тесты
mvn test

# демонстрация процесса в консоли
mvn spring-boot:run -Dspring-boot.run.profiles=demo

# сборка исполняемого jar
mvn package
java -jar target/spring-integration-moto-0.0.1-SNAPSHOT.jar --spring.profiles.active=demo
```

Можно использовать Maven Wrapper:

```bash
./mvnw test
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

В `cmd.exe` для корректного отображения русских сообщений в консоли
выполните `chcp 65001` перед запуском.

### Кодировка консоли в IntelliJ IDEA

Приложение пишет логи в UTF-8 (в `application.yml` задано
`logging.charset.console: UTF-8`). Если в консоли IDE вместо русского текста
видно `╨б╨в╨Р╨в╨Ш╨б╨в╨Ш╨Ъ╨Р`, значит IntelliJ декодирует вывод как CP866.
Это не ошибка данных — просто несовпадение кодировок вывода и консоли.

Исправление:

1. `Settings` (`Ctrl+Alt+S`) → `Editor` → `General` → `Console`.
2. В поле `Default Encoding` выберите `UTF-8`.
3. Перезапустите тесты или приложение.

Дополнительно проверьте `Editor` → `File Encodings`: `Global Encoding` и
`Project Encoding` должны быть `UTF-8`.


### Про Maven Central

В корпоративном `~/.m2/settings.xml` прописан HTTPS-репозиторий
`mavennew.diasoft.ru`, сертификат которого не входит в truststore JDK, из-за чего
сборка падает с `PKIX path building failed`. Поэтому в проекте лежит
`maven-settings-central.xml`, а `.mvn/maven.config` подключает его автоматически:

```
-s maven-settings-central.xml
```

Файл настраивает Maven Central (`https://repo.maven.apache.org/maven2`) напрямую.
Если в вашем окружении корпоративный репозиторий работает, удалите
`.mvn/maven.config` или запускайте сборку с явным `-s <ваш-settings.xml>`.

## Структура проекта

```
src/main/java/ru/otus/spring/moto
├── MotoAssemblyApplication.java
├── config
│   ├── MotoChannels.java            # имена каналов
│   ├── MotoHeaders.java             # заголовки контекста заказа
│   └── MotoAssemblyConfig.java      # IntegrationFlow
├── domain                           # AssemblyOrder, Part, Motorcycle, AssemblyResult, ...
├── gateway
│   └── MotorcycleAssemblyGateway.java  # @MessagingGateway
├── runner
│   └── MotoAssemblyDemo.java        # демонстрация (профиль demo)
└── service                          # бизнес-логика и обработчики каналов
```
