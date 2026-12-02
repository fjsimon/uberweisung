package com.fjsimon.uberweisung.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fjsimon.uberweisung.controller.UberweisungController;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Configuration
@ComponentScan({"com.fjsimon.uberweisung", "com.fjsimon.rates"})
public class AppConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppConfig.class);

    @Value("${exchange.rates.ecb.historical.api.enabled:false}")
    private boolean ecbHistoricalApiEnabled;

    @Value("${exchange.rates.ecb.historical.zip.url}")
    private String ecbHistoricalZipUrl;

    @Value("${app.file.path}")
    private Resource filePath;

    @Bean
    public Table<String, String, BigDecimal> referenceRates() {
        if (ecbHistoricalApiEnabled) {
            return referenceRatesRemote();
        } else {
            return referenceRatesLocal();
        }
    }

    @Bean
    @Primary
    public ObjectMapper objectMapper() {

        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .configure(SerializationFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS, false)
                .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.READ_DATE_TIMESTAMPS_AS_NANOSECONDS, false)
                .setSerializationInclusion(JsonInclude.Include.NON_NULL);

    }

    private Table<String, String, BigDecimal> referenceRatesLocal() {

        LOGGER.info("referenceRatesLocal");

        ImmutableTable.Builder<String, String, BigDecimal> builder = ImmutableTable.builder();

        try {

            try (CSVReader reader = new CSVReader(
                    new InputStreamReader(
                            filePath.getInputStream(),
                            StandardCharsets.UTF_8))) {

                String[] currencies = reader.readNext();
                String[] line;

                while ((line = reader.readNext()) != null) {

                    String date = line[0];

                    // EUR is the implicit base currency
                    builder.put(date, "EUR", BigDecimal.ONE);

                    for (int i = 1; i < line.length; i++) {

                        String currency = currencies[i];
                        String value = line[i].trim();

                        // Skip unavailable rates
                        if (value.isEmpty() || "N/A".equalsIgnoreCase(value)) {
                            continue;
                        }

                        builder.put(date, currency, new BigDecimal(value));
                    }
                }
            }

        } catch (IOException  e) {
            throw new IllegalStateException(
                    "Unable to load ECB reference rates", e
            );
        }

        return builder.build();
    }

    private Table<String, String, BigDecimal> referenceRatesRemote() {

        LOGGER.info("referenceRatesRemote");

        ImmutableTable.Builder<String, String, BigDecimal> builder = ImmutableTable.builder();

        try {
            URL url = new URL(ecbHistoricalZipUrl);
            try (ZipInputStream zis = new ZipInputStream(url.openStream())) {
                ZipEntry entry;

                while ((entry = zis.getNextEntry()) != null) {
                    if ("eurofxref-hist.csv".equals(entry.getName())) {

                        try (CSVReader reader = new CSVReader(
                                new InputStreamReader(zis, StandardCharsets.UTF_8))) {

                            String[] currencies = reader.readNext();
                            String[] line;

                            while ((line = reader.readNext()) != null) {
                                if (line.length == 0 || line[0].trim().isEmpty()) {
                                    continue;
                                }

                                String date = line[0].trim();
                                // EUR is the implicit base currency
                                builder.put(date, "EUR", BigDecimal.ONE);

                                for (int i = 1; i < line.length; i++) {
                                    if (i >= currencies.length) break;

                                    String currency = currencies[i].trim();
                                    String value = line[i].trim();

                                    // Skip unavailable or empty rates
                                    if (value.isEmpty() || "N/A".equalsIgnoreCase(value)) {
                                        continue;
                                    }

                                    try {
                                        builder.put(date, currency, new BigDecimal(value));
                                    } catch (NumberFormatException e) {
                                        // Handle malformed numeric entries gracefully
                                    }
                                }
                            }
                        }
                        break;
                    }
                    zis.closeEntry();
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to download or parse ECB ZIP archive from URL", e);
        }

        return builder.build();
    }
}
