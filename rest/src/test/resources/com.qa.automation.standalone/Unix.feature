@Unix
Feature: Feature to test scenarios on Linux machine

  @JenkinSlave
  Scenario: Execute command on Jenkin Salve (unix machine)
    Then execute unix command "ls -l"
    Then execute unix command "pwd"
    Then execute unix command "ls -l ~/"
    Then execute unix command "ls -l /home/chandra/"
    Then execute unix command "mkdir /home/chandra/deleteNow"

    # Copy file from repository to home directory
    Then execute unix command "cp src/test/resources/files/unix_tutorial_01.pdf /home/chandra/"

    # Excute a shell script stored in the repository
    Then execute unix command "sh src/test/resources/scripts/simpleShellScript.sh"
    Then execute unix command "sh src/test/resources/scripts/PrintJenkinEnvironmentVariables.sh"




#  @JenkinSlave
#  Scenario: Working on Jenkin Salve (unix machine)s
#    Then Check if user "chandra" had access to server "192.168.0.53"
