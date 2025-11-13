# Modern ESB

Lightweight Enterprise Service Bus built for modern cloud environments. Designed for high-throughput messaging with low latency.

## Overview

This is a modern take on the classic ESB pattern. Instead of heavy legacy systems, it uses Spring Boot, Kafka, and Kubernetes to deliver enterprise integration capabilities that scale.

- **Fast**: <5ms latency, 1M+ msg/sec throughput
- **Cloud-native**: Built for Kubernetes with proper service mesh
- **Extensible**: Easy to add new connectors and transformations
- **Telco-ready**: Specifically designed with telecom protocols in mind

## Quick Start

Make sure you have Docker and Java 17+ installed:

```bash
# Build everything
./build-all.sh

# Run with Docker Compose
docker-compose -f docker-compose.full.yml up -d

# Check services are running
docker ps
```

The services will be available on their respective ports (8082-8085 for the core services).

## What's Inside

- **Message Router**: Content-based routing with reactive streams
- **Connectors**: HTTP, TCP, UDP, gRPC, WebSocket adapters
- **Transformations**: Message format conversion and validation
- **Telco Protocols**: SS7, Diameter, SIP/RTP, SNMP, GTP support
- **Observability**: Prometheus metrics + Grafana dashboards

## Contributing

Open to contributions! Just fork and submit a PR. Check the issues if you're looking for something to work on.

## License

MIT