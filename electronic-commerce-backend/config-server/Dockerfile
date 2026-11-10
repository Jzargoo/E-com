FROM amazoncorretto:21-alpine3.21-jdk AS build

LABEL authors="jzargo"

WORKDIR /application

ARG JAVA_FILE=build/libs/*-application.jar

COPY ${JAVA_FILE} application.jar

RUN java -Djarmode=layertools  -jar application.jar extract

FROM amazoncorretto:21-alpine3.21-jdk

WORKDIR /application

COPY --from=build /application/dependencies/ ./
COPY --from=build /application/spring-boot-loader/ ./
COPY --from=build /application/snapshot-dependencies/ ./
COPY --from=build /application/application/ ./

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]