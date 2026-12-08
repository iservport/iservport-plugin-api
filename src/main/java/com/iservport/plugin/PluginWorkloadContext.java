package com.iservport.plugin;

import com.iservport.plugin.domain.api.PluginWorkloadTrace;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/** Synchronous job correlation, never a security principal or authorization capability.
 * Always restores the worker thread; asynchronous work must bind its own persisted job trace. */
public final class PluginWorkloadContext {
    private static final ThreadLocal<PluginWorkloadTrace> TRACE = new ThreadLocal<>();
    private PluginWorkloadContext() {}
    public static Optional<PluginWorkloadTrace> current() { return Optional.ofNullable(TRACE.get()); }
    public static <T> T withTrace(PluginWorkloadTrace trace, Supplier<T> operation) {
        Objects.requireNonNull(trace); Objects.requireNonNull(operation);
        PluginWorkloadTrace previous = TRACE.get();
        TRACE.set(trace);
        try { return operation.get(); }
        finally { if (previous == null) TRACE.remove(); else TRACE.set(previous); }
    }
}
