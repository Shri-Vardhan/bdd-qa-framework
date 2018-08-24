package com.qa.automation.common;

import org.apache.log4j.Logger;
import org.hamcrest.Matcher;
import org.junit.Assert;
import org.junit.runners.model.MultipleFailureException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@Component
public class AssertFailureCollector {
    private final static Logger LOGGER = Logger.getLogger(AssertFailureCollector.class);

    private List<Throwable> errors = new ArrayList();

    public void checkFailures() throws Throwable {
        MultipleFailureException.assertEmpty(this.errors);
    }

    public void addFailure(String reason) {
        LOGGER.error(reason);
        this.errors.add(new AssertionError(reason));
    }

    public void addError(Throwable error) {
        LOGGER.error(error);
        this.errors.add(error);
    }

    public <T> void checkThat(T value, Matcher<T> matcher) {
        this.checkThat("", value, matcher);
    }

    public <T> void checkThat(final String reason, final T value, final Matcher<T> matcher) {
        this.checkSucceeds(new Callable<Object>() {
            public Object call() throws Exception {
                Assert.assertThat(reason, value, matcher);
                return value;
            }
        });
    }

    public <T> T checkSucceeds(Callable<T> callable) {
        try {
            return callable.call();
        } catch (Throwable error) {
            this.addError(error);
            return null;
        }
    }

    public void begin() {
        errors.clear();
    }

    public void end() throws Throwable {
        checkFailures();
        errors.clear();
    }
}
