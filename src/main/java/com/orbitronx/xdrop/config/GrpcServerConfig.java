package com.orbitronx.xdrop.config;

import org.springframework.context.annotation.Configuration;

/**
 * gRPC server configuration for XDrop.
 *
 * The gRPC server is started programmatically in {@link com.orbitronx.xdrop.grpc.ProductGrpcService}
 * via @PostConstruct. This config class is reserved for future gRPC interceptors,
 * TLS configuration, and channel credentials when proto stubs are generated.
 *
 * To enable full gRPC service:
 * 1. Run: mvn generate-sources
 * 2. Uncomment .addService(this) in ProductGrpcService#startGrpcServer()
 * 3. Extend ProductServiceGrpc.ProductServiceImplBase in ProductGrpcService
 */
@Configuration
public class GrpcServerConfig {
    // gRPC server lifecycle is managed by ProductGrpcService @PostConstruct / @PreDestroy
}
