import app.morphe.extension.newx.addon.AddonListContract;
import java.util.*;

public class Verify {
    static final class HostList extends ArrayList<Object>
            implements kotlinx.collections.immutable.ImmutableListStub {
        HostList(List<Object> s) { super(s); }
    }
    static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError("FAIL: " + msg);
        System.out.println("PASS " + msg);
    }
    public static void main(String[] args) {
        List<Object> src = new ArrayList<Object>(Arrays.<Object>asList("a", "b"));
        check(!AddonListContract.isHostImmutableList(src), "ArrayList rejected");
        check(!AddonListContract.isHostImmutableList(Collections.unmodifiableList(src)), "unmodifiableList rejected");
        check(!AddonListContract.isHostImmutableList(src.subList(0, 1)), "subList rejected");
        check(!AddonListContract.isHostImmutableList(Collections.emptyList()), "emptyList rejected");
        check(!AddonListContract.isHostImmutableList(null), "null rejected");
        check(!AddonListContract.isHostImmutableList("nope"), "non-list rejected");
        check(AddonListContract.isHostImmutableList(new HostList(src)), "kotlinx immutable accepted");
        System.out.println("ALL CONTRACT CHECKS PASSED");
    }
}
