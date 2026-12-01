AgriMarket - Local DB Notes

This project uses CSV persistence by default. Optional SQLite persistence is supported if the `sqlite-jdbc` driver is available on the classpath.

To enable SQLite-backed storage:

1. Download the SQLite JDBC driver (for example `sqlite-jdbc-3.41.2.1.jar`) from Maven Central or the provider.
2. Place the JAR in the project's `lib/` directory.
3. In VS Code add the JAR to `java.project.referencedLibraries` or add it to the classpath when running.

When the driver is present the application will create `agri_market.db` in the project root and use it for CRUD operations.
