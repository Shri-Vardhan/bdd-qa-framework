package com.qa.automation.rest.steps;

import cucumber.api.PendingException;
import cucumber.api.java.en.Then;

import java.time.Duration;
import java.time.Instant;
import java.util.Random;

public class ParallelStep {

    @Then("^check IF GUESSNUMBER \"([^\"]*)\" ISEQUAL TO RANDOMNUMBER for every \"([^\"]*)\" sec with max timeout of \"([^\"]*)\" sec$")
    public void checkIFGUESSNUMBERISEQUALTORANDOMNUMBERForEverySecWithMaxTimeoutOfSec(int guessNumber, int interval, int timeout) {
        checkStatus(guessNumber, interval, timeout);
    }

    public void checkStatus(int guessNumber, int interval, int timeout) {
        Instant start = Instant.now();

        while (Duration.between(start, Instant.now()).getSeconds() <= timeout) {
            thinking(interval);

            int randomNumber = getRandom(1, 25);
            if (randomNumber == guessNumber) {
                System.out.println("Random number " + randomNumber + " is equal to Guess nunber " + guessNumber + " after " + Duration.between(start, Instant.now()).getSeconds() + " seconds");
                break;
            }
            System.out.println("Random number " + randomNumber + " is NOT equal to Guess nunber " + guessNumber + " after " + Duration.between(start, Instant.now()).getSeconds() + " seconds");

        }
    }

    public void thinking(int timeUnit) {
        try {
            Thread.sleep(1000 * timeUnit);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public int getRandom(int min, int max) {
        return new Random().nextInt((max - min) + 1) + min;
    }

    @Then("^test$")
    public void test() throws Throwable {
        // Write code here that turns the phrase above into concrete actions
        throw new PendingException();
    }
}
