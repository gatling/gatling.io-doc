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

import org.graalvm.webimage.api.JS;

public class Main {
    /**
     * Called by {@code GraalVM.run(...)} when the VM starts.
     *
     * <p>{@code @JS.Export} isn't implemented with {@code --tool:svm-wasm} yet (GR-62854, vm.exports stays
     * empty), so classes are exported manually, at the same place: {@code vm.exports.<package>.<class>}.
     */
    public static void main(String[] args) {
        exportClass(Checks.class.getName(), Checks.class);
    }

    /**
     * {@code vm} is the object the {@code GraalVM.run(...)} promise resolves to. It is in the scope of
     * {@code @JS} code, but this is an implementation detail of the generated JavaScript.
     *
     * <p>Only the methods registered in {@code reachability-metadata.json} can be called from
     * JavaScript on the exported class and its instances.
     */
    @JS.Coerce
    @JS("const segments = name.split('.');"
            + "let pkg = vm.exports;"
            + "for (const segment of segments.slice(0, -1)) { pkg = pkg[segment] ??= {}; }"
            + "pkg[segments[segments.length - 1]] = clazz;")
    private static native void exportClass(String name, Class<?> clazz);
}
