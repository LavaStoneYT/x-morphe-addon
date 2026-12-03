package app.morphe.extension.newx.addon;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Crash: ClassCastException: java.util.ArrayList cannot be cast to
 * kotlinx.collections.immutable.b at com.x.urt.ui.f0.d (Compose frame, Home/Following).
 *
 * Cause: the hook wrapped the ALREADY-CONVERTED traversal result and AddonFilters.apply
 * returns a plain ArrayList on both active paths (`out`, `trunc`). With both features off
 * it returns `items` unchanged - hence no crash until a quota or the filter was enabled.
 *
 * Contract (piko @ x-lite, TimelineModels.kt): the only sanctioned converter is
 * NewXTimelineFilter.immutableList(List), rewritten at patch time to call a static
 * Lcom/x/... (Iterable) -> Lkotlinx/collections/immutable/... method.
 */
public final class AddonListContract {

    public static final String IMMUTABLE_PACKAGE = "kotlinx.collections.immutable";

    private AddonListContract() {
    }

    public static boolean isHostImmutableList(Object value) {
        if (!(value instanceof List)) return false;
        return inheritsImmutableType(value.getClass(), new HashSet<String>());
    }

    private static boolean inheritsImmutableType(Class<?> type, Set<String> seen) {
        Class<?> current = type;
        while (current != null) {
            String name = current.getName();
            if (!seen.add(name)) return false;
            if (name.startsWith(IMMUTABLE_PACKAGE)) return true;
            Class<?>[] interfaces = current.getInterfaces();
            for (int i = 0; i < interfaces.length; i++) {
                if (inheritsImmutableType(interfaces[i], seen)) return true;
            }
            current = current.getSuperclass();
        }
        return false;
    }
}
