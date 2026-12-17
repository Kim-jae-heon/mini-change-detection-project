package com.innopam.common.helper;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.innopam.common.dto.DtoTable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public abstract class AbstractTableHelper {

    protected abstract boolean isExistTableImpl(String tableName);
    protected abstract boolean createTableImpl(String queryOrigin);
    protected abstract boolean dropTableImpl(String tableName);

    public ArrayList<DtoTable> getTableNameList(String basePath) {
        ArrayList<DtoTable> ret = new ArrayList<>();
        Path tablePath = Paths.get(basePath);
        try {
            return Files.list(tablePath)
                    .filter(f -> {
                        String name = f.getFileName().toString();
                        if (!name.endsWith(".sql")) {
                            return false;
                        }
                        return true;
                    })
                    .map(f -> {
                        String name = f.getFileName().toString();
                        name = name.substring(0, name.length() - 4);
                        return DtoTable.builder()
                            .tableName(name)
                            .exists(isExistTableImpl(name))
                            .build();
                    })
                    .collect(Collectors.toCollection(ArrayList::new));
        } catch (Exception e) {
            log.error("Error reading table files from {}: {}", basePath, e.getMessage());
        }
        return ret;
    }

    public ArrayList<DtoTable> createTables(String basePath) {
        ArrayList<DtoTable> created = new ArrayList<>();
        ArrayList<DtoTable> tables = getTableNameList(basePath);
        for (DtoTable table : tables) {
            DtoTable createdTable = createTable(basePath, table.getTableName());
            if (!createdTable.getTableName().isEmpty()) {
                created.add(table);
            }
        }
        return created;
    }

    public DtoTable createTable(String basePath, String tableName) {
        boolean isExists = isExistTableImpl(tableName);
        if (isExists) {
            log.info("Table {} already exists. Skipping creation.", tableName);
            return DtoTable.builder().tableName(tableName).exists(true).build();
        }
        String filePath = basePath + "/" + tableName + ".sql";
        File file = new File(filePath);
        if (!file.exists()) {
            log.warn("SQL file not found for table {}: {}", tableName, file.getAbsolutePath());
            return DtoTable.builder().tableName(tableName).exists(false).build();
        }
        log.info("Creating table: {} using SQL file: {}", tableName, filePath);
        try {
            String queryOrigin = new String(Files.readAllBytes(file.toPath()));
            createTableImpl(queryOrigin);
        } catch (Exception e) {
            log.error("Error creating table {}: {}", tableName, e.getMessage());
            return DtoTable.builder().tableName(tableName).exists(false).build();
        }
        return DtoTable.builder().tableName(tableName).exists(true).build();
    }

    public ArrayList<DtoTable> dropTables(String basePath) {
        ArrayList<DtoTable> dropped = new ArrayList<>();
        ArrayList<DtoTable> tables = getTableNameList(basePath);
        for (DtoTable table : tables) {
            DtoTable droppedTable = dropTable(table.getTableName());
            if (!droppedTable.getTableName().isEmpty()) {
                dropped.add(table);
            }
        }
        return dropped;
    }

    public DtoTable dropTable(String tableName) {
        if (tableName.isEmpty()) {
            return DtoTable.builder().tableName(tableName).exists(false).build();
        }
        boolean isExists = isExistTableImpl(tableName);
        if (!isExists) {
            return DtoTable.builder().tableName(tableName).exists(false).build();
        }
        log.info("Dropping table: {}", tableName);
        dropTableImpl(tableName);
        return DtoTable.builder().tableName(tableName).exists(false).build();
    }

}
