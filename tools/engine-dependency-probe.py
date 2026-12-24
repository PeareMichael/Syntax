#!/usr/bin/env python3
"""Read-only Maven metadata/size probe for SYNTAX browser-engine candidates."""
from __future__ import annotations
import urllib.request, urllib.error, xml.etree.ElementTree as ET

BASES={
 "mozilla":"https://maven.mozilla.org/maven2/",
 "google":"https://dl.google.com/dl/android/maven2/"
}
ARTIFACTS=[
 ("GeckoView aggregate AAR","mozilla","org/mozilla/geckoview/geckoview/162.0.20261218144139/geckoview-162.0.20261218144139.aar"),
 ("GeckoView arm64 AAR","mozilla","org/mozilla/geckoview/geckoview-arm64-v8a/162.0.20261218144139/geckoview-arm64-v8a-162.0.20261218144139.aar"),
 ("GeckoView armeabi-v7a AAR","mozilla","org/mozilla/geckoview/geckoview-armeabi-v7a/162.0.20261218144139/geckoview-armeabi-v7a-162.0.20261218144139.aar"),
 ("AndroidX WebKit 1.18.0 AAR","google","androidx/webkit/webkit/1.18.0/webkit-1.18.0.aar"),
 ("AndroidX JavaScriptEngine 1.1.1 AAR","google","androidx/javascriptengine/javascriptengine/1.1.1/javascriptengine-1.1.1.aar")
]
POMS=[
 ("GeckoView POM","mozilla","org/mozilla/geckoview/geckoview/162.0.20261218144139/geckoview-162.0.20261218144139.pom"),
 ("Android Components Gecko engine POM","mozilla","org/mozilla/components/browser-engine-gecko/162.0.2/browser-engine-gecko-162.0.2.pom"),
 ("AndroidX WebKit POM","google","androidx/webkit/webkit/1.18.0/webkit-1.18.0.pom"),
 ("AndroidX JavaScriptEngine POM","google","androidx/javascriptengine/javascriptengine/1.1.1/javascriptengine-1.1.1.pom")
]

def request(url,method="HEAD"):
    req=urllib.request.Request(url,method=method,headers={"User-Agent":"SYNTAX-engine-dependency-probe/0.1"})
    try:
        with urllib.request.urlopen(req,timeout=30) as r:
            return r.status,dict(r.headers),r.read() if method=="GET" else b""
    except urllib.error.HTTPError as e:
        return e.code,dict(e.headers),b""
    except Exception as e:
        return 0,{"error":str(e)},b""

def main():
    print("Engine dependency metadata probe — read only; no app dependency or APK build")
    for label,repo,path in ARTIFACTS:
        url=BASES[repo]+path
        status,headers,_=request(url)
        size=headers.get("Content-Length","unknown")
        print(f"ARTIFACT {label}: HTTP {status}; Content-Length={size}; URL={url}")
    for label,repo,path in POMS:
        url=BASES[repo]+path
        status,headers,body=request(url,"GET")
        print(f"POM {label}: HTTP {status}; bytes={len(body)}")
        if status!=200: continue
        try:
            root=ET.fromstring(body)
            ns={"m":"http://maven.apache.org/POM/4.0.0"}
            for dep in root.findall(".//m:dependencies/m:dependency",ns):
                group=dep.findtext("m:groupId",default="",namespaces=ns)
                artifact=dep.findtext("m:artifactId",default="",namespaces=ns)
                version=dep.findtext("m:version",default="",namespaces=ns)
                scope=dep.findtext("m:scope",default="compile",namespaces=ns)
                optional=dep.findtext("m:optional",default="false",namespaces=ns)
                print(f"  DEP {group}:{artifact}:{version}; scope={scope}; optional={optional}")
        except Exception as e:
            print("  POM_PARSE_ERROR "+str(e))
    print("RESULT: metadata only; dependency resolution, vulnerability scanning, APK size and device performance remain untested.")

if __name__=="__main__": main()
