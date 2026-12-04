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
- Another warning was that the plugin version for 


# Overall Maintainability Assessment

- The most recent commit was commit a65fe49, which was over 2 years ago on June 23, 2024:

![alt text](./ReportImages/image-1.png)
- Due it having been so long since a new commit, nobody seems to be maintaining this codebase/repo anymore, especially given that it has only one contributor.
