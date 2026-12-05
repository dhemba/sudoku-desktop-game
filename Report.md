# Project Onboarding and Codebase Assessment

## 1. Repo Link

- Here is a link to my fork of the repo: https://github.com/dhemba/sudoku-desktop-game

## 2. System Information

The project was examined and built in the following environment:

- **Operating system:** Fedora Linux 43 (Workstation Edition)
- **IDE/editor:** Visual Studio Code, version 1.148.0
- **Java:** Version 25, as reported by the Maven installation
- **Build tool:** Apache Maven, installed through Fedora's package manager

## 3. Initial Setup

The first step was to follow the setup instructions in the repository's README, which called for running:

```bash
mvn install
```

When I ran this command from the repository root, the terminal returned a `command not found` error. This indicated that Maven was not installed or was not available on the system's `PATH`.

On Fedora, I installed Maven using:

```bash
sudo dnf install maven
```

After the installation completed, I checked that Maven was available. It reported its version and Java runtime information successfully:

![Maven installation and environment information](./ReportImages/image.png)

As shown in the screenshot, Maven was running with Java 25.

## 4. Steps Taken to Run the Project

I documented the troubleshooting process, including both the commands I tried and the reasoning behind each step.

### 4.1 Initial build failure

After installing Maven, I tried the other command supplied in the README:

```bash
mvn javafx:run -pl View
```

This produced several warnings and errors, and the project failed to build.

Some of the warnings concerned **terminally deprecated methods**. My understanding from investigating these warnings is that the methods have been deprecated for removal, meaning they may be removed in a future Java release. These warnings were worth noting, although they did not necessarily explain the immediate build failure.

Maven also reported that the version for the `org.jooq:jooq-codegen-maven` plugin was missing. In addition, it reported that it could not resolve several project artifacts:

- `sudoku.model:ModelProject:jar:2.0-SNAPSHOT`
- `sudoku.dao:DaoProject:jar:2.0-SNAPSHOT`
- `sudoku.jdbcdao:JdbcDaoProject:jar:2.0-SNAPSHOT`

Two resources seemed particularly relevant at this stage:

