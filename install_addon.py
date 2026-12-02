#!/usr/bin/env python3
import os, shutil, sys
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
for f in os.listdir(REPO+"/patches/src/main/kotlin/app/crimera/patches/newx/addon"): cp(REPO+"/patches/src/main/kotlin/app/crimera/patches/newx/addon/"+f, pat+"/"+f)
cp(REPO+"/patches/src/main/resources/addresources/values/newx/addon_strings.xml", PIKO+"/patches/src/main/resources/addresources/values/newx/addon_strings.xml")
# hook
p=ext+"/timeline/NewXTimelineFilter.java"; s=open(p).read()
old="""        return filterTimelineItems(
                timelineItems,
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
        );"""
new="""        return AddonFilters.apply(filterTimelineItems(
                timelineItems,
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
        ), PRODUCTION_MODEL_ACCESS);"""
if old in s:
    open(p,"w").write(s.replace(old,new)); print("hook installed")
elif "AddonFilters.apply" in s: print("hook already present")
else: print("WARNING: hook block not found"); sys.exit(2)
print("addon installed into",PIKO)
