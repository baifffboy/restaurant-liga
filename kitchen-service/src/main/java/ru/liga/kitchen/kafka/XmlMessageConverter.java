package ru.liga.kitchen.kafka;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.springframework.stereotype.Component;

import javax.xml.namespace.QName;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Преобразует JAXB-классы, сгенерированные из XSD (пакет {@code ru.liga.kitchen.xml.*}), в XML-строку и обратно.
 * Корневые элементы в схемах объявлены через именованный тип, поэтому используется {@link JAXBElement}.
 */
@Component
public class XmlMessageConverter {

    private final Map<Class<?>, JAXBContext> contexts = new ConcurrentHashMap<>();

    /**
     * Формирует XML-документ.
     *
     * @param rootElement имя корневого элемента (например, {@code order})
     * @param type        JAXB-класс сообщения
     * @param value       сообщение
     * @param <T>         тип сообщения
     * @return XML-строка
     */
    public <T> String toXml(String rootElement, Class<T> type, T value) {
        try {
            Marshaller marshaller = context(type).createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_ENCODING, StandardCharsets.UTF_8.name());
            StringWriter writer = new StringWriter();
            marshaller.marshal(new JAXBElement<>(new QName(rootElement), type, value), writer);
            return writer.toString();
        } catch (JAXBException e) {
            throw new XmlMessageException("Не удалось сформировать XML-сообщение " + rootElement, e);
        }
    }

    /**
     * Разбирает XML-документ.
     *
     * @param xml  XML-строка
     * @param type JAXB-класс сообщения
     * @param <T>  тип сообщения
     * @return сообщение
     */
    public <T> T fromXml(String xml, Class<T> type) {
        try {
            return context(type).createUnmarshaller()
                    .unmarshal(new StreamSource(new StringReader(xml)), type)
                    .getValue();
        } catch (JAXBException e) {
            throw new XmlMessageException("Не удалось разобрать XML-сообщение", e);
        }
    }

    private JAXBContext context(Class<?> type) {
        return contexts.computeIfAbsent(type, this::createContext);
    }

    private JAXBContext createContext(Class<?> type) {
        try {
            return JAXBContext.newInstance(type);
        } catch (JAXBException e) {
            throw new XmlMessageException("Не удалось создать JAXB-контекст для " + type.getName(), e);
        }
    }
}