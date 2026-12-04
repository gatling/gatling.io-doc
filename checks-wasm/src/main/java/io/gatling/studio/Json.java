/*
 * Copyright 2011-2026 GatlingCorp (https://gatling.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.gatling.studio;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonFactoryBuilder;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Json {
    public static JsonNode parse(String input) {
        try {
            return OBJECT_MAPPER.readValue(input, JSON_NODE_VALUE_TYPE);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static final ObjectMapper OBJECT_MAPPER;
    private static final JavaType JSON_NODE_VALUE_TYPE;

    static {
        var jsonFactoryBuilder = new JsonFactoryBuilder()
                .streamReadConstraints(StreamReadConstraints.builder().maxStringLength(Integer.MAX_VALUE).build())
                .enable(StreamReadFeature.USE_FAST_DOUBLE_PARSER)
                .enable(StreamReadFeature.USE_FAST_BIG_NUMBER_PARSER);

        try {
            jsonFactoryBuilder
                    .enable(StreamReadFeature.USE_FAST_DOUBLE_PARSER) // introduced in 2.14
                    .enable(StreamReadFeature.USE_FAST_BIG_NUMBER_PARSER); // introduced in 2.15
        } catch (NoSuchFieldError e) {
            // Do nothing.
        }

        OBJECT_MAPPER = new ObjectMapper(jsonFactoryBuilder.build());
        JSON_NODE_VALUE_TYPE = OBJECT_MAPPER.getTypeFactory().constructType(JsonNode.class);
    }
}
