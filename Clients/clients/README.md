# Микросервис авторизации и управления пользователями

## Архитектура и структура проекта
* Архитектура: Чистая гексагональная архитектура(DDD)

* Стек: Java 25, Spring 4, gRPC, PostgreSQL, Redis, protobuf, Bucket4j, Flyway, Hibernate
```
+---main
|   +---java
|   |   +---app
|   |   |   |   Application.java <- главынй класс(точка входа)
|   |   |   |   
|   |   |   +---api
|   |   |   |   \---grpc <- Транспортный слов (gRPC)
|   |   |   |       +---advice <- Обработчик ошибок
|   |   |   |       |       GlobalExceptionHandler.java
|   |   |   |       |       
|   |   |   |       +---endpoints <- Реализация gRPC сервисов
|   |   |   |       |   +---admin
|   |   |   |       |   |       AdminGrpcServiceImpl.java
|   |   |   |       |   |       
|   |   |   |       |   +---base
|   |   |   |       |   |       AuthGrpcService.java
|   |   |   |       |   |       UserGrpcService.java
|   |   |   |       |   |       
|   |   |   |       |   +---client
|   |   |   |       |   |       ClientAuthGrpcServiceImpl.java
|   |   |   |       |   |       ClientGrpcServiceImpl.java
|   |   |   |       |   |       
|   |   |   |       |   +---employee
|   |   |   |       |   |       EmployeeAuthGrpcServiceImpl.java
|   |   |   |       |   |       EmployeeGrpcServiceImpl.java
|   |   |   |       |   |       
|   |   |   |       |   \---token
|   |   |   |       |           TokenGrpcServiceImpl.java
|   |   |   |       |           
|   |   |   |       +---interceptor <- Перехватчики
|   |   |   |       |   |   AuthInterceptor.java
|   |   |   |       |   |   IpRateLimitInterceptor.java
|   |   |   |       |   |   ValidateInterceptor.java
|   |   |   |       |   |   
|   |   |   |       |   +---exception
|   |   |   |       |   |       InvalidTokenException.java
|   |   |   |       |   |       NoAccessException.java
|   |   |   |       |   |       NoHeaderException.java
|   |   |   |       |   |       
|   |   |   |       |   +---properties
|   |   |   |       |   |       AuthProperties.java
|   |   |   |       |   |       RateLimitProperties.java
|   |   |   |       |   |       
|   |   |   |       |   \---utils 
|   |   |   |       |           AccessPolicy.java
|   |   |   |       |           BearerExtractor.java
|   |   |   |       |           
|   |   |   |       +---mapper <- Мапперы для gRPC
|   |   |   |       |   |   ClientGrpcMapper.java
|   |   |   |       |   |   EmployeeGrpcMapper.java
|   |   |   |       |   |   TokenGrpcMapper.java
|   |   |   |       |   |   
|   |   |   |       |   +---base
|   |   |   |       |   |       BaseAuthMapper.java
|   |   |   |       |   |       BaseCollectionGrpcMapper.java
|   |   |   |       |   |       BaseRegisterGrpcMapper.java
|   |   |   |       |   |       BaseUserGrpcMapper.java
|   |   |   |       |   |       
|   |   |   |       |   +---collection
|   |   |   |       |   |       ClientCollectionGrpcMapper.java
|   |   |   |       |   |       EmployeeCollectionGrpcMapper.java
|   |   |   |       |   |       
|   |   |   |       |   +---config
|   |   |   |       |   |       GrpcMapperConfig.java
|   |   |   |       |   |       
|   |   |   |       |   \---register
|   |   |   |       |           ClientRegisterGrpcMapper.java
|   |   |   |       |           EmployeeRegisterGrpcMapper.java
|   |   |   |       |           
|   |   |   |       \---support
|   |   |   |               ContextHelper.java
|   |   |   |               
|   |   |   +---application <- Application слой
|   |   |   |   +---cases
|   |   |   |   |   +---admin
|   |   |   |   |   |   |   AdminCases.java
|   |   |   |   |   |   |   
|   |   |   |   |   |   \---commands
|   |   |   |   |   |           EmployeeRegisterCommand.java
|   |   |   |   |   |           
|   |   |   |   |   +---auth
|   |   |   |   |   |   |   ClientRegistrationCase.java
|   |   |   |   |   |   |   
|   |   |   |   |   |   +---base
|   |   |   |   |   |   |       UserAuthCases.java
|   |   |   |   |   |   |       
|   |   |   |   |   |   \---commands
|   |   |   |   |   |           ChangePasswordCommand.java
|   |   |   |   |   |           LoginCommand.java
|   |   |   |   |   |           RegisterCommand.java
|   |   |   |   |   |           ResetPasswordCommand.java
|   |   |   |   |   |           ResetTokenCommand.java
|   |   |   |   |   |           
|   |   |   |   |   +---token
|   |   |   |   |   |   |   TokenCases.java
|   |   |   |   |   |   |   
|   |   |   |   |   |   \---results
|   |   |   |   |   |           TokenPair.java
|   |   |   |   |   |           
|   |   |   |   |   \---user
|   |   |   |   |       +---base
|   |   |   |   |       |       UserCases.java
|   |   |   |   |       |       
|   |   |   |   |       +---commands
|   |   |   |   |       |       EditCommand.java
|   |   |   |   |       |       
|   |   |   |   |       \---results
|   |   |   |   |               BaseUserResult.java
|   |   |   |   |               ClientResult.java
|   |   |   |   |               
|   |   |   |   +---config
|   |   |   |   |       CasesConfig.java
|   |   |   |   |       
|   |   |   |   \---mapper <- Application маппер
|   |   |   |       +---admin
|   |   |   |       |       AdminCommandMapper.java
|   |   |   |       |       
|   |   |   |       +---base
|   |   |   |       |       RegisterCommandMapper.java
|   |   |   |       |       UserCommandMapper.java
|   |   |   |       |       UserResultMapper.java
|   |   |   |       |       
|   |   |   |       +---client
|   |   |   |       |       ClientCommandMapper.java
|   |   |   |       |       ClientRegisterCommandMapper.java
|   |   |   |       |       ClientResultMapper.java
|   |   |   |       |       
|   |   |   |       +---config
|   |   |   |       |       ApplicationMapperConfig.java
|   |   |   |       |       
|   |   |   |       \---employee
|   |   |   |               EmployeeCommandMapper.java
|   |   |   |               EmployeeResultMapper.java
|   |   |   |               
|   |   |   +---domain <- Бизнес-логика
|   |   |   |   +---exceptions <- Исключения
|   |   |   |   |       InvalidDataException.java
|   |   |   |   |       NotFoundException.java
|   |   |   |   |       PasswordMatchesException.java
|   |   |   |   |       
|   |   |   |   +---model <- Классы бизнес-логики
|   |   |   |   |   |   AccessToken.java
|   |   |   |   |   |   Client.java
|   |   |   |   |   |   Employee.java
|   |   |   |   |   |   RefreshToken.java
|   |   |   |   |   |   Role.java
|   |   |   |   |   |   
|   |   |   |   |   \---base
|   |   |   |   |           BaseModel.java
|   |   |   |   |           BaseTokenModel.java
|   |   |   |   |           BaseUserModel.java
|   |   |   |   |           
|   |   |   |   +---port <- Порты
|   |   |   |   |   +---notification
|   |   |   |   |   |       EmailSender.java
|   |   |   |   |   |       
|   |   |   |   |   +---repository
|   |   |   |   |   |   |   RefreshTokenRepository.java
|   |   |   |   |   |   |   
|   |   |   |   |   |   \---base
|   |   |   |   |   |           BaseRepository.java
|   |   |   |   |   |           BaseUserRepository.java
|   |   |   |   |   |           
|   |   |   |   |   +---security
|   |   |   |   |   |       Authenticator.java
|   |   |   |   |   |       PasswordGenerator.java
|   |   |   |   |   |       PasswordHasher.java
|   |   |   |   |   |       TokenProvider.java
|   |   |   |   |   |       
|   |   |   |   |   \---storage
|   |   |   |   |       \---base
|   |   |   |   |               BaseStorageRepository.java
|   |   |   |   |               
|   |   |   |   +---service <- Базовые сервисы и реализации
|   |   |   |   |   +---auth
|   |   |   |   |   |       AuthService.java
|   |   |   |   |   |       
|   |   |   |   |   \---base
|   |   |   |   |           BasePasswordResetTokenService.java
|   |   |   |   |           BaseUserService.java
|   |   |   |   |           PasswordResetTokenService.java
|   |   |   |   |           UserService.java
|   |   |   |   |           
|   |   |   |   \---util
|   |   |   |           TokenHasher.java
|   |   |   |           
|   |   |   \---infrastructure <- Инфраструктурный словй
|   |   |       +---config
|   |   |       |       RepositoryConfig.java
|   |   |       |       ServiceConfig.java
|   |   |       |       
|   |   |       +---notification <- Отправка email
|   |   |       |   \---adapter
|   |   |       |           EmailSenderAdapter.java
|   |   |       |           
|   |   |       +---persistence <- Работы с БД и сущностями
|   |   |       |   +---adapter
|   |   |       |   |   |   RefreshTokenRepositoryAdapter.java
|   |   |       |   |   |   ResetTokenRedisRepository.java
|   |   |       |   |   |   
|   |   |       |   |   \---base
|   |   |       |   |           BaseRepositoryAdapter.java
|   |   |       |   |           BaseUserRepositoryAdapter.java
|   |   |       |   |           
|   |   |       |   +---entity
|   |   |       |   |   |   ClientEntity.java
|   |   |       |   |   |   EmployeeEntity.java
|   |   |       |   |   |   RefreshTokenEntity.java
|   |   |       |   |   |   
|   |   |       |   |   \---base
|   |   |       |   |           BaseAuditableEntity.java
|   |   |       |   |           BaseEntity.java
|   |   |       |   |           BaseUserEntity.java
|   |   |       |   |           
|   |   |       |   +---jpa
|   |   |       |   |   |   ClientJpaRepository.java
|   |   |       |   |   |   EmployeeJpaRepository.java
|   |   |       |   |   |   RefreshTokenJpaRepository.java
|   |   |       |   |   |   
|   |   |       |   |   \---base
|   |   |       |   |           EmailSearchableRepository.java
|   |   |       |   |           
|   |   |       |   \---mapper
|   |   |       |       |   BasePersistenceMapper.java
|   |   |       |       |   BaseUserPersistenceMapper.java
|   |   |       |       |   ClientPersistenceMapper.java
|   |   |       |       |   CommonTypeMapper.java
|   |   |       |       |   EmployeePersistenceMapper.java
|   |   |       |       |   RefreshTokenPersistenceMapper.java
|   |   |       |       |   
|   |   |       |       \---config
|   |   |       |               PersistenceMapperConfig.java
|   |   |       |               
|   |   |       +---redis <- Работы с Redis
|   |   |       |   \---adapter
|   |   |       |       |   AccessTokenRedisRepository.java
|   |   |       |       |   
|   |   |       |       \---base
|   |   |       |               BaseRedisAdapter.java
|   |   |       |               
|   |   |       \---security <- Работа с токенами и паролями
|   |   |           +---adapter
|   |   |           |   |   AccessJwtProviderAdapter.java
|   |   |           |   |   AuthenticatorAdapter.java
|   |   |           |   |   PasswordGeneratorAdapter.java
|   |   |           |   |   PasswordHasherAdapter.java
|   |   |           |   |   RefreshJwtProviderAdapter.java
|   |   |           |   |   
|   |   |           |   \---base
|   |   |           |           BaseJwtProviderAdapter.java
|   |   |           |           
|   |   |           \---config
|   |   |                   SecurityConfig.java
|   |   |                   
|   |   \---db <- Java миграции
|   |       \---migration
|   |               V3__Create_Admin_User.java
|   |               
|   +---proto <- Protobuf контракты
|   |   +---admin
|   |   |       admin.proto
|   |   |       
|   |   +---client
|   |   |       auth.proto
|   |   |       client.proto
|   |   |       
|   |   +---common
|   |   |       AuthMessages.proto
|   |   |       TokenMessages.proto
|   |   |       UserMessages.proto
|   |   |       
|   |   +---employee
|   |   |       auth.proto
|   |   |       employee.proto
|   |   |       
|   |   \---token
|   |           token.proto
|   |           
|   \---resources
|       |   application.yml <- Общий конфиг
|       |   
|       \---db
|           \---migration <- SQL миграции
|                   V1__create_clients_table.sql
|                   V2__create_employees_table.sql
|                   V4__create_refresh_token_table.sql
|                   
\---test <- Тесты
    +---java
    |   \---app
    |       \---api
    |           \---grpc
    |               +---interceptor
    |               |   |   AuthInterceptorTest.java
    |               |   |   IpRateLimitInterceptorTest.java
    |               |   |   ValidateInterceptorTest.java
    |               |   |   
    |               |   +---properties
    |               |   |       AuthPropertiesTest.java
    |               |   |       
    |               |   \---utils
    |               |           AccessPolicyTest.java
    |               |           BearerExtractorTest.java
    |               |           
    |               +---support
    |               |       ContextHelperTest.java
    |               |       
    |               \---testutil
    |                       GrpcTestCalls.java
    |                       RecordingStreamObserver.java
    |                       TestContexts.java
    |                       
    \---resources
```

## Быстрый старт

Для запуска проекта необходим `.env`, в проекте есть шаблон `.env.example` для корректной работы проекта необходимо подставить в плейсхолдеры корректные значения. После этого можно запустить Docker контейнеры.
```bash
docker compose up -d --build
```
После запуска сервис доступен по адресу: `127.0.0.1:9090`

__Важно!__ сервис работает только по протоколу gRPС.

При первом запуске в БД добавится пользователь с ролью ADMIN, по умолчанию(если не менять `.env.example`) данные пользователя:

* email: `example@example.com`

* password : `Admin`

Войти можно с помощью метода `EmployeeAuthService/Login`

__Рекомендуется сменить данные в `.env.example` на более надежные__

## Тесты

В проекте есть только тесты gRPC слоя.

Для запуска тестов:

* Windows

```PowerShell
./gradlew.bat test
```

* Linux/Mac

```bash
./gradlew test
```