  # Scenario in this feature file prints scenario details in cucumber Report like
  # Scenario name, if Scenario failed, tags attached to scenario, its Id,
  # Also take snapshot and write it to Cucumber report - You should Run test using Runner class
  # Create a folder Screenshots and save file in the folder using scenario name as image name

  @Tag01 @Tag02
  Feature: Default Hsooks and Tagged Hooks

    @Tag03
    Scenario: Execute Before and After Default Hooks code
      Then Load url "http://youtube.com"
      Then print scenario details on Console and on Cucumber report
