package com.qa.automation.rest.steps;

import com.qa.automation.rest.model.LibraryBook;
import cucumber.api.DataTable;
import cucumber.api.java.en.Then;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class ExamplesStep {

    @Then("^(CREATE|ADD) table in the database$")
    public void createTableInTheDatabase(String key) throws Throwable {
        System.out.println("\n\nStep executed with key = " + key);
    }

    @Then("^serialize below data table as java Object and print values$")
    public void serializeBelowDataTableAsJavaObjectAndPrintValues(List<LibraryBook> libraryBook) throws Throwable {
        System.out.println("Number of books = " + libraryBook.size());
        System.out.println("Book name =  " + libraryBook.get(0).getName());
        System.out.println("Book name =  " + libraryBook.get(1).getName());
    }

    @Then("^read datatable as map using column names$")
    public void readDatatableAsMap(DataTable bookTable) {
        for (Map<String, String> book : bookTable.asMaps(String.class, String.class))
            System.out.println("Book Name : " + book.get("name") + "    Book Id " + book.get("bookId"));
    }


    @Then("^generate (\\d+) sets of below table to a new dataTable$")
    public void generateSetsOfBelowTable(int count, DataTable table) {
        List<List<String>> actualDataTable = new ArrayList<>();
        List<String> listValue = Arrays.asList("locations", "name", "bookId", "printed-date");
        actualDataTable.add(listValue);

        for (Map<String, String> map : table.asMaps(String.class, String.class))
            for (int i = 0; i < count; i++) {
                listValue = Arrays.asList(map.get("locations"), map.get("name") + i, map.get("bookId"), map.get("printed-date"));
                actualDataTable.add(listValue);
            }

        DataTable dataTable = DataTable.create(actualDataTable);
        for (Map<String, String> map : dataTable.asMaps(String.class, String.class))
            System.out.println("Value " + map.get("locations") + " " + map.get("name") + " " + map.get("bookId") + " " + map.get("printed-date") + " ");
    }

    @Then("^give datatable with locations in string array$")
    public void giveDatatableWithLocationsInStringArray(DataTable table) {
        for (Map<String, String> map : table.asMaps(String.class, String.class)) {
            String[] locations = map.get("locations").substring(1, map.get("locations").length() - 2).replace("\"", "").split(",");
            for (int i = 0; i < locations.length; i++)
                System.out.println("Value at location " + i + " = " + locations[i]);
        }
    }

}