@All
Feature: Feature to test shared storage functionality

  Scenario: To set and then read value from shared storage
    Given Store CountryName "India" as key and captial "Delhi" as its value in shared storage
    Then Read capital for country name "India" from shared storage

