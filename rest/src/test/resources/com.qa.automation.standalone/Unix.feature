@Unix
Feature: Feature to test scenarios on Linux machine

  @JenkinSlave
  Scenario: Execute command on Jenkin Salve (unix machine)
    Then execute command "ls -l" on Jenkin slave machine
    Then execute command "pwd" on Jenkin slave machine
    Then execute command "ls -l ~/" on Jenkin slave machine
    Then execute command "ls -l /home/chandra/" on Jenkin slave machine
    Then execute command "mkdir /home/chandra/deleteNow" on Jenkin slave machine

    # Copy file from repository to home directory
    Then execute command "cp pom.xml ~/" on Jenkin slave machine
    Then execute command "cp pom.xml /home/chandra/" on Jenkin slave machine


#  @JenkinSlave
#  Scenario: Working on Jenkin Salve (unix machine)s
#    Then Check if user "chandra" had access to server "192.168.0.53"
