package com.murillo.starbucks.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Escreve datas no formato ISO usado pelo contrato da API (o mesmo do datetime.isoformat()):
 * - com microssegundos: sempre 6 dígitos -> "2026-11-28T18:22:57.610000"
 * - sem microssegundos: sem fração        -> "2026-11-28T18:22:57"
 *
 * Por quê: o formato padrão do Jackson corta zeros à direita ("...57.61"), o que mudaria
 * o formato do created_at entre um pedido e outro. O PostgreSQL guarda até microssegundos,
 * então não há nanossegundos a perder.
 */
public class IsoMicrosecondsDateTimeSerializer extends StdSerializer<LocalDateTime> {

    private static final DateTimeFormatter WITHOUT_FRACTION = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter WITH_MICROSECONDS = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS");

    public IsoMicrosecondsDateTimeSerializer() {
        super(LocalDateTime.class);
    }

    @Override
    public void serialize(LocalDateTime value, JsonGenerator generator, SerializerProvider provider) throws IOException {
        DateTimeFormatter formatter = value.getNano() == 0 ? WITHOUT_FRACTION : WITH_MICROSECONDS;
        generator.writeString(value.format(formatter));
    }
}
