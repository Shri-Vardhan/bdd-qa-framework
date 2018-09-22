@All @ReadProperties
Feature: Feature file to read property values

  Scenario: Scenario to read properties defined in local module
    Then Read Library API "protocol" value
    Then Read Library API "host" value
    Then Read Library API "port" value
    Then Read Library API "base" value
    Then Read Library API "version" value

  Scenario: Execute methods in common module
    Then read "Sqlserver" properties
    Then read "Oracle" properties