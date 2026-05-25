package com.ex4;

import com.ex4.entity.Order;
import com.ex4.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Ex4Application {

    public static void main(String[] args) {
        SpringApplication.run(Ex4Application.class, args);
    }

    @Bean
    public CommandLineRunner seedData(OrderRepository orderRepository) {
        return args -> {
            if (orderRepository.count() == 0) {
                Order order1 = Order.builder()
                        .totalAmount(250.0)
                        .discountAmount(0.0)
                        .finalAmount(250.0)
                        .build();

                Order order2 = Order.builder()
                        .totalAmount(1000.0)
                        .discountAmount(0.0)
                        .finalAmount(1000.0)
                        .build();

                orderRepository.save(order1);
                orderRepository.save(order2);
                System.out.println("----- Seeded 2 test orders in H2 database (ID: 1, 2) -----");
            }
        };
    }
}
