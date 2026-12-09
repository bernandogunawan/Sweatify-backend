
package Sweatify.backend.config;

import org.bson.types.ObjectId;
import org.springframework.boot.jackson.JacksonComponent;

import tools.jackson.core.JsonGenerator;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.ValueSerializer;

@JacksonComponent
public class MongoObjectIdJacksonComponent {

    // Convert MongoDB ObjectId into a hexadecimal String.
    public static class Serializer extends ValueSerializer<ObjectId> {

        @Override
        public void serialize(
                ObjectId value,
                JsonGenerator generator,
                SerializationContext context
        ) {
            generator.writeString(value.toHexString());
        }
    }

    // Convert a hexadecimal String back into MongoDB ObjectId.
    public static class Deserializer extends ValueDeserializer<ObjectId> {

        @Override
        public ObjectId deserialize(
                JsonParser parser,
                DeserializationContext context
        ) {
            String value = parser.getString();

            if (value == null || !ObjectId.isValid(value)) {
                throw new IllegalArgumentException(
                    "Invalid MongoDB ObjectId: " + value
                );
            }

            return new ObjectId(value);
        }
    }
}
