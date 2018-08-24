@All
Feature: Asserting

  Scenario: Assert failure collection
    Then Assert failure collection: check spelling "Colour" is same as "Colour"

  Scenario: Assert on data types
    Then Assert on Integer values
    Then Assert on Double values
    Then Assert on BigDecimal values
    Then Assert two boolean values
    Then Assert on strings

  Scenario: Assert on collections
    Then Assert on collections array Integers
    Then Assert on collections array Strings
    Then Assert on collections List
    Then Assert on collections Matchers
    Then Assert on collections HashSet
    Then Assert on collection HashMap

  Scenario: Assert on Xpath
    Then Assert on Xpath

  Scenario: Other Asserts
    Then Assert message "Chandra" with a list of values
    Then check actual value is anything
    Then Assert on objects
    Then compare two object property values
   # Then match multiple attributes of an object within a single assertion