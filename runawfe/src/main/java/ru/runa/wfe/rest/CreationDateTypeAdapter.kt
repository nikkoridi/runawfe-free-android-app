package ru.runa.wfe.rest

import com.google.gson.JsonSyntaxException
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class CreationDateTypeAdapter : TypeAdapter<OffsetDateTime>() {
    private val messageAddedBroadcastDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        .withZone(ZoneOffset.UTC)

    override fun write(out: JsonWriter, value: OffsetDateTime?) {
        if (value == null) {
            out.nullValue()
            return
        }
        out.value(value.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
    }

    override fun read(reader: JsonReader): OffsetDateTime? {
        if (reader.peek() == JsonToken.NULL) {
            reader.nextNull()
            return null
        }
        val dateString = reader.nextString()
        if (dateString.isBlank()) {
            return null
        }
        return try {
            OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        } catch (ex: DateTimeParseException) {
            try {
                LocalDateTime.parse(dateString, messageAddedBroadcastDateFormatter)
                    .atOffset(ZoneOffset.UTC)
            } catch (ex: Exception) {
                throw JsonSyntaxException("Parsing error for date $dateString: ${ex.message}")
            }
        }
    }
}