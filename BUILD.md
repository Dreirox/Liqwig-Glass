# Building Liqwig Glass

The top-level folder bitwig-liquid-glass holds the released mod for Bitwig 6.1.4, as the Patchbay Launcher expects it. The source code is in source/bitwig-liquid-glass.

Use the 6.1 sources in source/bitwig-liquid-glass with a JDK 25 compiler targeting Java 21. Put your Bitwig 6.1 bitwig.jar, bml-api.jar, Preferences Composition Framework 1.0.0 and Action Menu Composition Framework 0.9.0-dev.4 helper JARs under deps with distinct filenames. Run python tools/rebuild.py to rebuild the base helper and run the Java checks.

On Windows x64 use Visual Studio C++ Build Tools, Windows SDK and Python 3. Run tools/build-windows.cmd in an x64 Developer Command Prompt to build the native DLL and the Bitwig 6.1.4 package from the prepared files in bitwig-liquid-glass. native/backdrop_apply_test.cpp runs the real backdrop code against a simulated Windows 10 and Windows 11.

For the 6.1.4 port run python tools/port614.py PATH_TO_BML_WINDOWS_ZIP bitwig-liquid-glass from this directory. Use BML 0.36.0-dev.17 with its Windows map and SDK source. Delete the existing bitwig-liquid-glass directory first, not the one in source. Run python tools/package.py --port614 to package the port. The tool uses a temporary copy of the SDK translator for bytecode references. It handles widget names and reflection separately. No SDK dependencies or full translation tables are distributed.

Tests in this workspace used the SDK transform tools on local Bitwig JARs and Java 21 verification on temporary class copies with adjusted class version headers. Rc17Test and Rc18Test were run against the 6.1.4 port.
