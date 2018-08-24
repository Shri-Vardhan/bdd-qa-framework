@All
Feature: API end point scenarios

  Scenario: URL construction
    Then serilize bookId "1" from "library" url to jsonobject using RestAssure
    Then Get library api response as String
    Then Get library api status code
    Then Get library api response time