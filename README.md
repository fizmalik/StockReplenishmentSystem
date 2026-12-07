# Stock Distribution System

CPS5001 Data Structures and Algorithms, Assessment 2 – Supermarket Distribution and Stock Optimisation System.

A Java application that manages stock across distribution centres and stores, prioritises replenishment requests, shares limited stock between competing stores, and analyses simulated sales data. Every sorting, searching and allocation algorithm is implemented from scratch, using only the Java standard library and JUnit.

**Author:** [Fiza Malik] | **Student ID:** [2614868]

## Features

- Add, remove and search products by code and by category
- Register stores and distribution centres, record deliveries and transfer stock
- Find which centres hold a product and which products are below a stock threshold
- Replenishment requests ordered by a priority score (priority, deadline, stock-out risk, expected demand)
- Priority-weighted proportional allocation with partial fulfilment and backorders
- Own merge sort and binary search, used for sorting and ranking products
- Demand analysis: top and lowest products, busy stores, demand spikes, weekly patterns
- JUnit tests and a benchmark across 1,000, 10,000 and 100,000 items

## Project structure

```
model/        Entities: Location, Store, DistributionCentre, Product, Category, Supplier,
              ReplenishmentRequest, RequestStatus, StockRecord, Allocation
algorithms/   Stateless algorithms: MergeSort, ProductSearch, AllocationAlgorithm, DemandAnalysis
service/      InventoryManager, Replenishment, StockAllocator, DemandAnalyser
test/         JUnit tests and PerformanceTest (benchmark)
lib/          JUnit library files
Main.java     Demo of searching, sorting and demand analysis
```

## Requirements

- Java 21 or later (developed and run on Java 25)
- No external libraries other than JUnit, which is included in `lib/`

## Build and run

From the project root (use `;` instead of `:` in classpaths on Windows):

```bash
mkdir -p out
javac -d out Main.java model/*.java service/*.java algorithms/*.java
java -cp out Main
```

In VS Code, open the folder and press **Run** above `main` in `Main.java`.

## Run the tests

In VS Code, open the **Testing** panel (flask icon) and press the play button. All 17 tests should pass.

From the command line, with the JUnit console launcher jar from `lib/`:

```bash
javac -d out -cp "out:lib/*" test/*.java
java -jar lib/junit-platform-console-standalone-*.jar --class-path out --scan-class-path
```

## Run the benchmark

```bash
javac -d out -cp out test/PerformanceTest.java
java -cp out test.PerformanceTest
```

It takes up to a minute, prints a table and writes `results.csv` to the folder it was run from. Each result is the median of five timed runs after a warm-up.

## Version control

Development used feature branches merged into `main` through pull requests: `feature/model`, `feature/inventory`, `feature/requests`, `feature/search-demand`, `feature/performance`, `feature/testing` and `docs/technical-report`.

## Limitations

Data is held in memory in a single thread and the sales data is simulated. Allocation ignores delivery distance and cost. See the technical report for the full critical evaluation.