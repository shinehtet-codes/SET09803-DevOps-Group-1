# Code Review 2 — Report Verification Matrix

Statuses: `Not tested`, `Pass`, `Fail`, `Blocked`.

## How the results were obtained

- **Actual output** was produced by running each report's SQL query (the same query as in the report class) against the project database `db/world.sql`, with the inputs shown in the *Input/filter* column.
- Each report was also run end-to-end through the console menu by `AppIntegrationTest`, which runs all 32 reports against the MySQL container in GitHub Actions. Each row's *Evidence* column lists the automated tests that check that report.
- Numbers are shown with thousands separators for readability; the application prints them without separators.

| Story | Requirement | Input/filter | Ordering/limit | Expected output | Actual output | Status | Evidence/defect |
|---|---|---|---|---|---|---|---|
| US-01 | All countries by population | None | Population DESC, Code ASC for ties | Country fields incl. capital | 239 countries; first: China (1,277,558,000); India (1,013,662,000); United States (278,357,000); 7 without capital shown as N/A | Pass | CountryReportTest (11 tests); AppIntegrationTest.allCountryReportsRunThroughTheMenu |
| US-02 | Countries in a continent | Continent = Asia | Population DESC | Selected continent only | Asia: 51 countries, all Asia; first: China (1,277,558,000); India (1,013,662,000); Indonesia (212,107,000) | Pass | CountryReportTest.continentFilterOnlyReturnsAsia; AppIntegrationTest |
| US-03 | Countries in a region | Region = Caribbean | Population DESC | Selected region only | Caribbean: 24 countries, all Caribbean; first: Cuba (11,201,000); Dominican Republic (8,495,000); Haiti (8,222,000) | Pass | CountryReportTest.regionFilterOnlyReturnsCaribbean; AppIntegrationTest |
| US-04 | Top N countries worldwide | N = 5 | Population DESC; max N | Top N countries | N=5: 5 rows: China, India, United States, Indonesia, Brazil | Pass | CountryReportTest.topNWorldMatchesStartOfFullCountryReport; AppIntegrationTest |
| US-05 | Top N countries in continent | Continent = Europe, N = 3 | Population DESC; max N | Top N in continent | Europe, N=3: Russian Federation (146,934,000); Germany (82,164,700); United Kingdom (59,623,400) | Pass | CountryReportTest.topNContinentMatchesStartOfContinentReport; AppIntegrationTest |
| US-06 | Top N countries in region | Region = Southeast Asia, N = 3 | Population DESC; max N | Top N in region | Southeast Asia, N=3: Indonesia (212,107,000); Vietnam (79,832,000); Philippines (75,967,000) | Pass | CountryReportTest.topNRegionMatchesStartOfRegionReport; AppIntegrationTest |
| US-07 | All cities by population | None | Population DESC, ID ASC for ties | City/country/district/population | 4079 cities; first: Mumbai (Bombay) (10,500,000); Seoul (9,981,619); São Paulo (9,968,485) | Pass | CityReportTest.allCitiesReturnsEveryCity; AppIntegrationTest.allCityReportsRunThroughTheMenu |
| US-08 | Cities in continent | Continent = Africa | Population DESC | Selected continent only | Africa: 366 cities; first: Cairo (6,789,479); Kinshasa (5,064,000); Alexandria (3,328,196) | Pass | CityReportTest.continentFilterOnlyReturnsEuropeanCities; AppIntegrationTest |
| US-09 | Cities in region | Region = Caribbean | Population DESC | Selected region only | Caribbean: 58 cities; first: La Habana (2,256,000); Santo Domingo de Guzmán (1,609,966); Port-au-Prince (884,472) | Pass | CityReportTest.regionFilterOnlyReturnsCaribbeanCities; AppIntegrationTest |
| US-10 | Cities in country | Country = China | Population DESC | Selected country only | China: 363 cities, all China; first: Shanghai (9,696,300); Peking (7,472,000); Chongqing (6,351,600) | Pass | CityReportTest.countryFilterOnlyReturnsCitiesInChina; AppIntegrationTest |
| US-11 | Cities in district | District = California | Population DESC | Selected district only | California: 68 cities, all California; first: Los Angeles (3,694,820); San Diego (1,223,400); San Jose (894,943) | Pass | CityReportTest.districtFilterOnlyReturnsCitiesInCalifornia; AppIntegrationTest |
| US-12 | Top N cities worldwide | N = 5 | Population DESC; max N | Top N cities | N=5: Mumbai (Bombay), Seoul, São Paulo, Shanghai, Jakarta | Pass | CityReportTest.mostPopulatedCityIsMumbai; AppIntegrationTest |
| US-13 | Top N cities in continent | Continent = Asia, N = 3 | Population DESC; max N | Top N in continent | Asia, N=3: Mumbai (Bombay) (10,500,000); Seoul (9,981,619); Shanghai (9,696,300) | Pass | CityReportTest.topNContinentMatchesStartOfContinentReport; AppIntegrationTest |
| US-14 | Top N cities in region | Region = Caribbean, N = 3 | Population DESC; max N | Top N in region | Caribbean, N=3: La Habana (2,256,000); Santo Domingo de Guzmán (1,609,966); Port-au-Prince (884,472) | Pass | CityReportTest.topNRegionMatchesStartOfRegionReport; AppIntegrationTest |
| US-15 | All capital cities | None | Population DESC, ID ASC for ties | Capital city rows (name, country, population) | 232 capital cities; first: Seoul (9,981,619); Jakarta (9,604,900); Ciudad de México (8,591,309) | Pass | CapitalReportTest.allCapitalCitiesAreReturnedAndOrderedByPopulationDescending; AppIntegrationTest.allCapitalCityReportsRunThroughTheMenu |
| US-16 | Capital cities in continent | Continent = Asia | Population DESC | Capitals in selected continent | Asia: 51 capitals; first: Seoul (9,981,619); Jakarta (9,604,900); Tokyo (7,980,230) | Pass | CapitalReportTest.continentFilterReturnsOnlyCountriesInSelectedContinent; AppIntegrationTest |
| US-17 | Capital cities in region | Region = Caribbean | Population DESC | Capitals in selected region | Caribbean: 24 capitals; first: La Habana (2,256,000); Santo Domingo de Guzmán (1,609,966); Port-au-Prince (884,472) | Pass | CapitalReportTest.regionFilterReturnsOnlyCountriesInSelectedRegion; AppIntegrationTest |
| US-18 | Top N capitals worldwide | N = 5 | Population DESC; max N | Top N capitals | N=5: Seoul, Jakarta, Ciudad de México, Moscow, Tokyo | Pass | CapitalReportTest.topNWorldwideDoesNotExceedRequestedLimit; AppIntegrationTest |
| US-19 | Top N capitals in continent | Continent = Asia, N = 3 | Population DESC; max N | Top N capitals in continent | Asia, N=3: Seoul (9,981,619); Jakarta (9,604,900); Tokyo (7,980,230) | Pass | CapitalReportTest.topNByContinentOnlyReturnsSelectedContinent; AppIntegrationTest |
| US-20 | Top N capitals in region | Region = Caribbean, N = 3 | Population DESC; max N | Top N capitals in region | Caribbean, N=3: La Habana (2,256,000); Santo Domingo de Guzmán (1,609,966); Port-au-Prince (884,472) | Pass | CapitalReportTest.topNByRegionOnlyReturnsSelectedRegion; AppIntegrationTest |
| US-21 | Population breakdown by continent | None | Continent name A–Z | Totals and city/non-city population with % | 7 continents; e.g. Asia total 3,705,025,700, in cities 697,604,103 (18.83%), not in cities 3,007,421,597 (81.17%); Antarctica 0 → N/A | Pass | PopulationReportTest.us21ReturnsPopulationBreakdownForEachContinent; AppIntegrationTest.allPopulationReportsRunThroughTheMenu |
| US-22 | Population breakdown by region | None | Region name A–Z | Totals and city/non-city population with % | 25 regions with total, city and non-city population and % (see *Data observations*) | Pass | PopulationReportTest.us22ReturnsPopulationBreakdownForEachRegion; AppIntegrationTest |
| US-23 | Population breakdown by country | None | Country name A–Z | Totals and city/non-city population with % | 239 countries with total, city and non-city population and %; 3 countries have city population above country population (see *Data observations*) | Pass | PopulationReportTest.us23ReturnsPopulationBreakdownForEachCountry; AppIntegrationTest |
| US-24 | World population breakdown | None | Single row | World total and breakdown | World total 6,078,749,450; in cities 1,429,559,884 (23.52%); not in cities 4,649,189,566 (76.48%) | Pass | PopulationReportTest.us24ReturnsOneWorldPopulationSummaryMatchingReferenceSql; AppIntegrationTest |
| US-25 | Population of a continent | Continent = Asia | Single total | Correct total | Asia: Population 3,705,025,700 | Pass | PopulationReportTest.us25ReturnsPopulationTotalForEachContinent; AppIntegrationTest |
| US-26 | Population of a region | Region = Caribbean; unknown region `Caribean` | Single total | Correct total; unknown region shows a no-match message | Caribbean: Population 38,140,000. `Caribean`: "No matching population value was found." | Pass | PopulationReportTest.us26ReturnsPopulationForSoutheastAsia, unknownRegionReturnsNoValueInsteadOfZero; AppIntegrationTest.unknownRegionShowsNoValueMessage |
| US-27 | Population of a country | Country = China | Single total | Correct total | China: Population 1,277,558,000 | Pass | PopulationReportTest.us27ReturnsPopulationForChina; AppIntegrationTest |
| US-28 | Population of a district | District = California | Single total | Correct total | California: Population 16,716,706 | Pass | PopulationReportTest.us28ReturnsPopulationForCaliforniaDistrict; AppIntegrationTest |
| US-29 | Population of a city | City = Peking; City = Birmingham | Every city with that name, with country and district | Correct total for each matching city | Peking, China (Peking) - Population: 7,472,000. Birmingham: 2 cities - United Kingdom (England) 1,013,000; United States (Alabama) 242,820 | Pass | CityReportTest.cityNameSharedByTwoCountriesReturnsBothCitiesLargestFirst, uniqueCityNameReturnsOneCity; AppIntegrationTest.cityNameSharedByTwoCountriesShowsBothCities |
| US-30 | Major language speakers | None | Speakers DESC | Language, speakers, % of world population | Chinese 1,191,843,539 (19.61%); Hindi 405,633,070 (6.67%); Spanish 355,029,462 (5.84%); English 347,077,867 (5.71%); Arabic 233,839,239 (3.85%) | Pass | LanguageReportTest (5 tests); AppIntegrationTest.languageReportRunsThroughTheMenu |
| US-31 | Top N cities in country | Country = China, N = 3 | Population DESC; max N | Top N in country | China, N=3: Shanghai (9,696,300); Peking (7,472,000); Chongqing (6,351,600) | Pass | CityReportTest.topNCountryReturnsOnlyThatCountryInOrder; AppIntegrationTest |
| US-32 | Top N cities in district | District = California, N = 3 | Population DESC; max N | Top N in district | California, N=3: Los Angeles (3,694,820); San Diego (1,223,400); San Jose (894,943) | Pass | CityReportTest.topNDistrictReturnsOnlyThatDistrictInOrder; AppIntegrationTest |

## Data observations

- In `world.sql`, three countries have a total city population larger than the country population: **Singapore** (country 3,567,000; cities 4,017,733), **Gibraltar** (25,000; 27,025) and **Cocos (Keeling) Islands** (600; 670). For these, the *not living in cities* figure is negative and the city percentage is above 100% in US-23, and the regions that contain them are affected in US-22. This comes from the source data, not from the application; the report shows the database values as they are.
- **Antarctica** has a population of 0, so its percentages are shown as `N/A` in US-21 (no division by zero).
- Seven countries have no capital city in the database (including the five Antarctica territories); the country report shows their capital as `N/A`.

## Summary

- Stories tested: 32
- Passed: 32
- Failed: 0
- Blocked: 0
- Not tested: 0
- Defect issues:
    - Resource leak / missing-connection crash in the report classes — fixed in PR #97
    - US-26 unknown region showed population 0 — fixed in PR #112
    - US-29 showed only one city when several share a name — fixed in PR #114
    - Long country names ran into the next column — fixed in PR #116
- Tested commit SHA: `75e07fc` (`develop`, after PR #116), released as `v0.2.1`