@Unix
Feature: Feature to test scenarios on Linux machine

  @JenkinSlave
  Scenario: Working on Jenkin Salve (unix machine)s
    Then execute sh command on Jenkin slave machine

##  @JenkinServer
 # Scenario: Working on Jenkin Salve (unix machine)s
  #  Then Check if user "chandra" had access to server "192.168.0.53"

  #@CloudServer
  #Scenario: Working on Jenkin Salve (unix machine)s
    #Then Check if user "chandra" can access sever "aws.com" from jenkins node
    #Then Check if user "chandra" had access to folder "/home/chandra/" on server "192.168.1.96"
