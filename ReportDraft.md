# System Information

- Using VS code version Version: 1.148.0 on Fedora Linux 43 (Workstation Edition).
- Using Java version 25 from the Maven install. More information below.

# Initial Setup

- The first thing I tried to was to follow the instructions on the readme which needed me to run the command 'mvn install'
- This command produced a 'command not found' error while running it from the root of the project.
- For my OS, I used the command 'sudo dnf install maven', after which maven was able to successfully report installation with the following information:
![alt text](./ReportImages/image.png)
- As shown from the above screenshot, my maven install is running Java 25.

# Steps I took to run the project

I decided to transcribe my thought process as well as all the things I tried in order to give you both the steps I took as well as my reasoning:

- Upon using the other supplied command in the README, 'mvn javafx:run -pl View', I was met with multiple warnings and errors, as well as a complete failure to build the project.
- Some of the warnings were largely relating to terminally depreciated mmethods, which after a quick google search means that the method being warned of is slated for removal/already has been removed.
- Another warning was that the plugin version for org.jooq:jooq-codegen-maven being missing, as well as multiple POM files being missing, namely the POMs for sudoku.model:ModelProject:jar:2.0-SNAPSHOT, sudoku.dao:DaoProject:jar:2.0-SNAPSHOT and sudoku.jdbcdao:JdbcDaoProject:jar:2.0-SNAPSHOT.

- There are two resources that immediately stood out to me, one being the link to maven's DependencyResolutionException page [here](http://cwiki.apache.org/confluence/display/MAVEN/DependencyResolutionException), and the other being to use -e to view the full stacktrace.
- The link points to this error being due to missing dependencies and dependency information.

- I ran into a bit of a wall here looking at the pom files and their dependencies. All the pom files are there in the individual project folders, but they aren't being run for some reason
- After looking at the stacktrace more closely, it seems that the pom for View is running just fine, but only that. After noticing this, I looked at the command 'mvn javafx:run -pl View' again, and saw through 'mvn --help' that the -pl switch specifies that only arguments stated after -pl will be built. Due to this only View was being built and run.

- I tried to run 'mvn javafx:run -pl View' as an experiment. This caused the Model project's pom file to be run and its dependencies to be installed. I think the error might actually be from the run command not running all the projects, which would allow them all to build.
- I tried to run all of the 'mvn javafx:run' commands for each folder in the repo in sequence and just 'mvn javafx:run', but that didn't work either. That should maybe take care of the actual dependencies but that still doesn't solve the issue of the build not running. After taking a look at the pom.xml in the root folder and saw that all the projects are listed as seperate modules:

![alt text](./ReportImages/image3.png)

- I still think that I need to somehow run them all at the same time. I accidentally missed the fact that I got a new error for just running 'mvn javafx:run' talking about how 'the output folder is empty'. I then just tried 'mvn install' again, and it seemed to have actually done something and installed a lot more things. To be honest, I'm not quite sure why the did something this time round, my best guess would be that running all pom.xml files in the folder installed some dependencies allowing the install to run.

- Now that the install is running, I see that I'm getting an error stating that jooq cannot find the symbol for version '3_21'. I'm assuning this might be relating to the outdated dependencies from earlier. I see that in the pom.xml in the root, all the files relating to jooq are version 3.19.9. So I will try and change this to 3.21.0 or something later to see if that fixes anything.
- After changing the jooq dependencies to use 3.21.0, the install finally worked:

![alt text](./ReportImages/image4.png)

- With the fixes above, the project was finally able to run:

![alt text](./ReportImages/firstRun.png)

# Explaining the project

Explain, in your own words, what the project does.

    What problem does it solve?
    What are its major features?
    How does a user interact with it?

- This is a Java implementation of the popular game Sudoku targeting PCs.

- Its major features are:
1. Support for English and Polish(I think).
2. Difficulty levels, ranging from Easy, Medium and Hard.
3. The ability to save and load ongoing games to the file system or the app's database.

- Players can interact with the game through their keyboard and mouse/trackpad. The mouse is used to select various UI items and select boxes in which te enter numbers into using the keyboard.
- Here is my proof that I changed a label:
![Label text](./ReportImages/labelChange.png)

# Architecture Exploration

- 1 persistence layer with two swappable implementations, Dao for writing to the file system, and JdbcDao for writing to an SQL database
- 1 model layer
- 1 View/presentation layer

- The architecture seems to be a mix of MVC and layered architecture. With MVC being more dominant. There is 1 main persistence interface that both FileSudokuBoardDao and JdbcSudokuBoardDao implement. These persistence implementations are located in Dao and JdbcDao.
- The Model layer possesses the classes responsible for the objects of the Sudoku game board, for example SudokuBoard, SudokuBox, SudokuColumn, etc.
- The View layer contains its own MVC implementation and contains all the UI code, icons, label text, etc. Layout information for the UI is stored in the .fxml in the resources folder with the MainMenuController and GameController classes being effectively what runs the app with MainMenuController being the entrypoint.
- The View layer does have some logic in it, as it contians an enum responsible for doing some of the logic around difficulties, namely DifficultyEnum.java


- There are some areas of high coupling. For example, in GameController on line 66, a new SudokuBoard and BackTrackingSudokuSolver are created, with neither being injected at any point in time:

![coupling text](./ReportImages/coupling.png)

- MainMenuController is doing way too much, and so its cohesion is low. It's responsible for starting the game and listing as well as switching languages and loading games from the filesystem or database and switching difficulties.

# Testing

- There are tests in the repository within each of the root layer folders except for View.
- All the tests run without failure except for the JdbcDao tests. I noticed that the tests run upon install, and they succeed there, but when run independently I have issues running them.
- Here is the JdbcDao test failing:
![Jdbc test fail](./ReportImages/testfail.png)
- This lowers the maintainability of the codebase as it is another thing that can be labelled as tech debt and a genuine bug with the Jdbc tests.
- Since I noted earlier that the View folder had DifficultyEnum.java, I figured that needed to be tested so I added a test to check that the enum clears the expected number of fields for difficulties.

# Maintenance Opportunities

- There is no way for the user to delete a game from the database. 
- It would also be convinient and accessible for users to also be able to delete games saved onto the file system from the app instead of having to do that manually.


# Overall Maintainability Assessment

- The most recent commit was commit a65fe49, which was over 2 years ago on June 23, 2024:

![alt text](./ReportImages/image-1.png)

- Due it having been so long since a new commit, nobody seems to be maintaining this codebase/repo anymore, especially given that it has only two contributors.
