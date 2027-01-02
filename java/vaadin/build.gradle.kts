// TreeMap in Vaadin Flow: the Web Component <macrofocus-treemap> as a Java component (TreeMap.java), in a Spring Boot
// application. ./gradlew bootRun, then http://localhost:8080
plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    id("com.vaadin") version "25.4.1"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("com.vaadin:vaadin-bom:25.4.1"))
    implementation("com.vaadin:vaadin-spring-boot-starter")
    // The development server of Vaadin (bootRun), left out of the production build (./gradlew build -Pvaadin.productionMode)
    developmentOnly(platform("com.vaadin:vaadin-bom:25.4.1"))
    developmentOnly("com.vaadin:vaadin-dev")
}

tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}
