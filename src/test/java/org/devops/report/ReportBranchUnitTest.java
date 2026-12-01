package org.devops.report;

import org.devops.FailingConnection;
import org.devops.model.Country;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for every decision in the report classes:
 * each part of the input checks (connection, filter text, N),
 * countries with and without a capital, and queries that find
 * no rows or a NULL total.
 *
 * No real database is used.
 */
class ReportBranchUnitTest {

    /** A non-null connection, so the checks after "con == null" are reached. */
    private final Connection open = FailingConnection.throwingSqlException();

    private final CountryReport countries = new CountryReport();
    private final CityReport cities = new CityReport();
    private final CapitalReport capitals = new CapitalReport();
    private final PopulationReport populations = new PopulationReport();

    private PrintStream originalOut;

    @BeforeEach
    void silenceOutput() {
        originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    // ----- Helpers -----

    private static Map<String, Object> countryRow(String code, String capital) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("Code", code);
        row.put("Name", "Country " + code);
        row.put("Continent", "Asia");
        row.put("Region", "Southeast Asia");
        row.put("Population", 1000L);
        row.put("Capital", capital);
        return row;
    }

    /** Two rows: one country with a capital and one without (NULL). */
    private static Connection countriesWithAndWithoutCapital() {
        return FakeResultConnection.withRows(countryRow("AAA", "Alpha City"), countryRow("BBB", null));
    }

    private static List<String> capitalsOf(ArrayList<Country> rows) {
        List<String> result = new ArrayList<>();
        for (Country row : rows) {
            result.add(row.getCapital());
        }
        return result;
    }

    // ----- Input checks: filter text is null or blank -----

    @Test
    void countryReportsRejectNullOrBlankFilter() {
        assertTrue(countries.getCountriesByContinent(open, null).isEmpty());
        assertTrue(countries.getCountriesByContinent(open, " ").isEmpty());
        assertTrue(countries.getTopNCountriesByContinent(open, null, 5).isEmpty());
        assertTrue(countries.getTopNCountriesByContinent(open, " ", 5).isEmpty());
        assertTrue(countries.getTopNCountriesByRegion(open, null, 5).isEmpty());
        assertTrue(countries.getTopNCountriesByRegion(open, " ", 5).isEmpty());
    }

