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

import io.burt.jmespath.RuntimeConfiguration;
import io.burt.jmespath.jackson.JacksonRuntime;
import org.graalvm.webimage.api.JS;
import org.graalvm.webimage.api.JSObject;
import org.graalvm.webimage.api.JSString;
import org.graalvm.webimage.api.JSValue;

import java.util.regex.Pattern;

/**
 * Exposed to JavaScript as {@code vm.exports.io.gatling.studio.Checks} by {@link Main}, where {@code vm}
 * is the value the {@code GraalVM.run(...)} promise resolves to.
 *
 * <p>Methods callable from JavaScript must be registered in {@code reachability-metadata.json}. They
 * take {@code JSString}s, as JavaScript strings are not converted to {@code String}s.
 */
public class Checks {
    // Instantiating Checks from JavaScript doesn't run its static initializer, so static state must
    // live in another class, initialized on first access from Java code
    private static final class JmesPathRuntimeHolder {
        static final JacksonRuntime RUNTIME = new JacksonRuntime(new RuntimeConfiguration.Builder().build(), Json.OBJECT_MAPPER);
    }

    public JSObject regex(JSString pattern, JSString input) {
        final var matcher = Pattern.compile(pattern.asString()).matcher(input.asString());
        final var matches = createArray();
        while (matcher.find()) {
            final var groups = createArray();
            for (int i = 0; i <= matcher.groupCount(); i++) {
                // null when the group didn't participate in the match, e.g. "(a)|b" matching "b"
                final var group = matcher.group(i);
                pushToArray(groups, group == null ? null : JSString.of(group));
            }
            pushToArray(matches, groups);
        }
        return matches;
    }

    public JSString jmesPath(JSString pattern, JSString input) {
        final var parsedInput = Json.parse(input.asString());
        final var compiledExpression = JmesPathRuntimeHolder.RUNTIME.compile(pattern.asString());
        return JSString.of(compiledExpression.search(parsedInput).toString());
    }

    public JSObject jsonPath(JSString pattern, JSString input) {
        final var parsedInput = Json.parse(input.asString());
        final var nodes = JsonPathAdapter.query(pattern.asString(), parsedInput);
        final var matches = createArray();
        while (nodes.hasNext()) {
            pushToArray(matches, JSString.of(nodes.next().toString()));
        }
        return matches;
    }

    @JS.Coerce
    @JS("return [];")
    private static native JSObject createArray();

    @JS.Coerce
    @JS("array.push(value);")
    private static native void pushToArray(JSObject array, JSValue value);
}
