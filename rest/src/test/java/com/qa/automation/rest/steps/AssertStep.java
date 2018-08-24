package com.qa.automation.rest.steps;

import com.qa.automation.common.AssertFailureCollector;
import cucumber.api.java.en.Then;
import org.hamcrest.Matcher;

import java.math.BigDecimal;
import java.util.*;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.hamcrest.core.Every.everyItem;
import static org.hamcrest.core.IsNot.not;
import static org.junit.Assert.*;

//https://www.javacodegeeks.com/2015/11/hamcrest-matchers-tutorial.html

public class AssertStep {
    private final AssertFailureCollector failureCollector;

    public AssertStep(AssertFailureCollector failureCollector) {
        this.failureCollector = failureCollector;
    }

    @Then("^Assert failure collection: check spelling \"([^\"]*)\" is same as \"([^\"]*)\"$")
    public void assertFailureCollectionInSpellCheckIsSameAs(String value01, String value02) throws Throwable {
        failureCollector.begin();
        failureCollector.checkThat("Check 1st spelling with 'colour'", value01, is("Colour"));
        failureCollector.checkThat("Comparing 1st value with 2nd value ", value01, is(equalTo(value02)));
        failureCollector.end();
    }

    // Assert Integers
    @Then("^Assert on Integer values$")
    public void assert_an_integer_value() throws Throwable {
        int a = 10;
        // JUnit asserts
        assertEquals("Show this message when assert fails", 10, a);
        assertNotEquals("Show this message when assert fails", 11, a);

        // Hamcrest asserts
        assertTrue("", 5 > 3);
        assertThat("", a, is(10));
        assertThat("", 6, is(greaterThan(3)));
        assertThat("", 6, is(greaterThanOrEqualTo(6)));
        assertThat("", 6, hasToString("6"));
        assertThat("Show this message when assert fails", 10, is(a));
        assertThat("Show this message when assert fails", 10, equalTo(a));
        assertThat("Show this message when assert fails", 10, is(equalTo(a)));
        assertThat("Show this message when assert fails", 11, is(not(equalTo(a))));
    }


    //Assert Double
    @Then("^Assert on Double values$")
    public void assertDoubleValue() {
        Double testValue = 6.3;
        assertThat(testValue, is(closeTo(6, 0.5)));
        assertThat(testValue, hasToString(containsString(".")));
    }


    // Assert BigDecimals
    @Then("^Assert on BigDecimal values$")
    public void assertBigDecimal() {
        BigDecimal testValue = new BigDecimal(324.0);
        assertThat(testValue, is(closeTo(new BigDecimal(350), new BigDecimal(50))));
    }


    // Boolean assertion
    @Then("^Assert two boolean values$")
    public void assertTwoBooleanValues() {
        boolean a = true, b = true, c = false;
        assertThat(a, is(b));
        assertThat(a, equalTo(b));
        assertThat(a, is(equalTo(b)));
        assertThat(a, is(not(equalTo(c))));

        assertEquals(a, b);
        assertNotEquals(a, c);
    }


    // Assert Strings
    @Then("^Assert on strings$")
    public void assert_strings() {
        String stringA = "";
        String stringB = null;
        String stringC = "this is my value";

        assertThat("", stringA, isEmptyString());
        assertThat("", stringA, isEmptyOrNullString());

        assertThat("", stringB, isEmptyOrNullString());
        assertThat("", stringB, nullValue());

        assertThat("", stringC, startsWith("this"));
        assertThat("", stringC, endsWith("lue"));
        assertThat("", stringC, equalTo("this is my value"));
        assertThat("", stringC, equalToIgnoringCase("this is my VaLuE"));
        assertThat("", stringC, notNullValue());
        assertThat("", stringC, containsString("alu"));
        assertThat("", stringC, comparesEqualTo("this is my value"));
        assertThat("", stringC, stringContainsInOrder(Arrays.asList("is", "value")));
        assertThat("", stringC, allOf(startsWith("th"), containsString("my"), endsWith("ue")));
        assertThat("", stringC, anyOf(containsString("is"), containsString("missing string")));
        assertThat("", stringC, both(startsWith("this")).and(endsWith("value")));
        assertThat("", stringC, either(startsWith("this")).or(endsWith("Chandra!")));
        // assertThat(stringC, equalToIgnoringWhiteSpace("this is my value"));
    }


