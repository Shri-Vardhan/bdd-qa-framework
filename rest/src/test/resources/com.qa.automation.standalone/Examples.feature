@All
Feature: Examples on cucumber

  Scenario: Single step implementation for two steps
    Then CREATE table in the database
    Then ADD table in the database

  Scenario: Serialize data table as Java object
    Then serialize below data table as java Object and print values
      | locations     | name  | bookId |
      | ["a","b","c"] | BookA | ["a"]  |
      | ["c","d"]     | BookB | ["b"]  |

  Scenario: Read DataTable as map using column names then print values
    Then read datatable as map using column names
      | locations     | name  | bookId |
      | ["a","b","c"] | BookA | ["a"]  |
      | ["c","d"]     | BookB | ["b"]  |

  Scenario: Generate 3 sets of duplicate data from given dataTable to a new DataTable
    Then generate 3 sets of below table to a new dataTable
      | locations     | name  | bookId | printed-date |
      | ["a","b","c"] | BookA | ["1"]  | 1519888988   |
      | ["c","d"]     | BookB | ["2"]  | 1519888988   |

  Scenario: Read string array to an array
    Then give datatable with locations in string array
      | locations     |
      | ["a","b","c"] |
      | ["c","d"]     |