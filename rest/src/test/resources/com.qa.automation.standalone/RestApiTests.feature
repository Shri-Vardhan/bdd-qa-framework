@All
Feature: API end point scenarios

  Scenario: URL construction
    Then construct standardUrl
    Then construct "library" url
    Then construct "library" url with version "1"
    Then get standardUrl status code

  Scenario: Convert Json to a valid Json
    Then convert "library" url Json file to a valid Json file

  Scenario: Get operations
    Then get "library" url status code
    Then get "library" url with version "1" status code
    Then get "library" url output to string
    Then get "library" url with argument "1" output to string

  Scenario: Add Update and Delete operations
    Then Add book with id 3
    Then Update book with id 3
    Then Delete book with id 3

  Scenario: Serialization
    Then serilize "db" url output as jsonobject
    Then serilize bookId "1" from "library" url to jsonobject
    Then serialize json file into JsonObject

  Scenario: Search Json file using LAMDA expression
    Then On "db" url count number of books with title equal to "Business Concepts"
    Then On "db" url search book with title "Business Concepts" AND by author "Alex"