    // Collections : Integers
    @Then("^Assert on collections array Integers$")
    public void assertOnArrayIntegers() {
        Integer[] ints = new Integer[]{7, 5, 12, 16};

        assertThat(ints, is(notNullValue()));
        assertThat(ints, is(arrayWithSize(4)));
        assertThat(ints, is(arrayContaining(7, 5, 12, 16)));
        assertThat(ints, is(arrayContaining(7, 5, 12, 16)));
        assertThat(ints, hasItemInArray(5));
        assertThat(ints, hasItemInArray(is(greaterThan(6))));
    }


    //Collections : Strings
    @Then("^Assert on collections array Strings")
    public void assertOnArrayString() {
        String[] testValues = {"why", "hello", "there"};
        String[] specifiedValues = {"why", "hello", "there"};

        assertThat(testValues, is(arrayWithSize(3)));
        assertThat(testValues, is(arrayWithSize(greaterThan(2))));
        assertThat(testValues, is(arrayContaining("why", "hello", "there")));
        assertThat(testValues, is(arrayContaining(startsWith("wh"), equalTo("hello"), endsWith("here"))));
        assertThat(testValues, is(arrayContainingInAnyOrder("hello", "there", "why")));
        //assertThat("",testValues, array(startsWith("why"), containsString("there"), instanceOf(String.class)));
        assertThat(testValues, equalTo(specifiedValues));
    }


    // Collections : List
    @Then("^Assert on collections List")
    public void assert_on_List() {

        List<String> newstrings = Arrays.asList("why", "hello", "there");
        assertThat("", newstrings, contains("why", "hello", "there"));
        assertThat("", newstrings, hasSize(3));
        assertThat("", newstrings, hasSize(lessThan(10)));

        assertThat("", newstrings, contains("why", "hello", "there"));
        assertThat("", newstrings, containsInAnyOrder("why", "hello", "there"));

        List<Integer> integerlist = Arrays.asList(5, 2, 4);
        assertThat("", integerlist, hasSize(3));
        assertThat("", integerlist, hasItem(4));
        assertThat("", integerlist, hasItem(is(greaterThan(4))));
        assertThat("", integerlist, contains(5, 2, 4));
        assertThat("", integerlist, containsInAnyOrder(2, 4, 5));
        assertThat("", integerlist, everyItem(greaterThan(1)));
        assertThat("", integerlist, hasItems(4, 2));
        assertThat("", integerlist, hasItems(greaterThan(1), lessThan(10)));

        //Does the input list contain only one item which matches the input matcher?
        List<String> stringList1 = Arrays.asList("hello");
        assertThat("", stringList1, contains(startsWith("he")));

        //Does the input list contain items which match all of the matchers in the input vararg matchers, in order?
        List<String> stringList2 = Arrays.asList("why", "hello", "there");
        assertThat("", stringList2, contains(startsWith("why"), endsWith("llo"), equalTo("there")));
    }


    @Then("^Assert on collections Matchers$")
    public void assertOnCollectionsListMatchers() throws Throwable {
        List<String> strings = Arrays.asList("why", "hello", "there");
        List<org.hamcrest.Matcher<? super String>> matchers = new ArrayList<>();
        matchers.add(startsWith("wh"));
        matchers.add(endsWith("lo"));
        matchers.add(equalTo("there"));
        assertThat(strings, contains(matchers));
        assertThat(strings, containsInAnyOrder(matchers));
        assertThat(strings, containsInAnyOrder(endsWith("llo"), equalTo("there"), startsWith("why")));

        //Iterable of Matchers
        String test = "Hello, world!";
        List<Matcher<? super String>> iteMatchers = Arrays.asList(containsString("world"), startsWith("Hello"));
        assertThat(test, allOf(iteMatchers));

        List<Matcher<? super String>> anyMatchers = Arrays.asList(containsString("chandra"), startsWith("Hello"));
        assertThat(test, anyOf(anyMatchers));
    }


