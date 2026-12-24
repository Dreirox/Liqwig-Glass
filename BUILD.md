# Build and verification

## Windows release

The workflow uses the checked-in RC4 Java helper and builds the native DLL from source on a Windows x64 runner. A manual run builds an artifact. On Dreirox/Liqwig-Glass, pushing RELEASE.md to main triggers a public RC4 prerelease after packaging succeeds. Existing releases are never overwritten.

For a local Windows build use Python 3 and Visual Studio C++ Build Tools with the Windows SDK. Run tools\\build-windows.cmd from the repository root in an x64 Developer Command Prompt. The build writes to build and dist and does not change your Bitwig installation.

## Java helper

The RC4 manifest is maintained manually against the tested Bitwig 6.1 names. Keep the matching helper and manifest together. This repository does not ship Bitwig, BML's SDK or the framework jars. Supply your own matching dependencies under deps, including Bitwig's jars, bml-api.jar and the helper.jar files for the two frameworks listed in build.json. Use unique filenames for each framework. Use JDK 21 or a newer JDK targeting Java 21.

Run python tools/rebuild.py to compile, run the included smoke tests and refresh helper.jar. Rebuild before packaging any Java changes. Run the Patchbay SDK offline preparation check against the intended Bitwig build and verify PREPARE_OK. The 6.1.4 SDK examples may have different obfuscated names from this build. The Advanced page bridge uses private Bitwig layout methods because this framework version exposes no native Advanced slot. Review it when changing versions.

## Test in Bitwig

Use a clean Windows profile with only the required Patchbay frameworks and the windows-x64 ZIP. Verify backdrop loading without the old native bridge or DLL. Then test an upgrade from RC3, disabled mods, light and dark wallpapers, window transitions, restarting, and the checklist in the installation guide. Only share logs after reviewing them for private information.
