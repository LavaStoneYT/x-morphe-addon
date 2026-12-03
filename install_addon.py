#!/usr/bin/env python3
import os, re, shutil, sys
PIKO=sys.argv[1] if len(sys.argv)>1 else "/work/piko"
REPO=os.path.dirname(os.path.abspath(__file__))
def cp(src,dst):
    os.makedirs(os.path.dirname(dst),exist_ok=True); shutil.copy2(src,dst)
ext=PIKO+"/extensions/newx/src/main/java/app/morphe/extension/newx"
for f in os.listdir(REPO+"/extension/addon"):
    if f.endswith(".java") and f!="AddonTests.java": cp(REPO+"/extension/addon/"+f, ext+"/addon/"+f)
cp(REPO+"/extension/timeline/AddonFilters.java", ext+"/timeline/AddonFilters.java")
res=PIKO+"/extensions/newx/src/main/resources/addon"
for f in os.listdir(REPO+"/extension/resources/addon"): cp(REPO+"/extension/resources/addon/"+f, res+"/"+f)
pat=PIKO+"/patches/src/main/kotlin/app/crimera/patches/newx/addon"
for f in os.listdir(REPO+"/patches/src/main/kotlin/app/crimera/patches/newx/addon"):
    cp(REPO+"/patches/src/main/kotlin/app/crimera/patches/newx/addon/"+f, pat+"/"+f)

# merge addon strings into the existing NewX strings.xml (a separate XML is NOT merged)
sx=PIKO+"/patches/src/main/resources/addresources/values/newx/strings.xml"
s=open(sx).read()
addon=open(REPO+"/patches/src/main/resources/addresources/values/newx/addon_strings.xml").read()
strings=re.findall(r'<string name="piko_newx_[^"]+">.*?</string>', addon, re.S)
existing=set(re.findall(r'<string name="([^"]+)"', s))
add=[x for x in strings if re.search(r'name="([^"]+)"',x).group(1) not in existing]
if add:
    s=s.replace("</resources>", "\n".join(add)+"\n</resources>")
    open(sx,"w").write(s)
print("merged",len(add),"addon strings into strings.xml")

# hook
p=ext+"/timeline/NewXTimelineFilter.java"; s=open(p).read()

HELPER = '''
    /**
     * Add-on exit point. AddonFilters returns a plain java.util.ArrayList; the Compose timeline
     * (com.x.urt.ui) casts the item list to kotlinx.collections.immutable. Restore that type via
     * the patch-time immutableList bridge, or return the untouched input on any failure.
     */
    static Object addonPass(Object filtered, TimelineModelAccess access) {
        Object result;
        try {
            result = AddonFilters.apply(filtered, access);
        } catch (Throwable error) {
            return filtered;
        }
        if (result == null || result == filtered) return filtered;
        if (!(result instanceof java.util.List)) return filtered;
        try {
            java.util.List<Object> kept =
                    new java.util.ArrayList<Object>((java.util.List<?>) result);
            Object converted = immutableList(kept);
            if (app.morphe.extension.newx.addon.AddonListContract.isHostImmutableList(converted)) {
                return converted;
            }
        } catch (Throwable error) {
            return filtered;
        }
        return filtered;
    }
'''

if "static Object addonPass(" not in s:
    i = s.rfind("}")
    s = s[:i] + HELPER + "\n" + s[i:]
    print("addonPass helper injected")

ARGS = """                timelineItems,
                filterPromotedItems,
                hideWhoToFollow,
                ruleSnapshot,
                aiSourcesToHide,
                hideDiscoverMore,
                verifiedTypesToHide,
                whitelist,
                filterTimeline,
                filterThread,
                PRODUCTION_MODEL_ACCESS,
                RESULT_MEMO
        """
old    = "        return filterTimelineItems(\n" + ARGS + ");"
legacy = "        return AddonFilters.apply(filterTimelineItems(\n" + ARGS + "), PRODUCTION_MODEL_ACCESS);"
new    = "        return addonPass(filterTimelineItems(\n" + ARGS + "), PRODUCTION_MODEL_ACCESS);"

if new in s:
    print("hook already up to date")
elif legacy in s:
    s = s.replace(legacy, new); print("hook upgraded")
elif old in s:
    s = s.replace(old, new); print("hook installed")
else:
    print("WARNING: hook block not found"); sys.exit(2)
open(p,"w").write(s)
print("addon installed into",PIKO)
