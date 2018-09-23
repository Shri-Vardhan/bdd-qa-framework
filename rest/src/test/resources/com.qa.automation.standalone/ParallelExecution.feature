@All
@Parallel
Feature: Execute two scenarios in parallel

  @stage01
  Scenario: Scenario01 executes in parallel
    #Then check IF GUESSNUMBER "15" ISEQUAL TO RANDOMNUMBER for every "5" sec with max timeout of "120" sec
    Then test


  @stage02
  Scenario: Scenario02 executes in parallel
    #Then check IF GUESSNUMBER "10" ISEQUAL TO RANDOMNUMBER for every "5" sec with max timeout of "120" sec
    Then test