1. [Maven's DependencyResolutionException documentation](http://cwiki.apache.org/confluence/display/MAVEN/DependencyResolutionException), which discusses errors that occur when Maven cannot resolve required dependencies or their dependency information.
2. Maven's `-e` option, which displays the full exception stack trace and can provide more detail about the cause of a failure.

### 4.2 Investigating the module selection

I initially had difficulty understanding why Maven could not resolve the project dependencies. The relevant `pom.xml` files were present in their individual project directories, but it appeared that Maven was not processing all of them during the build.

After examining the stack trace more closely, I found that the `View` project's POM appeared to be executing, while the other modules did not appear to be built as part of the same invocation.

I then revisited the original command:

```bash
mvn javafx:run -pl View
```

By checking Maven's help output with `mvn --help`, I found that `-pl` selects the projects to include in a multi-module build. Since the command specified only `View`, I suspected that Maven was attempting to run that module without first building the other project modules it depended on.

This seemed like a plausible explanation for the unresolved artifacts.

I experimented with the command again and observed Maven processing the `Model` project's POM and installing its dependencies. This suggested that the issue could be related to the way the modules were being selected and built, rather than the POM files being absent.

### 4.3 Trying to build the modules separately

I next tried running the following command from each project directory, in sequence:

```bash
mvn javafx:run
```

I also tried running the command from the repository root. Neither approach resolved the issue.

I then inspected the root `pom.xml` and noticed that the project components were declared as separate Maven modules:

![Modules declared in the root POM](./ReportImages/image3.png)

This confirmed that the repository was configured as a multi-module Maven project. I suspected that the modules needed to be built together from the root project, rather than by attempting to run each one independently.

During this process, I also noticed an error from the root-level `mvn javafx:run` attempt indicating that the output folder was empty. I had initially overlooked this additional error.

### 4.4 Running the Maven installation

I tried the root-level installation command again:

```bash
mvn install
```

This time, Maven appeared to make substantially more progress and installed additional project artifacts and dependencies.

I am not certain why this attempt progressed further than the earlier ones. My working theory was that the previous attempts to process the individual POM files had made some required artifacts available locally, allowing the root-level installation to proceed. This is a possible explanation rather than something I independently verified.

### 4.5 Resolving the jOOQ version issue

Once the installation progressed further, I encountered another error. jOOQ could not find a symbol associated with version `3_21`.

I suspected that this was caused by a mismatch between the jOOQ version expected by the source code and the version configured in the Maven project. When I inspected the root `pom.xml`, I found that the jOOQ-related declarations were using version `3.19.9`.

To test this possibility, I changed the relevant jOOQ dependency and plugin version declarations to `3.21.0`.

After making this change, I ran the installation again:

```bash
mvn install
```

The installation then completed successfully.

![Successful Maven installation](./ReportImages/image4.png)

Although changing the jOOQ version was followed by a successful build, I have not independently established whether the version mismatch was the only cause of the previous failure.

### 4.6 Verifying the application launch

With the changes above in place, I attempted to run the application again. It successfully built and launched:

![Successful first application launch](./ReportImages/firstRun.png)

This confirmed that I was able to get the application running in my environment.

## 5 Project Overview

The project is a Java implementation of the popular Sudoku puzzle game, intended to run on desktop computers.

### 5.1 Major features

The features I identified include:

1. **Language support:** The application appears to support English and Polish. I have not independently verified the full extent of the language support.
2. **Difficulty levels:** Users can select Easy, Medium, or Hard difficulty.
3. **Save and load functionality:** Users can save ongoing games and load them later, with support for both the file system and the application's database.

### 5.2 User interaction

Players interact with the application using a keyboard and mouse or trackpad. The mouse or trackpad is used to navigate the interface and select cells on the Sudoku board. Players then use the keyboard to enter numbers into the selected cells.

I also verified that I could change a label in the application:

![Changed label in the application](./ReportImages/labelChange.png)

## 6. Architecture Exploration

### 6.1 High level overview

The codebase appears to be organized into three main layers:

- **Persistence layer:** Provides two interchangeable implementations:
  - `Dao`, which handles persistence to the file system.
  - `JdbcDao`, which handles persistence through an SQL database.
- **Model layer:** Contains the core objects and domain logic associated with the Sudoku game.
- **View layer:** Contains the presentation code and user interface.

### 6.2 Layering

The architecture appears to be a combination of Model-View-Controller (MVC) and layered architecture, with MVC being more prominent in the presentation layer.

There is a shared persistence interface implemented by both `FileSudokuBoardDao` and `JdbcSudokuBoardDao`. These implementations are located in the `Dao` and `JdbcDao` modules, respectively. This allows the application to use different persistence mechanisms through a common abstraction.

The **Model** layer contains the classes representing the core components of the Sudoku game, such as `SudokuBoard`, `SudokuBox`, and `SudokuColumn`.

The **View** layer contains its own MVC structure and the application's user interface code, including icons and label text. The UI layout is defined in FXML files under the resources directory. `MainMenuController` and `GameController` handle much of the interaction between the interface and the application logic, with `MainMenuController` acting as the apparent entry point for the UI flow.

The View layer also contains some application logic. For example, `DifficultyEnum.java` handles logic associated with the available difficulty levels.

### 6.3 Coupling

I noticed some areas where dependencies appear to be tightly coupled. For example, in `GameController` around line 66, the code directly creates instances of `SudokuBoard` and `BackTrackingSudokuSolver`. These dependencies do not appear to be injected:

![Direct object creation in GameController](./ReportImages/coupling.png)

Creating these objects directly inside the controller makes the dependencies less flexible. It can also make isolated testing more difficult, since the controller is responsible for constructing the objects it relies on.

### 6.4 Cohesion

`MainMenuController` appears to have a particularly broad set of responsibilities. It handles starting games, listing and switching languages, loading games from either the file system or database, and changing difficulty settings.

Having so many responsibilities in one controller suggests low cohesion. Separating these responsibilities into smaller components or services could make the code easier to understand, test, and maintain.

## 7 Testing

The repository contains tests in each of the main project-layer directories, with the exception of `View`.

In my testing, the tests generally ran without failure, with one notable exception: the `JdbcDao` tests.
I saw that the JDBC tests appeared to pass when executed as part of the Maven installation, but I encountered errors when attempting to run them independently:

![JdbcDao tests failing when run independently](./ReportImages/testfail.png)

This difference in behaviour needs further investigation. It may indicate an issue with the test configuration or the database setup, I'm not quite sure what the root cause of this issue is.

Because of this, the tests that cannot be run reliably and independently create a maintainability concern. This is technical debt that should be investigated, because it reduces confidence in the test suite and makes future changes harder to validate.

I also noticed that the `View` layer contains `DifficultyEnum.java`, which has logic associated with the application's difficulty settings. Since this logic was not covered by the existing tests, I added a test to verify that the enum clears the expected number of fields for each difficulty level.

## 8. Maintenance Opportunities

I identified a couple of potential improvements to the application's functionality:

- **Deleting database saves:** There does not appear to be a way for users to delete a game saved in the database.
- **Deleting file-system saves through the application:** It would be more convenient and accessible if users could also delete saved games stored on the file system directly through the application, rather than having to locate and remove those files manually.

Adding these features would give users more control over their saved games and provide a more consistent save-management experience across both persistence implementations.

## 9. Overall Maintainability Assessment

The most recent commit I found was `a65fe49`, dated June 23, 2024, more than two years before this review:

![Most recent commit in the repository](./ReportImages/image-1.png)

The repository also appears to have only two contributors.

The age of the latest commit and the small number of contributors may suggest that the project is no longer actively maintained, sothe lack of recent visible activity is worth noting. 
This combined with the issues identified during setup and testing, including the jOOQ version inconsistency, the independently failing JDBC tests, and the responsibilities concentrated in `MainMenuController`, I do believe that there are several areas that could benefit from maintenance.

Overall, the project has a decently layered structure and provides separate persistence implementations, but there are opportunities to improve dependency management, test reliability, separation of responsibilities, and quality of life
