package com.test.utility;

import com.test.model.Booking;
import jakarta.inject.Singleton;
import tools.jackson.databind.MappingIterator;
import tools.jackson.dataformat.csv.CsvMapper;
import tools.jackson.dataformat.csv.CsvSchema;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Singleton
public class CSVReader {
    private final CsvMapper mapper = new CsvMapper();
    private final CsvSchema schema = CsvSchema.emptySchema().withHeader(); // Uses CSV header row

    public List<Booking> read() throws IOException {
        InputStream resource = CSVReader.class.getResourceAsStream("/data.csv");
        if (resource == null) {
            throw new FileNotFoundException("Classpath resource data.csv was not found");
        }

        try (InputStream input = resource;
             MappingIterator<Booking> it = mapper
                .readerFor(Booking.class)
                .with(schema)
                .readValues(input)) {
            return it.readAll();
        }
    }
}
