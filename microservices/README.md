# UC18 - Spring Boot Microservices

Four services: eureka-server(:8761), api-gateway(:8080), measurement-service(:8081), user-service(:8082).

Startup order: eureka-server -> measurement-service + user-service -> api-gateway

Build: cd microservices && mvn clean package -DskipTests

Test: curl http://localhost:8080/api/convert/length?from=km&to=miles&value=10
