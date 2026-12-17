plugins {
    id("java")
    id("io.spring.dependency-management") version "1.1.7"
    id("org.springframework.boot") version "4.1.3"
    id("com.google.protobuf") version "0.10.1"
    id("org.flywaydb.flyway") version "13.14.0"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    google()
}

sourceSets {
    main {
        java {
            srcDir("build/generated/source/proto/main/grpc")
        }
    }
}

dependencies {
    // Миграции
    implementation("org.flywaydb:flyway-core")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")

    // Работа с JWT
    implementation("io.jsonwebtoken:jjwt-api:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-impl:0.13.0")
    runtimeOnly("io.jsonwebtoken:jjwt-jackson:0.13.0")

    //Работа с хэшированием паролей
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")

    // Валидация
    implementation("jakarta.validation:jakarta.validation-api:3.1.1")
    implementation("build.buf:protovalidate:1.3.0")

    // Драйвер PostgreSQL
    implementation("org.postgresql:postgresql:42.7.15")

    //GRPc
    implementation("org.springframework.boot:spring-boot-starter-grpc-server")
    implementation("io.grpc:grpc-stub:1.86.0")

    // Bucket4j
    implementation("com.bucket4j:bucket4j_jdk17-core:8.23.0")

    //Caffeine
    implementation("com.github.ben-manes.caffeine:caffeine:3.1.8")

    // protobuf
    implementation("com.google.protobuf:protobuf-java:4.36.2")
    implementation("io.grpc:grpc-protobuf:1.86.0")
    implementation("com.google.api.grpc:proto-google-common-protos:2.82.0")

    // Spring-boot
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.security:spring-security-crypto")


    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok:1.18.48")
    annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")

    // MapStruct
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
    

    // Tests
    testImplementation("com.google.truth:truth:1.4.5")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.20.0")
    testImplementation("io.grpc:grpc-inprocess:1.86.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

protobuf {
    protoc {
        artifact = "com.google.protobuf:protoc:4.36.2"
    }
    plugins {
        maybeCreate("grpc").apply {
            artifact = "io.grpc:protoc-gen-grpc-java:1.86.0"
        }
    }
    generateProtoTasks {
        all().forEach { task ->
            task.plugins {
                maybeCreate("grpc")
            }
        }
    }
}


tasks.test {
    useJUnitPlatform()
}