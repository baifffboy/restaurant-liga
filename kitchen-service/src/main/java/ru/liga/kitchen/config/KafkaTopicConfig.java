package ru.liga.kitchen.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import ru.liga.kitchen.kafka.KafkaTopics;

/**
 * Создание всех топиков обмена официант-кухня при старте приложения (через KafkaAdmin).
 * Топики объявлены в обоих сервисах, чтобы не зависеть от порядка запуска.
 * Одна партиция: сообщения по заказам обрабатываются строго по порядку.
 */
@Configuration
public class KafkaTopicConfig {

    private static final int PARTITIONS = 1;

    /**
     * Топик заказов, которые официант отправляет на кухню.
     *
     * @return описание топика
     */
    @Bean
    public NewTopic kitchenOrdersTopic() {
        return TopicBuilder.name(KafkaTopics.KITCHEN_ORDERS).partitions(PARTITIONS).replicas(1).build();
    }

    /**
     * Топик сообщений о готовности заказа.
     *
     * @return описание топика
     */
    @Bean
    public NewTopic orderReadyTopic() {
        return TopicBuilder.name(KafkaTopics.ORDER_READY).partitions(PARTITIONS).replicas(1).build();
    }

    /**
     * Топик сообщений об ошибке на кухне.
     *
     * @return описание топика
     */
    @Bean
    public NewTopic kitchenErrorsTopic() {
        return TopicBuilder.name(KafkaTopics.KITCHEN_ERRORS).partitions(PARTITIONS).replicas(1).build();
    }
}