    @Then("^Assert on collections HashSet$")
    public void assertOnCollectionsHashSet() {
        Set<String> testCollection = new HashSet<>();
        assertThat("", testCollection, is(empty()));

        //matches if the input collection is of the given type and is empty
        assertThat(testCollection, is(emptyCollectionOf(String.class)));

        //matches if the input Iterable has no value
        assertThat(testCollection, is(emptyIterable()));

        //matches if the input Iterable has no values and is of the given type
        assertThat(testCollection, is(emptyIterableOf(String.class)));

        // Example for isIn
        Set<Integer> set = new HashSet<>();
        set.add(3);
        set.add(6);
        set.add(4);
        assertThat(4, isIn(set));
        assertThat(set, iterableWithSize(3));
        assertThat(set, iterableWithSize(lessThan(4)));
    }


    //Assert using anyOf
    @Then("^Assert message \"([^\"]*)\" with a list of values$")
    public void compareValueWithAListOfValues(String actualMessage) {
        assertThat(actualMessage, anyOf(is("Ch"), is("Chandra"), is("Chandu")));
        assertThat(actualMessage, anyOf(is("Chandra"), containsString("Chan"), is("Chandu"), containsString("Ch")));
    }


    // actualValue is Anything
    @Then("^check actual value is anything$")
    public void checkActualValueIsAnything() {
        String myString = "hello";
        assertThat(myString, is(anything()));
    }


    @Then("^Assert on objects$")
    public void assertOnObjects() {
        Object ObjA = new Object();
        EventObject ObjB = new EventObject(ObjA);

        assertThat(ObjB, is(eventFrom(ObjA)));
        assertThat(ObjB, is(eventFrom(EventObject.class, ObjA)));
        assertThat(ObjB, instanceOf(Object.class));

        AssertMethod a = new AssertMethod(1, "lost watch", "lost my wathch in movie theather");
        AssertMethod b = new AssertMethod(1, "lost watch", "lost my wathch in movie theather");

        //assertThat("", a, hasProperty("text"));
        //assertThat("", a, hasProperty("summary", Matchers.equalTo("lost watch")));
        // assertThat("", a, samePropertyValuesAs(b));
        // Compare two Object property values
    }


    @Then("^compare two object property values$")
    public void compareTwoObjectPropertyValues() {
        Bean one = new Bean();
        one.setText("text");
        one.setNumber(3);

        Bean two = new Bean();
        two.setText("text");
        two.setNumber(3);

        assertThat(one, samePropertyValuesAs(two));
    }


    @Then("^match multiple attributes of an object within a single assertion$")
    public void matchMultipleAttributesOfAnObjectWithinASingleAssertion() {
        AssertMethod a = new AssertMethod(1, "lost watch", "lost my wathch in movie theather");
        assertThat(a, hasProperty("integer"));
    }


    @Then("^Assert on collection HashMap$")
    public void assertOnCollectionHashMap() {
        Integer testKey = 1;
        String testValue = "one";

        Map<Integer, String> testMap = new HashMap<>();
        testMap.put(testKey, testValue);
        assertThat("", testMap, hasEntry(1, "one"));
        assertThat("", testMap, hasEntry(greaterThan(0), endsWith("e")));
        assertThat("", testMap, hasKey(1));
        assertThat("", testMap, hasValue(startsWith("o")));
        assertThat("", testMap, hasValue("one"));
        assertThat("", testMap, hasValue(containsString("n")));
    }


    @Then("^Assert on Xpath$")
    public void assertOnXpath() {
        // https://www.javacodegeeks.com/2015/11/hamcrest-matchers-tutorial.html
    }


    // If you have a class some thing like this, you can do Assert on Object Properties as shown below
    public class AssertMethod {
        private final long id;
        private String summary;
        private String description;
        private int year;

        public AssertMethod(long id, String summary, String description) {
            this.id = id;
            this.summary = summary;
            this.description = description;
        }
    }


    public class Bean {
        private Integer number;
        private String text;

        public void setNumber(Integer number) {
            this.number = number;
        }

        public Integer getNumber() {
            return number;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getText() {
            return text;
        }
    }

}