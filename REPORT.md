# System Information

- Using VS code version Version: 1.148.0 on Fedora Linux 43 (Workstation Edition).
- Using Java version 25 from the Maven install. More information below.

# Initial Setup

- The first thing I tried to was to follow the instructions on the readme which needed me to run the command 'mvn install'
- This command produced a 'command not found' error while running it from the root of the project.
- For my OS, I used the command 'sudo dnf install maven', after which maven was able to successfully report installation with the following information:
![alt text](./ReportImages/image.png)
- As shown from the above screenshot, my maven install is running Java 25.

# Running the Project

- Upon using the other supplied command in the README, 'mvn javafx:run -pl View', I was met with multiple warnings and errors, as well as a complete failure to build the project.
- Some of the warnings were largely relating to terminally depreciated mmethods, which after a quick google search means that the method being warned of is slated for removal/already has been removed.
- Another warning was that the plugin version for org.jooq:jooq-codegen-maven being missing, as well as multiple POM files being missing, namely the POMs for sudoku.model:ModelProject:jar:2.0-SNAPSHOT, sudoku.dao:DaoProject:jar:2.0-SNAPSHOT and sudoku.jdbcdao:JdbcDaoProject:jar:2.0-SNAPSHOT.

- There are two resources that immediately stood out to me, one being the link to maven's DependencyResolutionException page [here](http://cwiki.apache.org/confluence/display/MAVEN/DependencyResolutionException), and the other being to use -e to view the full stacktrace.
- The link points to this error being due to missing dependencies and dependency information.
- I ran into a bit of a wall here looking at the pom files and their dependencies. All the pom files are there in the individual project folders, but they aren't being run for some reason


# Overall Maintainability Assessment

- The most recent commit was commit a65fe49, which was over 2 years ago on June 23, 2024:

![alt text](./ReportImages/image-1.png)

- Due it having been so long since a new commit, nobody seems to be maintaining this codebase/repo anymore, especially given that it has only one contributor.
