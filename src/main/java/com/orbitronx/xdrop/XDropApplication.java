package com.orbitronx.xdrop;

import com.orbitronx.xdrop.model.Order;
import com.orbitronx.xdrop.model.OrderItem;
import com.orbitronx.xdrop.model.Product;
import com.orbitronx.xdrop.model.Role;
import com.orbitronx.xdrop.model.User;
import com.orbitronx.xdrop.repository.OrderRepository;
import com.orbitronx.xdrop.repository.ProductRepository;
import com.orbitronx.xdrop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootApplication
@Slf4j
@RequiredArgsConstructor
public class XDropApplication {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(XDropApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            log.info("Seeding XDrop database...");

            // --- Users ---
            User seller = User.builder()
                    .username("seller1")
                    .email("seller1@xdrop.com")
                    .password(passwordEncoder.encode("seller123"))
                    .role(Role.SELLER)
                    .fullName("Alex Rivera")
                    .verified(true)
                    .createdAt(LocalDateTime.now())
                    .build();

            User buyer = User.builder()
                    .username("buyer1")
                    .email("buyer1@xdrop.com")
                    .password(passwordEncoder.encode("buyer123"))
                    .role(Role.USER)
                    .fullName("Jordan Lee")
                    .verified(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            seller = userRepository.save(seller);
            buyer = userRepository.save(buyer);
            log.info("Seeded users: seller1, buyer1");

            // --- Products ---
            Product p1 = Product.builder()
                    .name("AirPods Pro Max Clone")
                    .description("Premium wireless over-ear headphones with active noise cancellation. " +
                            "Delivers studio-quality sound with 30-hour battery life and spatial audio support. " +
                            "Compatible with all Bluetooth 5.0 devices.")
                    .price(89.99)
                    .originalPrice(129.99)
                    .category("Electronics")
                    .videoUrl("https://cdn.xdrop.com/videos/airpods-pro-max-clone.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/airpods-pro-max-clone.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.7)
                    .reviewCount(2340)
                    .likes(15200)
                    .comments(430)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Product p2 = Product.builder()
                    .name("Limited Sneaker Drop 2024")
                    .description("Exclusive limited-edition streetwear sneakers featuring a bold colorway " +
                            "and premium suede upper. Only 500 pairs worldwide. Sizes 6–13 available. " +
                            "Ships in original box with certificate of authenticity.")
                    .price(149.99)
                    .originalPrice(199.99)
                    .category("Fashion")
                    .videoUrl("https://cdn.xdrop.com/videos/limited-sneaker-drop-2024.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/limited-sneaker-drop-2024.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.9)
                    .reviewCount(870)
                    .likes(20100)
                    .comments(1200)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Product p3 = Product.builder()
                    .name("Smart Watch Ultra X")
                    .description("Next-generation smartwatch with AMOLED display, GPS, heart rate monitor, " +
                            "blood oxygen sensor, and 7-day battery life. Water-resistant up to 50m. " +
                            "Supports iOS and Android with 100+ workout modes.")
                    .price(199.99)
                    .originalPrice(279.99)
                    .category("Electronics")
                    .videoUrl("https://cdn.xdrop.com/videos/smart-watch-ultra-x.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/smart-watch-ultra-x.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.6)
                    .reviewCount(4980)
                    .likes(18700)
                    .comments(760)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Product p4 = Product.builder()
                    .name("Minimalist Leather Backpack")
                    .description("Handcrafted full-grain leather backpack with a clean, minimalist design. " +
                            "Features a padded 15\" laptop compartment, hidden anti-theft pocket, and " +
                            "adjustable straps. Available in black, tan, and cognac.")
                    .price(69.99)
                    .originalPrice(99.99)
                    .category("Fashion")
                    .videoUrl("https://cdn.xdrop.com/videos/minimalist-leather-backpack.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/minimalist-leather-backpack.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.8)
                    .reviewCount(1560)
                    .likes(9300)
                    .comments(290)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Product p5 = Product.builder()
                    .name("Portable Bluetooth Speaker")
                    .description("360-degree surround sound speaker with 20W output, IPX7 waterproof rating, " +
                            "and 24-hour playtime. Built-in microphone for hands-free calls. " +
                            "Pairs with two devices simultaneously via Bluetooth 5.2.")
                    .price(49.99)
                    .originalPrice(79.99)
                    .category("Electronics")
                    .videoUrl("https://cdn.xdrop.com/videos/portable-bluetooth-speaker.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/portable-bluetooth-speaker.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.5)
                    .reviewCount(3210)
                    .likes(11400)
                    .comments(510)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            Product p6 = Product.builder()
                    .name("Vitamin C Glow Serum Kit")
                    .description("Complete brightening skincare kit with 20% Vitamin C serum, hyaluronic acid " +
                            "moisturizer, and SPF 50 sunscreen. Dermatologist-tested, cruelty-free, and " +
                            "suitable for all skin types. Visible results in 2 weeks.")
                    .price(39.99)
                    .originalPrice(59.99)
                    .category("Beauty")
                    .videoUrl("https://cdn.xdrop.com/videos/vitamin-c-glow-serum-kit.mp4")
                    .thumbnailUrl("https://cdn.xdrop.com/thumbnails/vitamin-c-glow-serum-kit.jpg")
                    .sellerId(seller.getId())
                    .sellerName(seller.getFullName())
                    .sellerVerified(seller.isVerified())
                    .rating(4.4)
                    .reviewCount(5000)
                    .likes(13600)
                    .comments(890)
                    .status("ACTIVE")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            List<Product> products = productRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6));
            log.info("Seeded {} products", products.size());

            // --- Orders ---
            Order order1 = Order.builder()
                    .userId(buyer.getId())
                    .status("DELIVERED")
                    .totalAmount(p1.getPrice() + p5.getPrice())
                    .shippingAddress("123 Main St, San Francisco, CA 94102")
                    .paymentMethod("CREDIT_CARD")
                    .createdAt(LocalDateTime.now().minusDays(7))
                    .updatedAt(LocalDateTime.now().minusDays(2))
                    .build();

            order1 = orderRepository.save(order1);

            OrderItem item1a = OrderItem.builder()
                    .orderId(order1.getId())
                    .productId(p1.getId())
                    .productName(p1.getName())
                    .quantity(1)
                    .price(p1.getPrice())
                    .build();

            OrderItem item1b = OrderItem.builder()
                    .orderId(order1.getId())
                    .productId(p5.getId())
                    .productName(p5.getName())
                    .quantity(1)
                    .price(p5.getPrice())
                    .build();

            order1.setItems(List.of(item1a, item1b));
            orderRepository.save(order1);

            Order order2 = Order.builder()
                    .userId(buyer.getId())
                    .status("CONFIRMED")
                    .totalAmount(p2.getPrice())
                    .shippingAddress("456 Oak Ave, Los Angeles, CA 90001")
                    .paymentMethod("PAYPAL")
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .updatedAt(LocalDateTime.now())
                    .build();

            order2 = orderRepository.save(order2);

            OrderItem item2a = OrderItem.builder()
                    .orderId(order2.getId())
                    .productId(p2.getId())
                    .productName(p2.getName())
                    .quantity(1)
                    .price(p2.getPrice())
                    .build();

            order2.setItems(List.of(item2a));
            orderRepository.save(order2);

            log.info("Seeded 2 sample orders");
            log.info("XDrop database seeding complete.");
        };
    }
}
