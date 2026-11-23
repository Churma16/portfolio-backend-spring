package com.portfolio.api.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

public class MonthYearDateSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        String formatted = DateUtils.formatToMonthYear(value);
        if (formatted == null) {
            gen.writeNull();
        } else {
            gen.writeString(formatted);
        }
    }
}
