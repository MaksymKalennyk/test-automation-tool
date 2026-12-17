# Testlum IDE

* `<USER_HOME>` is your home directory.
* `<TESTLUM_IDE_HOME>` is the root directory for the IntelliJ source code.

## Preparatory actions prior to development of Testlum IDE

* Cloning Testlum IDE project [Testlum IDE Repository](https://bitbucket.knubisoft.com/projects/COTT/repos/testlum-ide/browse).
* Cloning Testlum engine project [Testlum Core Repository](https://bitbucket.knubisoft.com/projects/COTT/repos/testlum/browse)

#### The main development branch in both repositories - dev

## Building IntelliJ Community Edition

Version 2023.1.1 or newer of IntelliJ IDEA Community Edition or IntelliJ IDEA Ultimate Edition is required to build and develop
for the IntelliJ Platform.

### Opening the IntelliJ Source Code for Build

Using IntelliJ IDEA **File | Open**, select the `<TESTLUM_IDE_HOME>` directory.

* If IntelliJ IDEA displays an error about a missing or out of date required plugin (e.g. Kotlin),
  [enable, upgrade, or install that plugin](https://www.jetbrains.com/help/idea/managing-plugins.html) and restart IntelliJ IDEA.

## IntelliJ Build Configuration

1. It's recommended to use JetBrains Runtime 17 to compile the project.
   When you invoke **Build Project** for the first time, IntelliJ IDEA should suggest downloading it automatically.
2. If the _Maven_ plugin is disabled, [add the path variable](https://www.jetbrains.com/help/idea/absolute-path-variables.html)
   "**MAVEN_REPOSITORY**" pointing to `<USER_HOME>/.m2/repository` directory.
3. Make sure you have at least 8GB of RAM on your computer. With the bare minimum of RAM, disable "Compile independent modules in parallel"
   option in [the compiler settings](https://www.jetbrains.com/help/idea/specifying-compilation-settings.html). With notably more memory
   available, increase "User-local build process heap size" to 3000 - that will greatly reduce compilation time.

Note that it is important to use the variant of JetBrains Runtime **without JCEF**.
So, if for some reason `jbr-17` SDK points to an installation of JetBrains Runtime with JCEF, you need to change it:
ensure that IntelliJ IDEA is running in internal mode (by adding `idea.is.internal=true` to `idea.properties` file), navigate to `jbr-17`
item in Project Structure | SDKs, click on 'Browse' button, choose 'Download...' item and select version 17 and vendor 'JetBrains Runtime'.

## Building the Testlum IDE Application Executable Files (dmg, exe, tar.gz)

### Building the Testlum IDE Application Executable Files using Intellij Run Configuration

To build Testlum IDE executable files from source, choose **Run | Build IDEA Community Installers (current OS)** from the main menu.

By default, this run configuration will create executable files in `<TESTLUM_IDE_HOME>/out/idea-ce-artifacts` directory.

This run configuration will create two executable files for **INTEL** processors `(EXECUTABLE_FILE_NAME.TARGET_OS_FILE_EXTENSION)` and for *
*AMD** processors `(EXECUTABLE_FILE_NAME-aarch64.TARGET_OS_FILE_EXTENSION)`

Example files location of run results for MAC - `<TESTLUM_IDE_HOME>/out/idea-ce/artifacts/testlumIC-1.0.0.dmg` **(INTEL)**
and `<TESTLUM_IDE_HOME>/out/idea-ce/artifacts/testlumIC-1.0.0-aarch64.dmg` **(AMD)**

To build executable files for another OS need to pass additional argument for **Build IDEA Community Installers (current OS)** run
configuration `-Dintellij.build.target.os=current`. Instead of 'current' you may provide next list of values:
* **mac** - for building *.dmg files
* **linux** - for building *.tar.gz files
* **windows** - for building *.exe files

### Building the Testlum IDE Application Executable Files using Terminal

To build installation packages, run the `installers.cmd` command in `<TESTLUM_IDE_HOME>` directory. `installers.cmd` will work on both
Windows and Unix systems.

* Build installers only for current operating system: `./installers.cmd -Dintellij.build.target.os=current`
* Build installers for specified operating system: `./installers.cmd -Dintellij.build.target.os=mac/linux/windows`
* Build source code _incrementally_ (do not build what was already built
  before): `./installers.cmd -Dintellij.build.incremental.compilation=true`

## Running IntelliJ IDEA

To run the IntelliJ IDEA built from source, choose **Run | Run** from the main menu. This will use the preconfigured run configuration "*
*IDEA**".

### Update Testlum Engine Version For Testlum IDE
To update Testlum Engine version in Testlum IDE you need to follow next steps:
* Build jar file **(testlum-with-dependencies.jar)** from Testlum project with your changes
* Copy created jar file to `<TESTLUM_IDE_HOME>/java/idea-ui/resources/assets/mvnw` and during copying process add `.bin` extension to jar file
* Updated Testlum Engine jar should be in following place - `<TESTLUM_IDE_HOME>/java/idea-ui/resources/assets/mvnw/testlum-with-dependencies.jar.bin`
