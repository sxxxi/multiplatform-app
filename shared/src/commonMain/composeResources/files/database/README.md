1. Generate the readonly DB
    ```sh
    rm sntdb.db && sqlite3 sntdb.db < seed.sql
    ```
   
2. Copy the `.db` file in each target platform's storage

