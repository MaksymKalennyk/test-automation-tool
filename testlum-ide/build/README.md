# Build Versioning in OpenSourceCommunityInstallersBuildTarget

## Overview

This document describes the build versioning mechanism for the `OpenSourceCommunityInstallersBuildTarget` module, which is responsible for
building the IntelliJ IDEA Community Edition distribution. It explains how the build number is set, where it is read from, and how it is
used during the build process.

## How the Build Number is Set

In the `OpenSourceCommunityInstallersBuildTarget` object, the build process starts by initializing `BuildOptions`:

```kotlin
val options = BuildOptions().apply {
  buildNumber = null  // The build number is dynamically assigned during the build process
  incrementalCompilation = true
  useCompiledClassesFromProjectOutput = false
  buildStepsToSkip += BuildOptions.MAC_SIGN_STEP
}
```

Since the build number is set to `null`, it will be determined dynamically during the build process. The key function responsible for this
is `createCommunityBuildContext`:

```kotlin
val context = createCommunityBuildContext(IdeaProjectLoaderUtil.guessCommunityHome(javaClass), options)
```

Inside `createCommunityBuildContext`, we call:

```kotlin
return BuildContextImpl.createContextBlocking(
  communityHome = communityHome,
  projectHome = projectHome,
  productProperties = IdeaCommunityProperties(communityHome.communityRoot),
  options = options
)
```

The actual build number is determined inside `BuildContextImpl.createContextBlocking`.

## Reading the Build Number from File

The build number is set in `BuildContextImpl`:

```kotlin
override val buildNumber: String = options.buildNumber ?: readSnapshotBuildNumber(paths.communityHomeDirRoot)
```

If `options.buildNumber` is `null`, the method `readSnapshotBuildNumber` is called:

```kotlin
internal fun readSnapshotBuildNumber(communityHome: BuildDependenciesCommunityRoot): String {
  return Files.readString(communityHome.communityRoot.resolve("build.txt")).trim()
}
```

This function reads the build number from the `build.txt` file located in the root of the community home directory. The build number format
follows a sequential versioning scheme such as:

```
0.0.1
0.0.2
0.0.3
```

Each time a new version is built, this number must be updated in `build.txt`.

## Handling Build Version Mismatches

Inside `ApplicationInfoPropertiesImpl`, there is a validation check that compares the `majorVersion` and `minorVersion` attributes with the
snapshot build number:

```kotlin
//check("$majorVersion$minorVersion".removePrefix("20").take(snapshotBuildNumber.count()) == snapshotBuildNumber) {
//  "'major=$majorVersion' and 'minor=$minorVersion' attributes of '$appInfoXmlPath' don't match snapshot build number '$snapshotBuildNumber'"
//}
```

This check was temporarily disabled because it caused errors due to mismatched versions. However, this needs to be fixed in the future to
ensure consistency between the declared version and the build snapshot number.

## Build Process Instructions

To build a new version of the project, follow these steps:

1. Implement the required new functionality in the source code.
2. Update the `build.txt` file with the new version number (e.g., increment from `0.0.1` to `0.0.2`).
3. Run the build process using: OpenSourceCommunityUpdateFromSourcesBuildTarget

After the build completes, the generated artifacts will include the updated version number based on the value in `build.txt`.

