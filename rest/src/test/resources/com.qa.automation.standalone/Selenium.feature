@All
Feature: Open browser

  Scenario: Initialize static driver
    Given Load application url
    Then Load url "http://youtube.com"

  Scenario: Elements on a webpage
    Then print all buttons on a page
    Then print all input fields on a page




