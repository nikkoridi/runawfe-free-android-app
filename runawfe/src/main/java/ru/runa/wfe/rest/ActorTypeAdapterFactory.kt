package ru.runa.wfe.rest

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.TypeAdapter
import com.google.gson.TypeAdapterFactory
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import ru.runa.wfe.restapi.model.Actor

class ActorTypeAdapterFactory : TypeAdapterFactory {
    override fun <T : Any?> create(gson: Gson, type: TypeToken<T>): TypeAdapter<T>? {
        if (type.rawType != Actor::class.java) return null

        val delegate: TypeAdapter<Actor> =
            gson.getDelegateAdapter(this, TypeToken.get(Actor::class.java))
        val elementAdapter: TypeAdapter<JsonElement> = gson.getAdapter(JsonElement::class.java)

        val actorAdapter = object : TypeAdapter<Actor>() {
            override fun write(out: JsonWriter, value: Actor?) {
                delegate.write(out, value)
            }

            override fun read(reader: JsonReader): Actor? {
                return when (reader.peek()) {
                    JsonToken.NULL -> {
                        reader.nextNull()
                        null
                    }

                    JsonToken.STRING -> Actor(name = reader.nextString())

                    JsonToken.BEGIN_OBJECT -> {
                        val jsonElement = elementAdapter.read(reader)
                        delegate.fromJsonTree(jsonElement)
                    }

                    else -> throw JsonParseException("Expected string or object for Actor, got ${reader.peek()}")
                }
            }
        }

        @Suppress("UNCHECKED_CAST")
        return actorAdapter as TypeAdapter<T>
    }
}