    @Test
    void cityReportsRejectNullOrBlankFilter() {
        assertTrue(cities.getCitiesByContinent(open, null).isEmpty());
        assertTrue(cities.getCitiesByContinent(open, " ").isEmpty());
        assertTrue(cities.getCitiesByCountry(open, null).isEmpty());
        assertTrue(cities.getCitiesByCountry(open, " ").isEmpty());
        assertTrue(cities.getCitiesByDistrict(open, null).isEmpty());
        assertTrue(cities.getCitiesByDistrict(open, " ").isEmpty());
        assertTrue(cities.getTopNCitiesByContinent(open, null, 5).isEmpty());
        assertTrue(cities.getTopNCitiesByContinent(open, " ", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByRegion(open, null, 5).isEmpty());
        assertTrue(cities.getTopNCitiesByRegion(open, " ", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByCountry(open, null, 5).isEmpty());
        assertTrue(cities.getTopNCitiesByCountry(open, " ", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByDistrict(open, null, 5).isEmpty());
        assertTrue(cities.getTopNCitiesByDistrict(open, " ", 5).isEmpty());
        assertTrue(cities.getCitiesByName(open, null).isEmpty());
        assertTrue(cities.getCitiesByName(open, " ").isEmpty());
    }

    @Test
    void capitalReportsRejectNullOrBlankFilter() {
        assertTrue(capitals.getCapitalCitiesByContinent(open, null).isEmpty());
        assertTrue(capitals.getCapitalCitiesByContinent(open, " ").isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByContinent(open, null, 5).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByContinent(open, " ", 5).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByRegion(open, null, 5).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByRegion(open, " ", 5).isEmpty());
    }

    @Test
    void populationValueReportsRejectNullOrBlankFilter() {
        assertNull(populations.getRegionPopulation(open, null));
        assertNull(populations.getRegionPopulation(open, " "));
        assertNull(populations.getCountryPopulation(open, null));
        assertNull(populations.getCountryPopulation(open, " "));
        assertNull(populations.getDistrictPopulation(open, null));
        assertNull(populations.getDistrictPopulation(open, " "));
        assertNull(populations.getCityPopulation(open, null));
        assertNull(populations.getCityPopulation(open, " "));
    }

    // ----- Input checks: N is zero or negative (with a valid filter) -----

    @Test
    void topNReportsRejectZeroOrNegativeN() {
        assertTrue(countries.getTopNCountriesInWorld(open, 0).isEmpty());
        assertTrue(countries.getTopNCountriesByContinent(open, "Asia", 0).isEmpty());
        assertTrue(countries.getTopNCountriesByRegion(open, "Caribbean", -1).isEmpty());

        assertTrue(cities.getTopNCitiesInWorld(open, 0).isEmpty());
        assertTrue(cities.getTopNCitiesByContinent(open, "Asia", 0).isEmpty());
        assertTrue(cities.getTopNCitiesByRegion(open, "Caribbean", -1).isEmpty());
        assertTrue(cities.getTopNCitiesByCountry(open, "China", 0).isEmpty());
        assertTrue(cities.getTopNCitiesByDistrict(open, "California", -1).isEmpty());

        assertTrue(capitals.getTopNCapitalCitiesInWorld(open, 0).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByContinent(open, "Asia", 0).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByRegion(open, "Caribbean", -1).isEmpty());
    }

    // ----- Countries with and without a capital -----

    @Test
    void countryWithoutCapitalIsShownAsNotApplicable() {
        Connection data = countriesWithAndWithoutCapital();
        List<String> expected = List.of("Alpha City", "N/A");

        assertEquals(expected, capitalsOf(countries.getAllCountries(data)));
        assertEquals(expected, capitalsOf(countries.getCountriesByContinent(data, "Asia")));
        assertEquals(expected, capitalsOf(countries.getCountriesByRegion(data, "Southeast Asia")));
        assertEquals(expected, capitalsOf(countries.getTopNCountriesInWorld(data, 2)));
        assertEquals(expected, capitalsOf(countries.getTopNCountriesByContinent(data, "Asia", 2)));
        assertEquals(expected, capitalsOf(countries.getTopNCountriesByRegion(data, "Southeast Asia", 2)));
    }

    @Test
    void countryRowValuesAreMappedToCountryFields() {
        Country first = countries.getAllCountries(countriesWithAndWithoutCapital()).get(0);

        assertEquals("AAA", first.getCode());
        assertEquals("Country AAA", first.getName());
        assertEquals("Asia", first.getContinent());
        assertEquals("Southeast Asia", first.getRegion());
        assertEquals(1000L, first.getPopulation());
    }

    // ----- Queries that find nothing -----

    @Test
    void singleValueReportsReturnNoValueWhenNothingMatches() {
        Connection noRows = FakeResultConnection.empty();

        assertNull(populations.getRegionPopulation(noRows, "Nowhere"));
        assertNull(populations.getCountryPopulation(noRows, "Nowhere"));
        assertNull(populations.getDistrictPopulation(noRows, "Nowhere"));
        assertNull(populations.getCityPopulation(noRows, "Nowhere"));
        assertTrue(populations.getWorldPopulation(noRows).isEmpty());
    }

    @Test
    void districtWithNullTotalReturnsNoValue() {
        // SUM(Population) is NULL when a district has no cities.
        Map<String, Object> nullTotal = new LinkedHashMap<>();
        nullTotal.put("TotalPopulation", null);

        assertNull(populations.getDistrictPopulation(FakeResultConnection.withRows(nullTotal), "Nowhere"));
    }

    @Test
    void districtWithTotalReturnsTheValue() {
        Map<String, Object> total = new LinkedHashMap<>();
        total.put("TotalPopulation", 16_716_706L);

        assertEquals(Long.valueOf(16_716_706L),
                populations.getDistrictPopulation(FakeResultConnection.withRows(total), "California"));
    }
}