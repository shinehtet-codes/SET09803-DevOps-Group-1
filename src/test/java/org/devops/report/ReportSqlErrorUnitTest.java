package org.devops.report;

import org.devops.FailingConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SQL error handling in every report method.
 *
 * A simulated connection throws SQLException on every call, so each
 * method's catch block runs. Every method must return an empty result
 * and print an error message instead of crashing.
 */
class ReportSqlErrorUnitTest {

    private final Connection broken = FailingConnection.throwingSqlException();

    private final CountryReport countries = new CountryReport();
    private final CityReport cities = new CityReport();
    private final CapitalReport capitals = new CapitalReport();
    private final PopulationReport populations = new PopulationReport();
    private final LanguageReport languages = new LanguageReport();

    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void captureOutput() {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    @Test
    void countryReportsReturnEmptyListOnSqlError() {
        assertTrue(countries.getAllCountries(broken).isEmpty());
        assertTrue(countries.getCountriesByContinent(broken, "Asia").isEmpty());
        assertTrue(countries.getCountriesByRegion(broken, "Caribbean").isEmpty());
        assertTrue(countries.getTopNCountriesInWorld(broken, 5).isEmpty());
        assertTrue(countries.getTopNCountriesByContinent(broken, "Asia", 5).isEmpty());
        assertTrue(countries.getTopNCountriesByRegion(broken, "Caribbean", 5).isEmpty());

        assertTrue(output().contains("Simulated database failure"));
    }

    @Test
    void cityReportsReturnEmptyListOnSqlError() {
        assertTrue(cities.getAllCities(broken).isEmpty());
        assertTrue(cities.getCitiesByContinent(broken, "Asia").isEmpty());
        assertTrue(cities.getCitiesByRegion(broken, "Caribbean").isEmpty());
        assertTrue(cities.getCitiesByCountry(broken, "China").isEmpty());
        assertTrue(cities.getCitiesByDistrict(broken, "California").isEmpty());
        assertTrue(cities.getTopNCitiesInWorld(broken, 5).isEmpty());
        assertTrue(cities.getTopNCitiesByContinent(broken, "Asia", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByRegion(broken, "Caribbean", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByCountry(broken, "China", 5).isEmpty());
        assertTrue(cities.getTopNCitiesByDistrict(broken, "California", 5).isEmpty());
        assertTrue(cities.getCitiesByName(broken, "Peking").isEmpty());

        assertTrue(output().contains("Simulated database failure"));
    }

    @Test
    void capitalReportsReturnEmptyListOnSqlError() {
        assertTrue(capitals.getAllCapitalCities(broken).isEmpty());
        assertTrue(capitals.getCapitalCitiesByContinent(broken, "Asia").isEmpty());
        assertTrue(capitals.getCapitalCitiesByRegion(broken, "Caribbean").isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesInWorld(broken, 5).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByContinent(broken, "Asia", 5).isEmpty());
        assertTrue(capitals.getTopNCapitalCitiesByRegion(broken, "Caribbean", 5).isEmpty());

        assertTrue(output().contains("Simulated database failure"));
    }

    @Test
    void populationListReportsReturnEmptyListOnSqlError() {
        assertTrue(populations.getPopulationInEachContinent(broken).isEmpty());
        assertTrue(populations.getPopulationByContinent(broken).isEmpty());
        assertTrue(populations.getPopulationByRegion(broken).isEmpty());
        assertTrue(populations.getPopulationByCountry(broken).isEmpty());
        assertTrue(populations.getWorldPopulation(broken).isEmpty());
    }

    @Test
    void populationSingleValueReportsReturnNoValueOnSqlError() {
        assertNull(populations.getRegionPopulation(broken, "Caribbean"));
        assertNull(populations.getCountryPopulation(broken, "China"));
        assertNull(populations.getDistrictPopulation(broken, "California"));
        assertNull(populations.getCityPopulation(broken, "Peking"));

        assertTrue(output().contains("US-26 failed"));
        assertTrue(output().contains("US-29 failed"));
    }

    @Test
    void languageReportReturnsEmptyListOnSqlError() {
        assertTrue(languages.getMajorLanguageSpeakers(broken).isEmpty());
        assertTrue(output().contains("US-30 failed"));
    }
}