FROM eclipse-temurin:21-jre-jammy

RUN groupadd --system dgcm \
    && useradd --system --gid dgcm --create-home dgcm

WORKDIR /app

COPY target/identity-service-*.jar /app/identity-service.jar

RUN chown -R dgcm:dgcm /app

USER dgcm

ENV JAVA_OPTS="\
-XX:+UseContainerSupport \
-XX:MaxRAMPercentage=75.0 \
-XX:+ExitOnOutOfMemoryError \
-Djava.security.egd=file:/dev/urandom"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/identity-service.jar"]