package br.com.alex.project.infrastructure.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("MongoConfig Converters")
class MongoConfigTest {

    @Test
    void givenLocalDate_whenWriteConverter_thenConvertsToCorrectFormat() {
        MongoConfig.LocalDateWriteConverter converter = new MongoConfig.LocalDateWriteConverter();

        String result = converter.convert(LocalDate.of(1990, 5, 15));

        assertEquals("1990/05/15", result);
    }

    @Test
    void givenDateString_whenReadConverter_thenParsesLocalDateCorrectly() {
        MongoConfig.LocalDateReadConverter converter = new MongoConfig.LocalDateReadConverter();

        LocalDate result = converter.convert("1990/05/15");

        assertEquals(LocalDate.of(1990, 5, 15), result);
    }

    @Test
    void givenLocalDateTime_whenWriteConverter_thenConvertsToCorrectFormat() {
        MongoConfig.LocalDateTimeWriteConverter converter = new MongoConfig.LocalDateTimeWriteConverter();

        String result = converter.convert(LocalDateTime.of(2024, 6, 1, 13, 30, 0));

        assertEquals("2024-06-01T13:30:00", result);
    }

    @Test
    void givenDateTimeString_whenReadConverter_thenParsesLocalDateTimeCorrectly() {
        MongoConfig.LocalDateTimeReadConverter converter = new MongoConfig.LocalDateTimeReadConverter();

        LocalDateTime result = converter.convert("2024-06-01T13:30:00");

        assertEquals(LocalDateTime.of(2024, 6, 1, 13, 30, 0), result);
    }

    @Test
    void givenMongoConfig_whenGetCustomConversions_thenBeanIsNotNull() {
        MongoConfig config = new MongoConfig();

        assertNotNull(config.mongoCustomConversions());
    }

}
