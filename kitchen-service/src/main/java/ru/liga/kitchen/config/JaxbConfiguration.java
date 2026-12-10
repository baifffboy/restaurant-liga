package ru.liga.kitchen.config;

import jakarta.xml.bind.Marshaller;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import ru.liga.kitchen.xml.DishXml;

import java.util.Map;

/**
 * Конфигурация JAXB: {@link Jaxb2Marshaller} создаётся один раз при старте приложения,
 * так как построение JAXB-контекста и разбор XSD — дорогие операции.
 */
@Configuration
public class JaxbConfiguration {

    /**
     * Маршаллер блюд: преобразует {@link DishXml} в XML и обратно с проверкой по {@code xsd/dish.xsd}.
     * Любое нарушение схемы прерывает разбор или формирование документа.
     *
     * @return настроенный маршаллер, потокобезопасный
     */
    @Bean
    public Jaxb2Marshaller jaxb2Marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(DishXml.class);
        marshaller.setSchema(new ClassPathResource("xsd/dish.xsd"));
        marshaller.setValidationEventHandler(event -> false);
        marshaller.setMarshallerProperties(Map.of(Marshaller.JAXB_FORMATTED_OUTPUT, true));
        return marshaller;
    }
}