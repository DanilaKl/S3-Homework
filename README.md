## Запуск приложения

Команда запуска:

```shell
./gradlew bootRun
```
Настройки подключения:

Файл application.yaml

```yaml
app:
  s3:
    endpoint: http://localhost:9000
    region: eu-central-1
    bucket: my-service-bucket
    access-key: minioadmin
    secret-key: minioadmin
    prefix: files # Префикс, добавляющийся в начало ключа для объекта 
```


## Загрузка файла

Post-запрос, где:

- Content-Type: multipart/form-data
- Content-Disposition: form-data; name="file"; filename={ НАЗВАНИЕ ФАЙЛА }
