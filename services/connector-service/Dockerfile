FROM openjdk:17-jdk-slim

LABEL maintainer="ESB Modern Team"
LABEL version="1.0.0"
LABEL description="Modern ESB Connector Management Service"

# Install required packages
RUN apt-get update && \
    apt-get install -y curl && \
    rm -rf /var/lib/apt/lists/*

# Create application user
RUN groupadd -r esb && useradd -r -g esb esb

# Set working directory
WORKDIR /app

# Copy jar file
COPY target/connector-service-1.0.0.jar app.jar

# Change ownership to esb user
RUN chown -R esb:esb /app

# Switch to non-root user
USER esb

# Expose port
EXPOSE 8083

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8083/api/v1/connectors/health || exit 1

# JVM options
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Run the application
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=8083 -jar app.jar"]