package com.orbitronx.xdrop.grpc;

import com.orbitronx.xdrop.dto.ProductDto;
import com.orbitronx.xdrop.service.ProductService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * XDrop gRPC Server for the ProductService.
 *
 * This service starts a gRPC server on the configured port (default: 9090).
 * The OrbitronX backend connects to this server to query products, get product
 * details, and record likes via gRPC calls.
 *
 * <h3>Proto stubs activation</h3>
 * Once proto stubs are generated (run {@code mvn generate-sources}), follow these steps:
 * <ol>
 *   <li>Change the class declaration to:
 *       {@code public class ProductGrpcService extends ProductServiceGrpc.ProductServiceImplBase}</li>
 *   <li>Uncomment {@code .addService(this)} in {@link #startGrpcServer()}</li>
 *   <li>Uncomment the three {@code @Override} RPC methods below</li>
 * </ol>
 *
 * <h3>gRPC endpoint</h3>
 * <pre>
 *   host: localhost
 *   port: 9090 (configurable via grpc.server.port)
 * </pre>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductGrpcService {

    @Value("${grpc.server.port}")
    private int grpcPort;

    private final ProductService productService;

    private Server grpcServer;

    @PostConstruct
    public void startGrpcServer() {
        try {
            grpcServer = ServerBuilder.forPort(grpcPort)
                    // Uncomment the line below after running: mvn generate-sources
                    // .addService(this)
                    .build()
                    .start();
            log.info("XDrop gRPC server started on port {}", grpcPort);
            log.info("OrbitronX backend can connect to xdrop-grpc://localhost:{}", grpcPort);
        } catch (Exception e) {
            log.warn("Could not start gRPC server (proto stubs not yet generated): {}", e.getMessage());
            log.warn("Run 'mvn generate-sources' to generate proto stubs, then uncomment .addService(this)");
        }
    }

    @PreDestroy
    public void stopGrpcServer() {
        if (grpcServer != null && !grpcServer.isShutdown()) {
            try {
                grpcServer.shutdown().awaitTermination(5, TimeUnit.SECONDS);
                log.info("XDrop gRPC server stopped gracefully");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                grpcServer.shutdownNow();
                log.warn("XDrop gRPC server forced shutdown");
            }
        }
    }

    // -------------------------------------------------------------------------
    // gRPC RPC implementations (activate after running mvn generate-sources)
    // -------------------------------------------------------------------------

    /*
     * @Override
     * public void listProducts(
     *         com.orbitronx.xdrop.grpc.proto.ListProductsRequest request,
     *         io.grpc.stub.StreamObserver<com.orbitronx.xdrop.grpc.proto.ListProductsResponse> responseObserver) {
     *
     *     int page = request.getPage();
     *     int size = request.getSize() > 0 ? request.getSize() : 20;
     *
     *     List<com.orbitronx.xdrop.model.Product> products =
     *             productService.getAllActiveProducts(page, size);
     *
     *     List<com.orbitronx.xdrop.grpc.proto.Product> protoProducts = products.stream()
     *             .map(this::toProtoProduct)
     *             .toList();
     *
     *     com.orbitronx.xdrop.grpc.proto.ListProductsResponse response =
     *             com.orbitronx.xdrop.grpc.proto.ListProductsResponse.newBuilder()
     *                     .addAllProducts(protoProducts)
     *                     .setTotalCount((int) productService.countActiveProducts())
     *                     .setPage(page)
     *                     .setSize(size)
     *                     .build();
     *
     *     responseObserver.onNext(response);
     *     responseObserver.onCompleted();
     * }
     */

    /*
     * @Override
     * public void getProduct(
     *         com.orbitronx.xdrop.grpc.proto.GetProductRequest request,
     *         io.grpc.stub.StreamObserver<com.orbitronx.xdrop.grpc.proto.GetProductResponse> responseObserver) {
     *
     *     try {
     *         long productId = Long.parseLong(request.getProductId());
     *         ProductDto dto = productService.getById(productId);
     *
     *         com.orbitronx.xdrop.grpc.proto.GetProductResponse response =
     *                 com.orbitronx.xdrop.grpc.proto.GetProductResponse.newBuilder()
     *                         .setProduct(toProtoProductFromDto(dto))
     *                         .setFound(true)
     *                         .build();
     *
     *         responseObserver.onNext(response);
     *     } catch (com.orbitronx.xdrop.exception.ResourceNotFoundException e) {
     *         com.orbitronx.xdrop.grpc.proto.GetProductResponse response =
     *                 com.orbitronx.xdrop.grpc.proto.GetProductResponse.newBuilder()
     *                         .setFound(false)
     *                         .build();
     *         responseObserver.onNext(response);
     *     }
     *     responseObserver.onCompleted();
     * }
     */

    /*
     * @Override
     * public void likeProduct(
     *         com.orbitronx.xdrop.grpc.proto.LikeProductRequest request,
     *         io.grpc.stub.StreamObserver<com.orbitronx.xdrop.grpc.proto.LikeProductResponse> responseObserver) {
     *
     *     try {
     *         long productId = Long.parseLong(request.getProductId());
     *         long userId = Long.parseLong(request.getUserId());
     *         ProductDto updated = productService.likeProduct(productId, userId);
     *
     *         com.orbitronx.xdrop.grpc.proto.LikeProductResponse response =
     *                 com.orbitronx.xdrop.grpc.proto.LikeProductResponse.newBuilder()
     *                         .setSuccess(true)
     *                         .setNewLikeCount(updated.getLikes())
     *                         .build();
     *
     *         responseObserver.onNext(response);
     *     } catch (Exception e) {
     *         com.orbitronx.xdrop.grpc.proto.LikeProductResponse response =
     *                 com.orbitronx.xdrop.grpc.proto.LikeProductResponse.newBuilder()
     *                         .setSuccess(false)
     *                         .setNewLikeCount(0)
     *                         .build();
     *         responseObserver.onNext(response);
     *     }
     *     responseObserver.onCompleted();
     * }
     */

    // -------------------------------------------------------------------------
    // Proto mapping helpers (activate after running mvn generate-sources)
    // -------------------------------------------------------------------------

    /*
     * private com.orbitronx.xdrop.grpc.proto.Product toProtoProduct(
     *         com.orbitronx.xdrop.model.Product p) {
     *     return com.orbitronx.xdrop.grpc.proto.Product.newBuilder()
     *             .setId(String.valueOf(p.getId()))
     *             .setName(p.getName() != null ? p.getName() : "")
     *             .setDescription(p.getDescription() != null ? p.getDescription() : "")
     *             .setPrice(p.getPrice())
     *             .setOriginalPrice(p.getOriginalPrice() != null ? p.getOriginalPrice() : 0.0)
     *             .setCategory(p.getCategory() != null ? p.getCategory() : "")
     *             .setSellerName(p.getSellerName() != null ? p.getSellerName() : "")
     *             .setSellerVerified(p.isSellerVerified())
     *             .setRating(p.getRating())
     *             .setReviewCount(p.getReviewCount())
     *             .setLikes(p.getLikes())
     *             .setComments(p.getComments())
     *             .setStatus(p.getStatus() != null ? p.getStatus() : "")
     *             .setVideoUrl(p.getVideoUrl() != null ? p.getVideoUrl() : "")
     *             .setThumbnailUrl(p.getThumbnailUrl() != null ? p.getThumbnailUrl() : "")
     *             .build();
     * }
     *
     * private com.orbitronx.xdrop.grpc.proto.Product toProtoProductFromDto(ProductDto dto) {
     *     return com.orbitronx.xdrop.grpc.proto.Product.newBuilder()
     *             .setId(String.valueOf(dto.getId()))
     *             .setName(dto.getName() != null ? dto.getName() : "")
     *             .setDescription(dto.getDescription() != null ? dto.getDescription() : "")
     *             .setPrice(dto.getPrice())
     *             .setOriginalPrice(dto.getOriginalPrice() != null ? dto.getOriginalPrice() : 0.0)
     *             .setCategory(dto.getCategory() != null ? dto.getCategory() : "")
     *             .setSellerName(dto.getSellerName() != null ? dto.getSellerName() : "")
     *             .setSellerVerified(dto.isSellerVerified())
     *             .setRating(dto.getRating())
     *             .setReviewCount(dto.getReviewCount())
     *             .setLikes(dto.getLikes())
     *             .setComments(dto.getComments())
     *             .setStatus(dto.getStatus() != null ? dto.getStatus() : "")
     *             .setVideoUrl(dto.getVideoUrl() != null ? dto.getVideoUrl() : "")
     *             .setThumbnailUrl(dto.getThumbnailUrl() != null ? dto.getThumbnailUrl() : "")
     *             .build();
     * }
     */
}
