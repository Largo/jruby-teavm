package lesson;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;

/** Lesson helper: the whole streaming loop in Java (Jackson), called once from Ruby. */
public final class Quakes {
    private Quakes() {}

    /** Number of earthquakes in a USGS GeoJSON feed with magnitude >= min. */
    public static int countAtLeast(String json, double min) throws java.io.IOException {
        int n = 0;
        try (JsonParser p = new JsonFactory().createParser(json)) {
            JsonToken t;
            while ((t = p.nextToken()) != null) {
                if (t == JsonToken.FIELD_NAME && "mag".equals(p.currentName())) {
                    if (p.nextToken() == JsonToken.VALUE_NUMBER_FLOAT || p.currentToken() == JsonToken.VALUE_NUMBER_INT) {
                        if (p.getDoubleValue() >= min) n++;
                    }
                }
            }
        }
        return n;
    }
}
