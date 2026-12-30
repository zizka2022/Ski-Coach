#!/bin/bash
# Downloads the libraries of the PC test bench (LWJGL 3.3.6, BSD licence) from Maven Central into lib/. The phone app does not use them.
set -e; cd "$(dirname "$0")/.."; mkdir -p lib; B=https://repo1.maven.org/maven2/org/lwjgl
get(){ curl -fsS --retry 5 --retry-delay 3 -o "lib/$2" "$B/$1/3.3.6/$2"; }
get lwjgl lwjgl-3.3.6.jar; get lwjgl lwjgl-3.3.6-natives-linux.jar; get lwjgl-egl lwjgl-egl-3.3.6.jar; get lwjgl-opengles lwjgl-opengles-3.3.6.jar; get lwjgl-opengles lwjgl-opengles-3.3.6-natives-linux.jar
sha1sum -c <<'S'
dc7db8fc4f1e6563867f9155b9a42d9c73d8992f  lib/lwjgl-3.3.6-natives-linux.jar
ce7721d30cfaf47feaed10213e0c43eb55c49d68  lib/lwjgl-3.3.6.jar
6842d0164e94dda0fb5ec1d55b67e69df7643f28  lib/lwjgl-egl-3.3.6.jar
8832693fece0194de6d39ce745959d15a830d101  lib/lwjgl-opengles-3.3.6-natives-linux.jar
438cffbadd2721056c0ec31fdee1f21a25009207  lib/lwjgl-opengles-3.3.6.jar
S
